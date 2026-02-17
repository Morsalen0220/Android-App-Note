package com.example.noteapp.sync

import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class DriveRestClient(private val accessToken: String) {

    companion object {
        private const val DRIVE_API_BASE = "https://www.googleapis.com/drive/v3"
        private const val UPLOAD_URL = "https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart"
        private const val APP_DATA_FOLDER = "appDataFolder"
        private const val BACKUP_FILENAME = "backup.dat"
    }

    fun uploadBackup(data: ByteArray): String? {
        return try {
            val boundary = "----NotesLiteBoundary${System.currentTimeMillis()}"
            val lineSeparator = "\r\n"

            val url = URL(UPLOAD_URL)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "multipart/related; boundary=$boundary")
            }

            val metadata = JSONObject().apply {
                put("name", BACKUP_FILENAME)
                put("parents", org.json.JSONArray().put(APP_DATA_FOLDER))
            }

            connection.outputStream.use { output ->
                val writer = OutputStreamWriter(output, "UTF-8")

                // metadata part
                writer.write("--$boundary$lineSeparator")
                writer.write("Content-Type: application/json; charset=UTF-8$lineSeparator$lineSeparator")
                writer.write(metadata.toString())
                writer.write(lineSeparator)

                // data part
                writer.write("--$boundary$lineSeparator")
                writer.write("Content-Type: application/octet-stream$lineSeparator$lineSeparator")
                writer.flush()

                output.write(data)
                output.flush()

                writer.write(lineSeparator)
                writer.write("--$boundary--$lineSeparator")
                writer.flush()
            }

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = BufferedReader(InputStreamReader(connection.inputStream)).use {
                    it.readText()
                }
                val json = JSONObject(response)
                json.getString("id")
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun findBackupFile(): String? {
        return try {
            val url = URL("$DRIVE_API_BASE/files?spaces=$APP_DATA_FOLDER&q=name='$BACKUP_FILENAME'")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Authorization", "Bearer $accessToken")
            }

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = BufferedReader(InputStreamReader(connection.inputStream)).use {
                    it.readText()
                }
                val json = JSONObject(response)
                val files = json.getJSONArray("files")

                if (files.length() > 0) {
                    files.getJSONObject(0).getString("id")
                } else {
                    null
                }
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun downloadBackup(fileId: String): ByteArray? {
        return try {
            val url = URL("$DRIVE_API_BASE/files/$fileId?alt=media")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Authorization", "Bearer $accessToken")
            }

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream.use { it.readBytes() }
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun deleteBackup(fileId: String): Boolean {
        return try {
            val url = URL("$DRIVE_API_BASE/files/$fileId")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "DELETE"
                setRequestProperty("Authorization", "Bearer $accessToken")
            }

            connection.responseCode == HttpURLConnection.HTTP_NO_CONTENT
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
