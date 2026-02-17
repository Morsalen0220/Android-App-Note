package com.example.noteapp.sync


import android.content.Context
import com.example.noteapp.repository.NoteRepository
import com.example.noteapp.security.AesEncryption
import com.example.noteapp.util.JsonConverter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BackupManager(private val context: Context) {

    private val repository = NoteRepository(context)
    private val encryption = AesEncryption()
    private val authManager = AuthManager(context)

    suspend fun createBackup(): Result<String> = withContext(Dispatchers.IO) {
        try {
            // Get access token first to get email for encryption seed
            val account = authManager.getLastSignedInAccount()
                ?: return@withContext Result.failure(Exception("Not signed in"))
            
            val email = account.email ?: return@withContext Result.failure(Exception("Email not found in account"))

            // Get all notes
            val notes = repository.getAllNotes()

            // Convert to JSON
            val json = JsonConverter.notesToJson(notes)

            // Encrypt using email as seed so it can be restored after clear data
            val encrypted = encryption.encrypt(json.toByteArray(), email)

            // Get access token for Drive
            val accessToken = getOAuthToken(account)
                ?: return@withContext Result.failure(Exception("Failed to get access token"))

            // Upload to Drive
            val driveClient = DriveRestClient(accessToken)

            // Delete old backup if exists
            driveClient.findBackupFile()?.let { fileId ->
                driveClient.deleteBackup(fileId)
            }

            // Upload new backup
            val fileId = driveClient.uploadBackup(encrypted)
                ?: return@withContext Result.failure(Exception("Upload failed"))

            Result.success(fileId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun getOAuthToken(account: com.google.android.gms.auth.api.signin.GoogleSignInAccount): String? {
        return withContext(Dispatchers.IO) {
            try {
                // Use GoogleAuthUtil to get token
                com.google.android.gms.auth.GoogleAuthUtil.getToken(
                    context,
                    account.account!!,
                    "oauth2:https://www.googleapis.com/auth/drive.appdata"
                )
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }
}