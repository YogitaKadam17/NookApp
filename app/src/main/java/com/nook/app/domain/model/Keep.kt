package com.nook.app.domain.model

enum class KeepKind {
    LINK,
    TEXT
}

data class Keep(
    val id: Long = 0,
    val kind: KeepKind = KeepKind.LINK,
    val url: String? = null,
    val title: String? = null,
    val note: String? = null,
    val colorIndex: Int = 0,
    val isRead: Boolean = false,
    val createdAt: Long,
    val lastOpenedAt: Long? = null
)
