package com.build.nutriai.data.remote

import com.build.nutriai.data.remote.model.GeminiRequest
import com.build.nutriai.data.remote.model.GeminiResponse
import retrofit2.Response
import retrofit2.http.*

interface GeminiApiService {
    @POST("{path}")
    suspend fun generateContent(
        @Path(value = "path", encoded = true) path: String,
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): Response<GeminiResponse>
}
