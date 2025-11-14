package com.example.anonymousposts.data.model

import com.google.gson.annotations.SerializedName

data class Post(
    @SerializedName("id")
    val id: String = "",

    @SerializedName("content")
    val content: String = "",

    @SerializedName("timestamp")
    val timestamp: String = "",

    @SerializedName("status")
    val status: String = "",

    @SerializedName("moderationScore")
    val moderationScore: Double = 0.0,

    @SerializedName("views")
    val views: Int = 0,

    @SerializedName("reports")
    val reports: Int = 0,

    @SerializedName("createdAt")
    val createdAt: String = ""
)