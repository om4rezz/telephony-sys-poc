package com.toters.customerapp.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface BackendService {
    @POST("v1/calls/mask")
    suspend fun triggerMaskedCall(@Body request: MaskedCallRequest): Response<Unit>

    @GET("v1/health")
    suspend fun checkHealth(): Response<Unit>
}
