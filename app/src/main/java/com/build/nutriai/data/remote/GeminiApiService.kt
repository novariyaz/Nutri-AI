package com.build.nutriai.data.remote

import com.build.nutriai.data.remote.model.GeminiRequest
import com.build.nutriai.data.remote.model.GeminiResponse
import retrofit2.Response
import retrofit2.http.*

interface GeminiApiService {
    @POST("{path}")
    suspend fun generateContent(
        @Path("path", encoded = true) path: String,
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): Response<GeminiResponse>

    @GET("v1beta/models")
    suspend fun listModels(
        @Query("key") apiKey: String
    ): Response<okhttp3.ResponseBody>
}
