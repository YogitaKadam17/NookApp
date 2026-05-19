package com.nook.app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class SearchResultDto(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<BookDto>
)

data class OpenLibraryCoverResponse(
    @SerializedName("cover_url")
    val coverUrl: String? = null
)
