package com.securenotes.app

import android.content.Context
import android.content.ComponentName
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Base64
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.abs
import javax.crypto.Cipher

class MainActivity : FragmentActivity() {
    private lateinit var storage: VaultStorage
    private lateinit var biometricPins: BiometricPinStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE == 0) {
            window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        }
        storage = VaultStorage(this)
        biometricPins = BiometricPinStore(File(filesDir, "secure-vault").apply { mkdirs() })
        val initialUiPrefs = loadUiPreferences(this)
        syncLauncherIcon(initialUiPrefs)
        setContent {
            var uiPrefs by remember { mutableStateOf(initialUiPrefs) }
            var forceDarkBars by remember { mutableStateOf(true) }
            SecureNotesTheme(uiPrefs, forceDarkSystemBars = forceDarkBars) {
                SecureNotesRoot(
                    activity = this,
                    storage = storage,
                    biometricPins = biometricPins,
                    uiPrefs = uiPrefs,
                    onUiPrefsChange = { next ->
                        uiPrefs = next
                        saveUiPreferences(this, next)
                        syncLauncherIcon(next)
                    },
                    onDarkSystemBarsChange = { forceDarkBars = it }
                )
            }
        }
    }

    private fun syncLauncherIcon(prefs: UiPreferences) {
        val aliases = listOf(
            "teal" to "LauncherTeal",
            "cobalt" to "LauncherCobalt",
            "plum" to "LauncherPlum",
            "terracotta" to "LauncherTerracotta",
            "graphite" to "LauncherGraphite"
        )
        val selectedAccent = if (prefs.accent == "custom") {
            val hue = hexToHsl(prefs.customAccent).first
            AccentSpecs.minByOrNull { spec ->
                val distance = abs(hexToHsl(spec.hex).first - hue)
                minOf(distance, 360f - distance)
            }?.id ?: "teal"
        } else prefs.accent.takeIf { id -> aliases.any { it.first == id } } ?: "teal"

        aliases.forEach { (accent, aliasName) ->
            val component = ComponentName(this, "$packageName.$aliasName")
            val state = if (accent == selectedAccent) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            if (packageManager.getComponentEnabledSetting(component) != state) {
                packageManager.setComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP)
            }
        }
    }

    fun requestBiometric(cipher: Cipher, title: String, onSuccess: (Cipher) -> Unit, onFailure: (String) -> Unit) {
        val prompt = BiometricPrompt(
            this,
            ContextCompat.getMainExecutor(this),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    val returnedCipher = result.cryptoObject?.cipher
                    if (returnedCipher == null) onFailure("Biometric key unavailable") else onSuccess(returnedCipher)
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    if (errorCode != BiometricPrompt.ERROR_USER_CANCELED && errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON) {
                        onFailure(errString.toString())
                    }
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle("Verify to unlock your encrypted vault")
            .setAllowedAuthenticators(androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .build()
        prompt.authenticate(info, BiometricPrompt.CryptoObject(cipher))
    }
}

private enum class AppScreen { Setup, Lock, Notes, Editor, Settings, Appearance }

@Composable
private fun SecureNotesRoot(
    activity: MainActivity,
    storage: VaultStorage,
    biometricPins: BiometricPinStore,
    uiPrefs: UiPreferences,
    onUiPrefsChange: (UiPreferences) -> Unit,
    onDarkSystemBarsChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbars = remember { SnackbarHostState() }
    var screen by remember { mutableStateOf(if (storage.exists()) AppScreen.Lock else AppScreen.Setup) }
    var session by remember { mutableStateOf<VaultSession?>(null) }
    var vault by remember { mutableStateOf(VaultData()) }
    var sessionPin by remember { mutableStateOf("") }
    var activeNoteId by remember { mutableStateOf("meeting-notes") }
    var selectedFolder by remember { mutableStateOf("All") }
    var query by remember { mutableStateOf("") }
    var deepSearch by remember { mutableStateOf(true) }
    var searchOpen by remember { mutableStateOf(false) }
    var revealed by remember { mutableStateOf(setOf<String>()) }
    var lockEntry by remember { mutableStateOf("") }
    var setupPin by remember { mutableStateOf("") }
    var setupConfirm by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var unlockSuccess by remember { mutableStateOf(false) }
    var backupState by remember { mutableStateOf("idle") }
    var errorText by remember { mutableStateOf("") }
    LaunchedEffect(screen) {
        onDarkSystemBarsChange(screen == AppScreen.Setup || screen == AppScreen.Lock)
    }
    var toastText by remember { mutableStateOf("") }
    var toastKey by remember { mutableStateOf(0) }
    var showPinChange by remember { mutableStateOf(false) }
    var showDecoyPin by remember { mutableStateOf(false) }
    var showRestorePin by remember { mutableStateOf(false) }
    var newDecoyPin by remember { mutableStateOf("") }
    var oldPin by remember { mutableStateOf("") }
    var changedPin by remember { mutableStateOf("") }
    var changedPinConfirm by remember { mutableStateOf("") }
    var restorePin by remember { mutableStateOf("") }
    var restoreBytes by remember { mutableStateOf<ByteArray?>(null) }
    var oneViewNoteId by remember { mutableStateOf<String?>(null) }
    var showTrash by remember { mutableStateOf(false) }
    var lastBackgroundAt by remember { mutableStateOf(0L) }
    var saveJob by remember { mutableStateOf<Job?>(null) }

    fun notify(message: String) {
        toastText = message
        toastKey++
    }

    LaunchedEffect(toastKey) {
        if (toastText.isNotBlank()) snackbars.showSnackbar(toastText)
    }

    fun persist(next: VaultData) {
        saveJob?.cancel()
        val saved = if (next.driveBackup && session?.decoy != true) next.copy(lastBackup = System.currentTimeMillis()) else next
        vault = saved
        session?.let { active ->
            runCatching { storage.save(active, saved) }
                .onFailure { notify("Couldn't save the vault") }
        }
    }

    fun lockVault() {
        if (session != null) persist(vault)
        session?.masterKey?.fill(0)
        session = null
        sessionPin = ""
        lockEntry = ""
        searchOpen = false
        query = ""
        screen = AppScreen.Lock
    }

    fun finishUnlock(pin: String) {
        if (busy) return
        busy = true
        errorText = ""
        scope.launch {
            val opened = withContext(Dispatchers.Default) { storage.unlock(pin) }
            busy = false
            if (opened == null) {
                errorText = "Incorrect PIN. Try again."
                lockEntry = ""
                return@launch
            }
            session = opened.first
            sessionPin = pin
            val loaded = opened.second
            val now = System.currentTimeMillis()
            val activeNotes = loaded.notes.filterNot { it.expiresAt > 0L && it.expiresAt <= now }
            vault = if (activeNotes.size != loaded.notes.size) loaded.copy(notes = activeNotes) else loaded
            if (activeNotes.size != loaded.notes.size) persist(vault)
            activeNoteId = vault.notes.firstOrNull()?.id ?: ""
            selectedFolder = "All"
            unlockSuccess = true
            delay(420)
            unlockSuccess = false
            screen = AppScreen.Notes
            lockEntry = ""
            notify(if (opened.first.decoy) "Decoy vault opened" else "Vault unlocked")
        }
    }

    fun updateNote(id: String, transform: (VaultNote) -> VaultNote) {
        val next = vault.copy(notes = vault.notes.map { if (it.id == id) transform(it).copy(updatedAt = System.currentTimeMillis()) else it })
        vault = next
        saveJob?.cancel()
        val active = session ?: return
        saveJob = scope.launch {
            delay(400)
            if (session === active) {
                val saved = if (next.driveBackup && !active.decoy) next.copy(lastBackup = System.currentTimeMillis()) else next
                vault = saved
                runCatching { withContext(Dispatchers.IO) { storage.save(active, saved) } }
                    .onFailure { notify("Couldn't save the vault") }
            }
        }
    }

    fun setBiometricEnabled(face: Boolean, enabled: Boolean) {
        fun changed(data: VaultData) = if (face) data.copy(faceUnlock = enabled) else data.copy(fingerprintUnlock = enabled)
        if (!enabled) {
            val next = changed(vault)
            if (!next.faceUnlock && !next.fingerprintUnlock) biometricPins.disable()
            persist(next)
            notify(if (face) "Face unlock disabled" else "Fingerprint unlock disabled")
            return
        }

        if (sessionPin.isBlank()) {
            notify("Use your PIN to unlock before enabling biometrics")
            return
        }
        if (biometricPins.isEnabled()) {
            persist(changed(vault))
            notify(if (face) "Face unlock enabled" else "Fingerprint unlock enabled")
            return
        }
        val cipher = runCatching { biometricPins.encryptionCipher() }.getOrNull()
        if (cipher == null) {
            notify("Biometric unlock isn't available on this device")
        } else {
            activity.requestBiometric(cipher, "Enable biometric unlock", { authenticated ->
                runCatching { biometricPins.savePinAfterAuthentication(authenticated, sessionPin) }
                    .onSuccess {
                        persist(changed(vault))
                        notify(if (face) "Face unlock enabled" else "Fingerprint unlock enabled")
                    }
                    .onFailure { notify("Biometric unlock couldn't be enabled") }
            }, { notify(it) })
        }
    }

    fun openNote(note: VaultNote) {
        if (note.expiresAt > 0L && note.expiresAt <= System.currentTimeMillis()) {
            persist(vault.copy(notes = vault.notes.filterNot { it.id == note.id }))
            notify("This note expired and was deleted")
            return
        }
        activeNoteId = note.id
        oneViewNoteId = if (note.expiresAt == -1L) note.id else null
        screen = AppScreen.Editor
    }

    fun leaveEditor() {
        val oneViewId = oneViewNoteId
        if (oneViewId != null) {
            persist(vault.copy(notes = vault.notes.filterNot { it.id == oneViewId }))
            notify("One-view note deleted")
            oneViewNoteId = null
        } else if (session != null) persist(vault)
        screen = AppScreen.Notes
    }

    val attachmentPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        val note = vault.notes.firstOrNull { it.id == activeNoteId } ?: return@rememberLauncherForActivityResult
        val additions = uris.mapNotNull { uri ->
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bytes = stream.readBytes()
                    if (bytes.size > 12 * 1024 * 1024) null else NoteAttachment(
                        name = displayName(context, uri),
                        mimeType = context.contentResolver.getType(uri) ?: "application/octet-stream",
                        bytesBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                    )
                }
            }.getOrNull()
        }
        if (additions.isNotEmpty()) updateNote(note.id) { it.copy(attachments = it.attachments + additions) }
        if (additions.size < uris.size) notify("Some files were too large to attach")
    }

    val exportBackup = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null && session?.decoy != true) {
            backupState = "loading"
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        val output = context.contentResolver.openOutputStream(uri) ?: error("Couldn't open the selected location")
                        output.use { it.write(storage.exportMainVault()) }
                    }.isSuccess
                }
                if (ok) {
                    persist(vault.copy(lastBackup = System.currentTimeMillis()))
                    backupState = "success"
                    notify("Encrypted backup saved")
                    delay(1600)
                    backupState = "idle"
                } else {
                    backupState = "idle"
                    notify("Backup couldn't be saved")
                }
            }
        }
    }

    val importBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            restoreBytes = runCatching { context.contentResolver.openInputStream(uri)?.use { it.readBytes() } }.getOrNull()
            if (restoreBytes != null) showRestorePin = true else notify("Backup couldn't be opened")
        }
    }

    DisposableEffect(activity) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) lastBackgroundAt = System.currentTimeMillis()
            if (event == androidx.lifecycle.Lifecycle.Event.ON_START && session != null && lastBackgroundAt > 0L) {
                val elapsed = (System.currentTimeMillis() - lastBackgroundAt) / 1000
                if (vault.autoLockSeconds == 0 || elapsed >= vault.autoLockSeconds) lockVault()
                lastBackgroundAt = 0L
            }
        }
        activity.lifecycle.addObserver(observer)
        onDispose { activity.lifecycle.removeObserver(observer) }
    }

    BackHandler(enabled = screen != AppScreen.Lock && screen != AppScreen.Setup) {
        when (screen) {
            AppScreen.Editor -> leaveEditor()
            AppScreen.Settings -> screen = AppScreen.Notes
            AppScreen.Appearance -> screen = AppScreen.Settings
            AppScreen.Notes -> lockVault()
            else -> Unit
        }
    }

    Box(Modifier.fillMaxSize()) {
        when (screen) {
            AppScreen.Setup -> SetupScreen(
                pin = setupPin, confirm = setupConfirm, busy = busy,
                onPin = { setupPin = it.filter(Char::isDigit).take(4) },
                onConfirm = { setupConfirm = it.filter(Char::isDigit).take(4) },
                onCreate = {
                    when {
                        setupPin.length != 4 -> errorText = "Choose a 4-digit PIN"
                        setupPin != setupConfirm -> errorText = "The PINs don't match"
                        else -> {
                            busy = true
                            scope.launch {
                                val created = withContext(Dispatchers.Default) { storage.create(setupPin, VaultData()) }
                                session = created
                                sessionPin = setupPin
                                vault = VaultData()
                                activeNoteId = vault.notes.firstOrNull()?.id ?: ""
                                busy = false
                                screen = AppScreen.Notes
                                notify("Your encrypted vault is ready")
                            }
                        }
                    }
                }, error = errorText
            )
            AppScreen.Lock -> LockScreen(
                pin = lockEntry,
                busy = busy,
                error = errorText,
                unlockSuccess = unlockSuccess,
                biometricAvailable = biometricPins.isEnabled(),
                preferFingerprint = vault.fingerprintUnlock && !vault.faceUnlock,
                lockStyle = uiPrefs.lockStyle,
                onDigit = { digit ->
                    if (lockEntry.length < 4 && !busy && !unlockSuccess) {
                        val next = lockEntry + digit
                        lockEntry = next
                        if (next.length == 4) finishUnlock(next)
                    }
                },
                onDelete = { lockEntry = lockEntry.dropLast(1); errorText = "" },
                onBiometric = {
                    val cipher = runCatching { biometricPins.decryptionCipher() }.getOrNull()
                    if (cipher == null) notify("Use your PIN to unlock") else activity.requestBiometric(cipher, "Unlock Secure Notes", { authenticated ->
                        runCatching { biometricPins.decryptPinAfterAuthentication(authenticated) }
                            .onSuccess(::finishUnlock)
                            .onFailure { notify("Biometric unlock is unavailable. Use your PIN.") }
                    }, { notify(it) })
                }
            )
            AppScreen.Notes -> NotesScreen(
                vault = vault, uiPrefs = uiPrefs, selectedFolder = selectedFolder, query = query,
                searchOpen = searchOpen, deepSearch = deepSearch, revealed = revealed,
                isDecoy = session?.decoy == true,
                onFolder = { selectedFolder = it }, onToggleLayout = { onUiPrefsChange(uiPrefs.copy(layout = if (uiPrefs.layout == "grid") "list" else "grid")) },
                onSearchOpen = { searchOpen = true },
                onSearchClose = { searchOpen = false }, onQuery = { query = it },
                onDeepSearch = { deepSearch = !deepSearch }, onReveal = { id -> revealed = if (id in revealed) revealed - id else revealed + id },
                onOpen = ::openNote, onNew = { type ->
                    val note = VaultNote(title = "", folder = if (selectedFolder == "All") "Personal" else selectedFolder, mode = type)
                    persist(vault.copy(notes = listOf(note) + vault.notes))
                    activeNoteId = note.id
                    screen = AppScreen.Editor
                }, onCreateFolder = { name, color ->
                    val safeName = name.trim().take(20)
                    if (safeName.isNotEmpty() && vault.folders.none { it.name.equals(safeName, true) }) {
                        persist(vault.copy(folders = vault.folders + VaultFolder(safeName, color)))
                        selectedFolder = safeName
                        notify("Folder created")
                    } else notify("Choose a new folder name")
                }, onSettings = { screen = AppScreen.Settings }, onLock = ::lockVault
            )
            AppScreen.Editor -> {
                val note = vault.notes.firstOrNull { it.id == activeNoteId }
                if (note == null) screen = AppScreen.Notes else EditorScreen(
                    note = note, folders = vault.folders,
                    onUpdate = { transform -> updateNote(note.id, transform) }, onBack = ::leaveEditor,
                    onMove = { folder -> updateNote(note.id) { it.copy(folder = folder) } },
                    onCreateFolder = { name, color ->
                        val safeName = name.trim().take(20)
                        if (safeName.isNotEmpty() && vault.folders.none { it.name.equals(safeName, true) }) {
                            persist(vault.copy(folders = vault.folders + VaultFolder(safeName, color)))
                            notify("Folder created")
                        } else notify("Choose a new folder name")
                    },
                    onAttach = { attachmentPicker.launch(arrayOf("image/*", "application/pdf", "text/plain", "application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "text/csv", "application/zip", "audio/*")) },
                    onDelete = {
                        persist(vault.copy(notes = vault.notes.filterNot { it.id == note.id }, trash = listOf(note) + vault.trash))
                        screen = AppScreen.Notes
                        notify("Moved to Trash")
                    }, onToast = ::notify
                )
            }
            AppScreen.Settings -> SettingsScreen(
                vault = vault, uiPrefs = uiPrefs, isDecoy = session?.decoy == true,
                backupState = backupState,
                onBack = { screen = AppScreen.Notes }, onAppearance = { screen = AppScreen.Appearance },
                onAutoLock = { seconds -> persist(vault.copy(autoLockSeconds = seconds)) },
                onFaceUnlock = { enabled -> setBiometricEnabled(face = true, enabled = enabled) },
                onFingerprintUnlock = { enabled -> setBiometricEnabled(face = false, enabled = enabled) },
                onChangePin = { showPinChange = true },
                onDecoy = { enabled -> if (enabled) showDecoyPin = true else {
                    storage.removeDecoy(); persist(vault.copy(decoyEnabled = false)); notify("Decoy vault disabled")
                } },
                onBackupToggle = { persist(vault.copy(driveBackup = it)); notify(if (it) "Encrypted backup enabled" else "Backup paused") },
                onBackupNow = { exportBackup.launch("SecureNotes-Encrypted-Backup.snb") },
                onRestore = { importBackup.launch(arrayOf("application/octet-stream", "application/json", "*/*")) },
                onTrash = { showTrash = true }
            )
            AppScreen.Appearance -> AppearanceScreen(prefs = uiPrefs, onChange = onUiPrefsChange, onBack = { screen = AppScreen.Settings })
        }

        SnackbarHost(hostState = snackbars, modifier = Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.navigationBars))
    }

    if (showPinChange) {
        PinChangeDialog(
            oldPin = oldPin, newPin = changedPin, confirm = changedPinConfirm,
            onOldPin = { oldPin = it.filter(Char::isDigit).take(4) },
            onNewPin = { changedPin = it.filter(Char::isDigit).take(4) },
            onConfirm = { changedPinConfirm = it.filter(Char::isDigit).take(4) },
            onCancel = { showPinChange = false; oldPin = ""; changedPin = ""; changedPinConfirm = "" },
            onSave = {
                if (session?.decoy == true) { notify("Change the main PIN after opening the main vault") }
                else if (oldPin != sessionPin) { notify("Current PIN is incorrect") }
                else if (changedPin.length != 4 || changedPin != changedPinConfirm) { notify("Enter matching 4-digit PINs") }
                else {
                    session?.let { storage.changePin(it, changedPin) }
                    biometricPins.disable()
                    sessionPin = changedPin
                    showPinChange = false
                    oldPin = ""; changedPin = ""; changedPinConfirm = ""
                    persist(vault.copy(faceUnlock = false, fingerprintUnlock = false))
                    notify("PIN changed. Set up biometric unlock again in Settings.")
                }
            }
        )
    }

    if (showDecoyPin) {
        PinEntryDialog(
            title = "Set decoy PIN", value = newDecoyPin, confirmLabel = "Enable decoy vault",
            onValue = { newDecoyPin = it.filter(Char::isDigit).take(4) },
            onCancel = { showDecoyPin = false; newDecoyPin = "" },
            onConfirm = {
                if (newDecoyPin.length != 4 || newDecoyPin == sessionPin) notify("Choose a different 4-digit PIN") else {
                    storage.createDecoy(newDecoyPin)
                    persist(vault.copy(decoyEnabled = true))
                    showDecoyPin = false; newDecoyPin = ""
                    notify("Decoy vault enabled")
                }
            }
        )
    }

    if (showRestorePin) {
        PinEntryDialog(
            title = "Restore encrypted backup", value = restorePin, confirmLabel = "Restore",
            onValue = { restorePin = it.filter(Char::isDigit).take(4) },
            onCancel = { showRestorePin = false; restorePin = ""; restoreBytes = null },
            onConfirm = {
                val bytes = restoreBytes
                if (bytes != null && restorePin.length == 4 && storage.importVault(bytes, restorePin)) {
                    lockVault()
                    showRestorePin = false; restorePin = ""; restoreBytes = null
                    notify("Backup restored. Unlock with its PIN.")
                } else notify("That PIN couldn't open this backup")
            }
        )
    }

    if (showTrash) {
        TrashDialog(
            trash = vault.trash,
            onClose = { showTrash = false },
            onRestore = { id ->
                val note = vault.trash.firstOrNull { it.id == id } ?: return@TrashDialog
                persist(vault.copy(notes = listOf(note.copy(expiresAt = 0L)) + vault.notes, trash = vault.trash.filterNot { it.id == id }))
                notify("Note restored")
            },
            onEmpty = { persist(vault.copy(trash = emptyList())); showTrash = false; notify("Trash emptied") }
        )
    }
}

private fun displayName(context: Context, uri: Uri): String {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull() ?: uri.lastPathSegment?.substringAfterLast('/') ?: "Attachment"
}
