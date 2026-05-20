package com.nook.app.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object NookMigrations {

    /** Replaced the old books table with keeps (link bookmarks). */
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL("DROP TABLE IF EXISTS `books`")
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `keeps` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `url` TEXT NOT NULL,
                    `title` TEXT,
                    `note` TEXT,
                    `colorIndex` INTEGER NOT NULL,
                    `isRead` INTEGER NOT NULL,
                    `createdAt` INTEGER NOT NULL,
                    `lastOpenedAt` INTEGER
                )
                """.trimIndent()
            )
        }
    }

    /** Keeps: optional URL + kind (link vs text note). */
    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `keeps_new` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `kind` TEXT NOT NULL,
                    `url` TEXT,
                    `title` TEXT,
                    `note` TEXT,
                    `colorIndex` INTEGER NOT NULL,
                    `isRead` INTEGER NOT NULL,
                    `createdAt` INTEGER NOT NULL,
                    `lastOpenedAt` INTEGER
                )
                """.trimIndent()
            )
            database.execSQL(
                """
                INSERT INTO `keeps_new` (
                    `id`, `kind`, `url`, `title`, `note`,
                    `colorIndex`, `isRead`, `createdAt`, `lastOpenedAt`
                )
                SELECT
                    `id`, 'LINK', `url`, `title`, `note`,
                    `colorIndex`, `isRead`, `createdAt`, `lastOpenedAt`
                FROM `keeps`
                """.trimIndent()
            )
            database.execSQL("DROP TABLE `keeps`")
            database.execSQL("ALTER TABLE `keeps_new` RENAME TO `keeps`")
        }
    }

    val ALL = arrayOf(MIGRATION_1_2, MIGRATION_2_3)
}
