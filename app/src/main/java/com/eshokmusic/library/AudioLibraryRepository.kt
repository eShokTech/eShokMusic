package com.eshokmusic.library

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore

object AudioLibraryRepository {

    fun loadTracks(context: Context): List<AudioTrack> {
        val collection = MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.RELATIVE_PATH
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.SIZE} > 0"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
        val tracks = mutableListOf<AudioTrack>()

        context.contentResolver.query(
            collection,
            projection,
            selection,
            null,
            sortOrder
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val folderColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.RELATIVE_PATH)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val albumId = cursor.getLong(albumIdColumn)
                val contentUri = ContentUris.withAppendedId(collection, id)
                tracks += AudioTrack(
                    id = id,
                    title = cursor.getString(titleColumn).orEmpty().ifBlank { "Audio sin título" },
                    artist = cursor.getString(artistColumn).orEmpty().let {
                        if (it == "<unknown>") "Artista desconocido" else it
                    },
                    album = cursor.getString(albumColumn).orEmpty().let {
                        if (it == "<unknown>") "Álbum desconocido" else it
                    },
                    albumId = albumId,
                    durationMs = cursor.getLong(durationColumn),
                    contentUri = contentUri,
                    folder = cursor.getString(folderColumn).orEmpty().trimEnd('/')
                        .ifBlank { "Almacenamiento interno" }
                )
            }
        }
        return tracks
    }

    fun albums(tracks: List<AudioTrack>): List<AudioAlbum> =
        tracks.groupBy { it.albumId }
            .map { (id, songs) ->
                AudioAlbum(
                    id = id,
                    title = songs.first().album,
                    artist = songs.first().artist,
                    trackCount = songs.size
                )
            }
            .sortedBy { it.title.lowercase() }

    fun folders(tracks: List<AudioTrack>): List<AudioFolder> =
        tracks.groupBy { it.folder }
            .map { (path, songs) -> AudioFolder(path, songs.size) }
            .sortedBy { it.path.lowercase() }
}
