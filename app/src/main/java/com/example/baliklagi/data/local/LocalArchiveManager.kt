package com.example.baliklagi.data.local

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class LocalArchiveItem(
    val fileName: String,
    val lastModified: Long,
    val sizeBytes: Long
)

class LocalArchiveManager(private val context: Context) {

    private val archiveDir: File
        get() {
            val dir = File(context.filesDir, "baliklagi_archives")
            if (!dir.exists()) {
                dir.mkdirs()
            }
            return dir
        }

    suspend fun saveTextFile(fileName: String, content: String): Result<File> = withContext(Dispatchers.IO) {
        try {
            val file = File(archiveDir, fileName)
            file.writeText(content)
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun listArchiveFiles(): Result<List<LocalArchiveItem>> = withContext(Dispatchers.IO) {
        try {
            val files = archiveDir.listFiles()?.filter { it.isFile && it.name.endsWith(".txt") } ?: emptyList()
            val items = files.map {
                LocalArchiveItem(
                    fileName = it.name,
                    lastModified = it.lastModified(),
                    sizeBytes = it.length()
                )
            }.sortedByDescending { it.lastModified }
            Result.success(items)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun readArchiveFile(fileName: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val file = File(archiveDir, fileName)
            if (file.exists()) {
                Result.success(file.readText())
            } else {
                Result.failure(Exception("File tidak ditemukan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteArchiveFile(fileName: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val file = File(archiveDir, fileName)
            if (file.exists() && file.delete()) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Gagal menghapus file"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
