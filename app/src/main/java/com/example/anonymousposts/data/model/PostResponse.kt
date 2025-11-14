package com.example.anonymousposts.data.model

import com.google.gson.annotations.SerializedName

data class PostResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: PostData?
)

data class PostData(
    @SerializedName("postId")
    val postId: String,

    @SerializedName("status")
    val status: String,

    @SerializedName("approved")
    val approved: Boolean
)