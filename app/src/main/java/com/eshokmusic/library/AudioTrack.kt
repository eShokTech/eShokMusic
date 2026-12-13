package com.eshokmusic.library

import android.net.Uri

data class AudioTrack(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val contentUri: Uri,
    val folder: String
)

data class AudioAlbum(
    val id: Long,
    val title: String,
    val artist: String,
    val trackCount: Int
)

data class AudioFolder(
    val path: String,
    val trackCount: Int
)
