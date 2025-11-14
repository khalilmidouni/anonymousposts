package com.example.anonymousposts.ui.create

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.anonymousposts.databinding.ActivityCreatePostBinding
import com.example.anonymousposts.utils.Constants
import com.example.anonymousposts.utils.Resource

class CreatePostActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreatePostBinding
    private lateinit var viewModel: CreatePostViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreatePostBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configuration Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Navigation back
        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }

        // Initialiser ViewModel
        viewModel = ViewModelProvider(this)[CreatePostViewModel::class.java]

        // Setup character counter
        setupCharacterCounter()

        // Setup publish button
        binding.btnPublish.setOnClickListener {
            val content = binding.etContent.text.toString()

            if (content.isBlank()) {
                Toast.makeText(this, "Veuillez écrire quelque chose", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.createPost(content)
        }

        // Observer le statut de création
        observeCreatePostStatus()
    }

    private fun setupCharacterCounter() {
        binding.etContent.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val length = s?.length ?: 0
                binding.tvCharCount.text = "$length / ${Constants.MAX_POST_LENGTH}"

                // Changer la couleur si proche de la limite
                if (length > Constants.MAX_POST_LENGTH * 0.9) {
                    binding.tvCharCount.setTextColor(getColor(android.R.color.holo_red_dark))
                } else {
                    binding.tvCharCount.setTextColor(
                        getColor(android.R.color.darker_gray)
                    )
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun observeCreatePostStatus() {
        viewModel.createPostStatus.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    showLoading(true)
                }

                is Resource.Success -> {
                    showLoading(false)

                    val data = resource.data
                    if (data != null) {
                        when (data.data?.status) {
                            "approved" -> {
                                showSuccessDialog(
                                    "Post publié !",
                                    "Votre post a été publié avec succès."
                                )
                            }
                            "pending" -> {
                                showSuccessDialog(
                                    "Post en attente",
                                    "Votre post est en cours de modération. Il sera publié après vérification."
                                )
                            }
                            "rejected" -> {
                                showErrorDialog(
                                    "Post rejeté",
                                    "Votre post a été rejeté automatiquement. Veuillez respecter les règles de la communauté."
                                )
                            }
                            else -> {
                                showSuccessDialog("Post envoyé", data.message)
                            }
                        }
                    }
                }

                is Resource.Error -> {
                    showLoading(false)
                    Toast.makeText(
                        this,
                        "Erreur: ${resource.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }

                else -> {
                    // État initial
                }
            }
        }
    }

    private fun showSuccessDialog(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK") { _, _ ->
                finish() // Retourner à MainActivity
            }
            .setCancelable(false)
            .show()
    }

    private fun showErrorDialog(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnPublish.isEnabled = !show
        binding.etContent.isEnabled = !show
    }

    override fun onBackPressed() {
        val content = binding.etContent.text.toString()

        if (content.isNotBlank()) {
            AlertDialog.Builder(this)
                .setTitle("Abandonner le post ?")
                .setMessage("Votre post ne sera pas sauvegardé.")
                .setPositiveButton("Abandonner") { _, _ ->
                    super.onBackPressed()
                }
                .setNegativeButton("Continuer", null)
                .show()
        } else {
            super.onBackPressed()
        }
    }
}