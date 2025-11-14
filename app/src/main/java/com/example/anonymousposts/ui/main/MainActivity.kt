package com.example.anonymousposts.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.anonymousposts.R
import com.example.anonymousposts.data.model.Post
import com.example.anonymousposts.databinding.ActivityMainBinding
import com.example.anonymousposts.ui.create.CreatePostActivity
import com.example.anonymousposts.utils.Resource

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var postAdapter: PostAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configuration Toolbar
        setSupportActionBar(binding.toolbar)

        // Initialiser ViewModel
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        // Setup RecyclerView
        setupRecyclerView()

        // Setup SwipeRefresh
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refreshPosts()
        }

        // Setup FAB
        binding.fabCreatePost.setOnClickListener {
            val intent = Intent(this, CreatePostActivity::class.java)
            startActivity(intent)
        }

        // Setup Retry Button
        binding.retryButton.setOnClickListener {
            viewModel.refreshPosts()
        }

        // Observer les posts
        observePosts()

        // Observer le statut de signalement
        observeReportStatus()
    }

    override fun onResume() {
        super.onResume()
        // Rafraîchir les posts quand on revient sur l'écran
        viewModel.refreshPosts()
    }

    private fun setupRecyclerView() {
        postAdapter = PostAdapter { post ->
            showReportDialog(post)
        }

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = postAdapter
            setHasFixedSize(true)
        }
    }

    private fun observePosts() {
        viewModel.posts.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    showLoading(true)
                    hideError()
                    hideEmptyState()
                }

                is Resource.Success -> {
                    showLoading(false)
                    hideError()

                    val posts = resource.data ?: emptyList()

                    if (posts.isEmpty()) {
                        showEmptyState()
                    } else {
                        hideEmptyState()
                        postAdapter.submitList(posts)
                    }
                }

                is Resource.Error -> {
                    showLoading(false)
                    showError(resource.message ?: "Erreur inconnue")
                }

                else -> {
                    // État initial
                }
            }

            // Arrêter le SwipeRefresh
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun observeReportStatus() {
        viewModel.reportStatus.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    // Optionnel: montrer un loading
                }

                is Resource.Success -> {
                    Toast.makeText(
                        this,
                        "Post signalé avec succès",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                is Resource.Error -> {
                    Toast.makeText(
                        this,
                        "Erreur: ${resource.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                else -> {
                    // État initial
                }
            }
        }
    }

    private fun showReportDialog(post: Post) {
        val reasons = arrayOf(
            "Contenu inapproprié",
            "Harcèlement",
            "Spam",
            "Fausses informations",
            "Autre"
        )

        AlertDialog.Builder(this)
            .setTitle("Signaler ce post")
            .setItems(reasons) { _, which ->
                val reason = reasons[which]
                viewModel.reportPost(post.id, reason)
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.recyclerView.visibility = if (show) View.GONE else View.VISIBLE
    }

    private fun showError(message: String) {
        binding.errorState.visibility = View.VISIBLE
        binding.errorMessage.text = message
        binding.recyclerView.visibility = View.GONE
    }

    private fun hideError() {
        binding.errorState.visibility = View.GONE
    }

    private fun showEmptyState() {
        binding.emptyState.visibility = View.VISIBLE
        binding.recyclerView.visibility = View.GONE
    }

    private fun hideEmptyState() {
        binding.emptyState.visibility = View.GONE
        binding.recyclerView.visibility = View.VISIBLE
    }
}