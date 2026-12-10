package uk.ac.chester.fieldjournal.data

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

class PhotoStore(private val context: Context) {

    private val photosDirectory: File
        get() = File(context.filesDir, "photos").apply { mkdirs() }

    fun createPhotoFile(): File =
        File(photosDirectory, "photo_${System.currentTimeMillis()}.jpg")

    fun uriFor(file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    fun delete(path: String) {
        File(path).delete()
    }
}
