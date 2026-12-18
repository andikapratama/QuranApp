package com.quranapp.android.db

import androidx.room3.Room
import com.quranapp.android.db.searchindex.SearchIndexDatabase
import okio.Path

fun createDesktopDatabaseBuilders(databaseDirectory: Path): DatabaseBuilders {
    val dir = databaseDirectory.toFile().apply { mkdirs() }
    fun path(name: String): String = dir.resolve(name).absolutePath

    return DatabaseBuilders(
        user = Room.databaseBuilder<UserDatabase>(
            name = path("user_db"),
        ),
        quran = Room.databaseBuilder<QuranDatabase>(
            name = path(QURAN_DATABASE_NAME),
        ),
        externalQuran = Room.databaseBuilder<ExternalQuranDatabase>(
            name = path("quranapp_external"),
        ),
        searchIndex = Room.databaseBuilder<SearchIndexDatabase>(
            name = path("SearchIndex.db"),
        ),
    )
}
