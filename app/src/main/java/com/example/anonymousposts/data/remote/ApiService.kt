package com.example.anonymousposts.data.remote

import com.example.anonymousposts.data.model.ApiResponse
import com.example.anonymousposts.data.model.Post
import com.example.anonymousposts.data.model.PostResponse
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @GET("posts")
    suspend fun getPosts(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ApiResponse<List<Post>>>

    @POST("posts")
    suspend fun createPost(
        @Body postContent: Map<String, String>
    ): Response<PostResponse>

    @GET("posts/{id}")
    suspend fun getPostById(
        @Path("id") postId: String
    ): Response<ApiResponse<Post>>

    @POST("posts/{id}/report")
    suspend fun reportPost(
        @Path("id") postId: String,
        @Body reason: Map<String, String>
    ): Response<ApiResponse<Unit>>
}