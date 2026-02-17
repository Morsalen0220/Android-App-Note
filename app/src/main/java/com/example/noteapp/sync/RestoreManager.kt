package com.example.noteapp.sync


import android.content.Context
import android.util.Log
import com.example.noteapp.data.DatabaseHelper
import com.example.noteapp.data.Note
import com.example.noteapp.security.AesEncryption
import com.example.noteapp.util.JsonConverter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RestoreManager(private val context: Context) {

    private val dbHelper = DatabaseHelper(context)
    private val encryption = AesEncryption()
    private val authManager = AuthManager(context)

    suspend fun restoreBackup(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            // Get access token
            val account = authManager.getLastSignedInAccount()
                ?: return@withContext Result.failure(Exception("Please sign in with Google first."))

            val email = account.email 
                ?: return@withContext Result.failure(Exception("Email not found in account"))

            val googleAccount = account.account 
                ?: return@withContext Result.failure(Exception("Google account details not found. Please sign out and sign in again."))

            Log.d("RestoreManager", "Getting token for: ${account.email}")
            val accessToken = getOAuthToken(googleAccount)
                ?: return@withContext Result.failure(Exception("Failed to get Google Drive access. Please check your internet connection."))

            // Find backup file
            val driveClient = DriveRestClient(accessToken)
            val fileId = driveClient.findBackupFile()
                ?: return@withContext Result.failure(Exception("No backup found on Google Drive. Did you create a backup before clearing data?"))

            // Download backup
            val encrypted = driveClient.downloadBackup(fileId)
                ?: return@withContext Result.failure(Exception("Failed to download backup from Drive."))

            // Decrypt
            val decrypted = try {
                encryption.decrypt(encrypted, email)
            } catch (e: Exception) {
                Log.e("RestoreManager", "Decryption error", e)
                return@withContext Result.failure(Exception("Security error: Backup found but cannot be decrypted. This happens if app data was cleared. In a real app, you'd need a recovery password."))
            }
            
            val json = String(decrypted)

            // Parse JSON
            val notes = try {
                JsonConverter.jsonToNotes(json)
            } catch (e: Exception) {
                return@withContext Result.failure(Exception("Failed to read backup data format."))
            }

            if (notes.isEmpty()) {
                return@withContext Result.failure(Exception("Backup is empty. No notes to restore."))
            }

            // Clear existing and insert restored
            dbHelper.deleteAllNotes()
            notes.forEach { note ->
                dbHelper.insertNote(Note(
                    title = note.title,
                    content = note.content,
                    emotion = note.emotion,
                    timestamp = note.timestamp
                ))
            }

            Result.success(notes.size)
        } catch (e: Exception) {
            Log.e("RestoreManager", "Restore failed", e)
            Result.failure(Exception(e.localizedMessage ?: e.message ?: "Unknown restore error occurred"))
        }
    }

    private suspend fun getOAuthToken(account: android.accounts.Account): String? {
        return withContext(Dispatchers.IO) {
            try {
                com.google.android.gms.auth.GoogleAuthUtil.getToken(
                    context,
                    account,
                    "oauth2:https://www.googleapis.com/auth/drive.appdata"
                )
            } catch (e: Exception) {
                Log.e("RestoreManager", "Token error: ${e.message}")
                null
            }
        }
    }
}
