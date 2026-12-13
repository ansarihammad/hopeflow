package org.alphacode.hopeflow

expect object SessionStorage {
    fun saveRefreshToken(token: String)
    fun getRefreshToken(): String?
    fun clearRefreshToken()
}