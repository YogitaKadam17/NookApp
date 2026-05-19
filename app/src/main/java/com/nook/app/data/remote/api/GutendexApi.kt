package com.nook.app.data.remote.api

import com.nook.app.data.remote.dto.SearchResultDto
import retrofit2.http.GET
import retrofit2.http.Query

interface GutendexApi {

    @GET("books/")
    suspend fun getBooks(
        @Query("search") search: String? = null,
        @Query("topic") topic: String? = null
    ): SearchResultDto
}
