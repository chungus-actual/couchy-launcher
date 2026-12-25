package com.conreo.couchytv.data

import android.Manifest
import android.net.Uri
import android.os.Build
import android.os.Environment
import java.io.File

/**
 * Fork: the reels wallpaper's source. Every video file in [dir] (relative to shared storage or a plugged-in drive, e.g.
 * "Movies/Reels"), as file URIs ExoPlayer plays in place. Drop a file in the folder and it joins the
 * rotation; nothing is copied. Needs [PERMISSION] (asked for when Reels is picked in the wallpaper
 * settings); without it the list is empty and the launcher falls through to the next wallpaper.
 */
object Reels {
    /** READ_MEDIA_VIDEO from Android 13, the storage permission before it. */
    val PERMISSION: String =
        if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_VIDEO
        else Manifest.permission.READ_EXTERNAL_STORAGE

    private val TYPES = setOf("mp4", "mkv", "webm", "mov", "m4v")

    fun list(dir: String): List<String> {
        @Suppress("DEPRECATION")
        val shared = Environment.getExternalStorageDirectory()
        // shared storage first, then any drive plugged into the box
        val drives = File("/storage").listFiles().orEmpty().filter { it.name != "emulated" && it.name != "self" }
        for (root in listOf(shared) + drives) {
            val found = File(root, dir.trim('/')).listFiles { f -> f.isFile && f.extension.lowercase() in TYPES && f.length() > 0 }
            if (!found.isNullOrEmpty()) return found.sortedBy { it.name }.map { Uri.fromFile(it).toString() }
        }
        return emptyList()
    }
}
