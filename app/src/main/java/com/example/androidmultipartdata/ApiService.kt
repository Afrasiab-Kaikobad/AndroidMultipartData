package com.example.androidmultipartdata

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ApiService {
    @Multipart
    @POST("api/users")
    suspend fun uploadUser(
        @Part file: MultipartBody.Part?,
        @Part("name") name: RequestBody,
        @Part("dob") dob: RequestBody,
        @Part("gender") gender: RequestBody
    ): Response<UserResponse>

    @GET("api/users")
    suspend fun getUsers(): Response<List<UserResponse>>
}