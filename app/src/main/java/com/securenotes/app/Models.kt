package com.securenotes.app

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class ChecklistItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val done: Boolean = false
)

data class NoteAttachment(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val mimeType: String,
    val bytesBase64: String,
    val duration: String = ""
)

data class VaultNote(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val body: String = "",
    val folder: String = "Personal",
    val pinned: Boolean = false,
    val sensitive: Boolean = false,
    val subtitle: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
    val mode: String = "both",
    val tasks: List<ChecklistItem> = emptyList(),
    val attachments: List<NoteAttachment> = emptyList(),
    val expiresAt: Long = 0L,
    val viewedOnce: Boolean = false,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val strike: Boolean = false,
    val font: String = "sans",
    val textSize: String = "medium"
)

data class VaultFolder(
    val name: String,
    val color: String
)

data class VaultData(
    val notes: List<VaultNote> = sampleNotes(),
    val folders: List<VaultFolder> = defaultFolders(),
    val trash: List<VaultNote> = emptyList(),
    val decoyEnabled: Boolean = false,
    val autoLockSeconds: Int = 60,
    val faceUnlock: Boolean = false,
    val fingerprintUnlock: Boolean = false,
    val driveBackup: Boolean = false,
    val lastBackup: Long = 0L
)

data class VaultSession(val masterKey: ByteArray, val decoy: Boolean)

fun defaultFolders() = listOf(
    VaultFolder("Personal", "#0F766E"),
    VaultFolder("Work", "#2563EB"),
    VaultFolder("Ideas", "#9333EA")
)

fun sampleNotes() = listOf(
    VaultNote(
        id = "wifi-home", title = "Wi-Fi at home", folder = "Personal", pinned = true,
        sensitive = true, subtitle = "Next to the bookshelf",
        body = "Router is behind the bookshelf.\nNetwork: Home_5G\nGuest network resets every Sunday.",
        tasks = listOf(ChecklistItem("qr", "Share guest QR with visitors"))
    ),
    VaultNote(
        id = "meeting-notes", title = "Meeting notes", folder = "Work", subtitle = "Next release",
        body = "Ship folders before biometric lock.\nCheck that restore from Drive keeps folder names.\nTest dark mode on the PIN screen.",
        tasks = listOf(ChecklistItem("picker", "Add folder picker", true), ChecklistItem("restore", "Write restore test")),
        attachments = listOf(NoteAttachment("release-spec", "release-spec.pdf", "application/pdf", "", "248 KB"))
    ),
    VaultNote(
        id = "app-ideas", title = "App ideas", folder = "Ideas", subtitle = "Family tools",
        body = "A simple price tracker for the family grocery list with offline sync and quick barcode scan.",
        tasks = listOf(ChecklistItem("receipt", "Sketch receipt capture flow"))
    ),
    VaultNote(
        id = "gift-list", title = "Gift list", folder = "Personal", subtitle = "Winter ideas",
        body = "Books, a scarf, good coffee beans, and a ceramic pour-over dripper for the kitchen.",
        tasks = listOf(ChecklistItem("roast", "Pick up single-origin roast", true), ChecklistItem("wrap", "Wrap books"))
    )
)

fun decoyNotes() = listOf(
    VaultNote(id = "groceries", title = "Grocery list", folder = "Personal", pinned = true,
        subtitle = "Weekend market", body = "Milk, eggs, sourdough bread, olive oil, tomatoes, and spinach.",
        tasks = listOf(ChecklistItem("berries", "Pick up fresh berries"))),
    VaultNote(id = "movies", title = "Movie watchlist", folder = "Ideas", subtitle = "To watch",
        body = "Dune: Part Two, Past Lives, The Holdovers, Anatomy of a Fall.")
)

fun VaultData.toJson(): JSONObject = JSONObject().apply {
    put("notes", JSONArray().apply { notes.forEach { put(it.toJson()) } })
    put("folders", JSONArray().apply { folders.forEach { put(JSONObject().put("name", it.name).put("color", it.color)) } })
    put("trash", JSONArray().apply { trash.forEach { put(it.toJson()) } })
    put("decoyEnabled", decoyEnabled)
    put("autoLockSeconds", autoLockSeconds)
    put("faceUnlock", faceUnlock)
    put("fingerprintUnlock", fingerprintUnlock)
    put("driveBackup", driveBackup)
    put("lastBackup", lastBackup)
}

fun JSONObject.toVaultData(): VaultData {
    fun notes(key: String): List<VaultNote> {
        val array = optJSONArray(key) ?: JSONArray()
        return (0 until array.length()).mapNotNull { index -> array.optJSONObject(index)?.toVaultNote() }
    }
    val folderArray = optJSONArray("folders") ?: JSONArray()
    val storedFolders = (0 until folderArray.length()).mapNotNull { i ->
        folderArray.optJSONObject(i)?.let { VaultFolder(it.optString("name"), it.optString("color", "#0F766E")) }
    }
    return VaultData(
        notes = notes("notes"), folders = storedFolders.ifEmpty { defaultFolders() }, trash = notes("trash"),
        decoyEnabled = optBoolean("decoyEnabled", false),
        autoLockSeconds = optInt("autoLockSeconds", 60), faceUnlock = optBoolean("faceUnlock", false),
        fingerprintUnlock = optBoolean("fingerprintUnlock", false), driveBackup = optBoolean("driveBackup", false),
        lastBackup = optLong("lastBackup", 0L)
    )
}

private fun VaultNote.toJson() = JSONObject().apply {
    put("id", id); put("title", title); put("body", body); put("folder", folder); put("pinned", pinned)
    put("sensitive", sensitive); put("subtitle", subtitle); put("updatedAt", updatedAt); put("mode", mode)
    put("expiresAt", expiresAt); put("viewedOnce", viewedOnce); put("bold", bold); put("italic", italic)
    put("underline", underline); put("strike", strike); put("font", font); put("textSize", textSize)
    put("tasks", JSONArray().apply { tasks.forEach { put(JSONObject().put("id", it.id).put("text", it.text).put("done", it.done)) } })
    put("attachments", JSONArray().apply {
        attachments.forEach { put(JSONObject().put("id", it.id).put("name", it.name).put("mimeType", it.mimeType).put("data", it.bytesBase64).put("duration", it.duration)) }
    })
}

private fun JSONObject.toVaultNote(): VaultNote {
    val taskArray = optJSONArray("tasks") ?: JSONArray()
    val attachmentArray = optJSONArray("attachments") ?: JSONArray()
    return VaultNote(
        id = optString("id", UUID.randomUUID().toString()), title = optString("title", "Untitled note"),
        body = optString("body"), folder = optString("folder", "Personal"), pinned = optBoolean("pinned"),
        sensitive = optBoolean("sensitive"), subtitle = optString("subtitle"), updatedAt = optLong("updatedAt", System.currentTimeMillis()),
        mode = optString("mode", "both"),
        tasks = (0 until taskArray.length()).mapNotNull { i -> taskArray.optJSONObject(i)?.let { ChecklistItem(it.optString("id"), it.optString("text"), it.optBoolean("done")) } },
        attachments = (0 until attachmentArray.length()).mapNotNull { i -> attachmentArray.optJSONObject(i)?.let {
            NoteAttachment(it.optString("id"), it.optString("name"), it.optString("mimeType"), it.optString("data"), it.optString("duration"))
        } },
        expiresAt = optLong("expiresAt", 0L), viewedOnce = optBoolean("viewedOnce"), bold = optBoolean("bold"),
        italic = optBoolean("italic"), underline = optBoolean("underline"), strike = optBoolean("strike"),
        font = optString("font", "sans"), textSize = optString("textSize", "medium")
    )
}
