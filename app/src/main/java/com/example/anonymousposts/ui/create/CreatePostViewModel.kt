package com.example.anonymousposts.ui.create

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.anonymousposts.data.model.PostResponse
import com.example.anonymousposts.data.repository.PostRepository
import com.example.anonymousposts.utils.Constants
import com.example.anonymousposts.utils.Resource
import kotlinx.coroutines.launch

class CreatePostViewModel : ViewModel() {

    private val repository = PostRepository()

    private val _createPostStatus = MutableLiveData<Resource<PostResponse>>()
    val createPostStatus: LiveData<Resource<PostResponse>> = _createPostStatus

    /**
     * Créer un post
     */
    fun createPost(content: String) {  // ← AJOUT DE L'ACCOLADE ICI
        // Validation
        if (content.isBlank()) {
            _createPostStatus.value = Resource.Error("Le contenu ne peut pas être vide")
            return
        }

        if (content.length < Constants.MIN_POST_LENGTH) {
            _createPostStatus.value = Resource.Error("Le contenu est trop court (min ${Constants.MIN_POST_LENGTH} caractères)")
            return
        }

        if (content.length > Constants.MAX_POST_LENGTH) {
            _createPostStatus.value = Resource.Error("Le contenu est trop long (max ${Constants.MAX_POST_LENGTH} caractères)")
            return
        }

        // Envoyer le post
        _createPostStatus.value = Resource.Loading()

        viewModelScope.launch {
            val result = repository.createPost(content.trim())
            _createPostStatus.value = result
        }
    }

    /**
     * Réinitialiser le statut
     */
    fun resetStatus() {
        _createPostStatus.value = null
    }
}