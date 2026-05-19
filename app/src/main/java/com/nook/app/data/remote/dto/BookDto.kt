package com.nook.app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class BookDto(
    val id: Int,
    val title: String,
    val authors: List<AuthorDto>?,
    @SerializedName("formats")
    val formats: Map<String, String>?,
    @SerializedName("cover_image")
    val coverImage: String?
)

data class AuthorDto(
    val name: String
)
