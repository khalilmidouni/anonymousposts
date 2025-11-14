package com.example.anonymousposts.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.anonymousposts.data.model.Post
import com.example.anonymousposts.data.repository.PostRepository
import com.example.anonymousposts.utils.Resource
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val repository = PostRepository()

    private val _posts = MutableLiveData<Resource<List<Post>>>()
    val posts: LiveData<Resource<List<Post>>> = _posts

    private val _reportStatus = MutableLiveData<Resource<Unit>>()
    val reportStatus: LiveData<Resource<Unit>> = _reportStatus

    private var currentPage = 1
    private var isLoading = false

    init {
        loadPosts()
    }

    /**
     * Charger les posts
     */
    fun loadPosts(refresh: Boolean = false) {
        if (isLoading) return

        if (refresh) {
            currentPage = 1
        }

        isLoading = true
        _posts.value = Resource.Loading()

        viewModelScope.launch {
            val result = repository.getPosts(currentPage)
            _posts.value = result
            isLoading = false

            if (result is Resource.Success) {
                currentPage++
            }
        }
    }

    /**
     * Rafraîchir les posts
     */
    fun refreshPosts() {
        loadPosts(refresh = true)
    }

    /**
     * Signaler un post
     */
    fun reportPost(postId: String, reason: String) {
        viewModelScope.launch {
            _reportStatus.value = Resource.Loading()
            val result = repository.reportPost(postId, reason)
            _reportStatus.value = result
        }
    }
}