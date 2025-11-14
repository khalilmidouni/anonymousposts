package com.example.anonymousposts.data.repository

import com.example.anonymousposts.data.model.Post
import com.example.anonymousposts.data.model.PostResponse
import com.example.anonymousposts.data.remote.RetrofitClient
import com.example.anonymousposts.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PostRepository {

    private val apiService = RetrofitClient.apiService

    /**
     * Récupérer la liste des posts
     */
    suspend fun getPosts(page: Int = 1): Resource<List<Post>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getPosts(page)

                if (response.isSuccessful && response.body() != null) {
                    val apiResponse = response.body()!!

                    if (apiResponse.success && apiResponse.data != null) {
                        Resource.Success(apiResponse.data)
                    } else {
                        Resource.Error(apiResponse.message ?: "Erreur inconnue")
                    }
                } else {
                    Resource.Error("Erreur serveur: ${response.code()}")
                }
            } catch (e: Exception) {
                Resource.Error("Erreur réseau: ${e.localizedMessage ?: "Connexion impossible"}")
            }
        }
    }

    /**
     * Créer un nouveau post
     */
    suspend fun createPost(content: String): Resource<PostResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val body = mapOf("content" to content)
                val response = apiService.createPost(body)

                if (response.isSuccessful && response.body() != null) {
                    val postResponse = response.body()!!

                    if (postResponse.success) {
                        Resource.Success(postResponse)
                    } else {
                        Resource.Error(postResponse.message)
                    }
                } else {
                    Resource.Error("Erreur serveur: ${response.code()}")
                }
            } catch (e: Exception) {
                Resource.Error("Erreur réseau: ${e.localizedMessage ?: "Connexion impossible"}")
            }
        }
    }

    /**
     * Signaler un post
     */
    suspend fun reportPost(postId: String, reason: String): Resource<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val body = mapOf("reason" to reason)
                val response = apiService.reportPost(postId, body)

                if (response.isSuccessful) {
                    Resource.Success(Unit)
                } else {
                    Resource.Error("Erreur lors du signalement")
                }
            } catch (e: Exception) {
                Resource.Error("Erreur réseau: ${e.localizedMessage}")
            }
        }
    }
}