package com.nook.app.ui.navigation

sealed class Screen(val route: String) {

    data object Home : Screen("home")

    data object Write : Screen("write")

    data object WriteEditor : Screen("write_editor/{entryId}?type={type}") {
        const val ARG_ENTRY_ID = "entryId"
        const val ARG_TYPE = "type"

        fun createRoute(entryId: Long, type: String? = null): String {
            val route = "write_editor/$entryId"
            return if (type != null) "$route?type=$type" else route
        }
    }

    data object Read : Screen("read")

    data object Reader : Screen("reader/{bookId}") {
        const val ARG_BOOK_ID = "bookId"

        fun createRoute(bookId: Long): String = "reader/$bookId"
    }

    data object Do : Screen("do")

    data object Notes : Screen("notes")

    data object NoteEditor : Screen("note_editor/{noteId}") {
        const val ARG_NOTE_ID = "noteId"

        fun createRoute(noteId: Long): String = "note_editor/$noteId"
    }

    companion object {
        val bottomNavRoutes = setOf(
            Home.route,
            Write.route,
            Read.route,
            Do.route,
            Notes.route
        )
    }
}
