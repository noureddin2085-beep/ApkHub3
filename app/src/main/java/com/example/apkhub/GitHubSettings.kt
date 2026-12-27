package com.example.apkhub

import android.content.Context

data class GitHubConfig(val owner: String, val token: String, val org: String)

object GitHubSettings {
    private fun prefs(c: Context) = c.getSharedPreferences("github", Context.MODE_PRIVATE)

    fun load(c: Context): GitHubConfig? {
        val owner = prefs(c).getString("owner", "").orEmpty()
        val token = prefs(c).getString("token", "").orEmpty()
        val org = prefs(c).getString("org", "").orEmpty()
        return if (owner.isBlank() || token.isBlank()) null else GitHubConfig(owner, token, org)
    }

    fun save(c: Context, owner: String, token: String, org: String) {
        prefs(c).edit().putString("owner", owner.trim()).putString("token", token.trim())
            .putString("org", org.trim()).apply()
    }
}
