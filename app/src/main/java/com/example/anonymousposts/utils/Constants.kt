package com.example.anonymousposts.utils

object Constants {
    // IMPORTANT: Remplacez par l'IP de votre machine (pas localhost sur émulateur Android)
    // Pour trouver votre IP: tapez "ipconfig" dans cmd et cherchez "IPv4"
    const val BASE_URL = "http://10.0.2.2:3000/api/" // Pour émulateur Android
    // const val BASE_URL = "http://192.168.1.X:3000/api/" // Pour téléphone physique

    const val POSTS_PER_PAGE = 20
    const val MAX_POST_LENGTH = 1000
    const val MIN_POST_LENGTH = 3
}