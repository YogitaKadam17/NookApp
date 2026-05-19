package com.nook.app.data.remote.api

import retrofit2.http.GET
import retrofit2.http.Path

interface OpenLibraryApi {

    /**
     * Cover image by Open Library cover id.
     * Example: /b/id/12345-M.jpg
     */
    @GET("b/id/{coverId}-{size}.jpg")
    suspend fun getCoverById(
        @Path("coverId") coverId: String,
        @Path("size") size: String = "M"
    ): okhttp3.ResponseBody

    /**
     * Cover image by ISBN.
     * Example: /b/isbn/9780142437230-M.jpg
     */
    @GET("b/isbn/{isbn}-{size}.jpg")
    suspend fun getCoverByIsbn(
        @Path("isbn") isbn: String,
        @Path("size") size: String = "M"
    ): okhttp3.ResponseBody
}
