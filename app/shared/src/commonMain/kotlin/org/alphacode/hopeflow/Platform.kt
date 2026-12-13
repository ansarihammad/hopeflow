package org.alphacode.hopeflow

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform