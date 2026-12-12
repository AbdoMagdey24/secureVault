package com.example.securevault

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
