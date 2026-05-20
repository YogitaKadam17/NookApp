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

    data object Keeps : Screen("keeps")

    data object KeepEditor : Screen("keep_editor/{keepId}") {
        const val ARG_KEEP_ID = "keepId"

        fun createRoute(keepId: Long): String = "keep_editor/$keepId"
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
            Keeps.route,
            Do.route,
            Notes.route
        )
    }
}
