package org.alphacode.hopeflow

import kotlinx.browser.localStorage

actual object SessionStorage {
    actual fun saveRefreshToken(token: String) {
        localStorage.setItem("hopeflow_refresh_token", token)
    }

    actual fun getRefreshToken(): String? {
        return localStorage.getItem("hopeflow_refresh_token")
    }

    actual fun clearRefreshToken() {
        localStorage.removeItem("hopeflow_refresh_token")
    }
}