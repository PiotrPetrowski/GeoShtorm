package com.example.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class MediaType(val subDirName: String, val mimeType: String, val defaultExt: String) {
    PHOTO("GeoShtorm_Photos", "image/jpeg", "jpg"),
    VIDEO("GeoShtorm_Videos", "video/mp4", "mp4"),
    AUDIO("GeoShtorm_Audio", "audio/mp4", "m4a")
}

/**
 * Utility for saving media files (Photos, Videos, Audio messages) locally to device storage
 * formatted with user name and first letter of surname:
 * Format: <UserName>_<FirstLetterOfSurname>_<yyyyMMdd_HHmmss>.<ext>
 */
object MediaStorageUtils {
    private const val TAG = "MediaStorageUtils"

    /**
     * Generates standard file name: <UserName>_<FirstLetterOfSurname>_<Timestamp>.<ext>
     */
    fun generateFileName(
        firstName: String,
        lastName: String,
        type: MediaType,
        extension: String = type.defaultExt
    ): String {
        val cleanFirst = firstName.trim().replace(Regex("[^a-zA-Zа-яА-Я0-9_]"), "").ifBlank { "User" }
        val cleanLast = lastName.trim().replace(Regex("[^a-zA-Zа-яА-Я0-9_]"), "")
        val surnameInitial = if (cleanLast.isNotBlank()) cleanLast.substring(0, 1).uppercase(Locale.getDefault()) else "X"

        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        return "${cleanFirst}_${surnameInitial}_${timestamp}.${extension.removePrefix(".")}"
    }

    /**
     * Automatically saves a Bitmap photo to the device's Pictures/GeoShtorm_Photos directory.
     */
    fun savePhotoToDevice(
        context: Context,
        bitmap: Bitmap,
        firstName: String,
        lastName: String
    ): File? {
        val fileName = generateFileName(firstName, lastName, MediaType.PHOTO, "jpg")
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/${MediaType.PHOTO.subDirName}")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
                    }
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    context.contentResolver.update(uri, values, null, null)
                }
            }

            // Also ensure a local persistent file copy in app/external storage directory
            val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), MediaType.PHOTO.subDirName)
            if (!dir.exists()) dir.mkdirs()
            val localFile = File(dir, fileName)
            FileOutputStream(localFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            Log.d(TAG, "Photo saved successfully: ${localFile.absolutePath}")
            localFile
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save photo: ${e.message}")
            null
        }
    }

    /**
     * Automatically saves raw bytes (Audio / Video / Photo) to the appropriate device folder.
     */
    fun saveMediaBytesToDevice(
        context: Context,
        bytes: ByteArray,
        type: MediaType,
        firstName: String,
        lastName: String,
        extension: String = type.defaultExt
    ): File? {
        val fileName = generateFileName(firstName, lastName, type, extension)
        return try {
            val envDirType = when (type) {
                MediaType.PHOTO -> Environment.DIRECTORY_PICTURES
                MediaType.VIDEO -> Environment.DIRECTORY_MOVIES
                MediaType.AUDIO -> Environment.DIRECTORY_MUSIC
            }

            val dir = File(context.getExternalFilesDir(envDirType), type.subDirName)
            if (!dir.exists()) dir.mkdirs()
            val targetFile = File(dir, fileName)
            FileOutputStream(targetFile).use { out ->
                out.write(bytes)
            }
            Log.d(TAG, "Media ${type.name} saved to ${targetFile.absolutePath}")
            targetFile
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save ${type.name}: ${e.message}")
            null
        }
    }

    /**
     * Copies video from URI into the local device GeoShtorm_Videos folder.
     */
    fun saveVideoUriToDevice(
        context: Context,
        sourceUri: Uri,
        firstName: String,
        lastName: String
    ): File? {
        val fileName = generateFileName(firstName, lastName, MediaType.VIDEO, "mp4")
        return try {
            val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_MOVIES), MediaType.VIDEO.subDirName)
            if (!dir.exists()) dir.mkdirs()
            val targetFile = File(dir, fileName)

            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            }
            Log.d(TAG, "Video saved to ${targetFile.absolutePath}")
            targetFile
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save video URI: ${e.message}")
            null
        }
    }
}
