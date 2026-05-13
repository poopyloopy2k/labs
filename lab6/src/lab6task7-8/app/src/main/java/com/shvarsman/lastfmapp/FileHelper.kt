package com.shvarsman.lastfmapp

import android.content.Context
import java.io.File

object FileHelper {
    private const val FILE_NAME = "saved_tracks.txt"

    fun saveTracksToFile(context: Context, tracks: List<Track>) {
        val file = File(context.filesDir, FILE_NAME)

        context.openFileOutput(FILE_NAME, Context.MODE_APPEND).use { output ->
            tracks.forEach { track ->
                val id = if (track.mbid.isNullOrEmpty()) "NO_ID" else track.mbid
                val line = "$id;${track.artist.name};${track.name};${track.playcount};${track.listeners}\n"
                output.write(line.toByteArray())
            }
        }
    }

    fun readTracksFromFile(context: Context): List<String> {
        val file = File(context.filesDir, FILE_NAME)
        if (!file.exists()) return emptyList()
        return file.readLines()
    }
}