package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "account_profiles")
data class AccountProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val accountTag: String = "",
    val baseUrl: String = "",
    val homePath: String = "/",
    val loginPath: String = "/#/login",
    val giftPath: String = "/#/main/RedeemGift",
    val accountPath: String = "/#/main",
    val gamePath: String = "/#/home/AllLotteryGames/WinGo?id=1",
    val accentIndex: Int = 0,
    val isEnabled: Boolean = true,
    val sortOrder: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun resolveUrl(route: ProfileRoute): String {
        val cleanBase = baseUrl.trim().trimEnd('/')
        if (cleanBase.isEmpty()) return ""
        val normalizedBase = if (cleanBase.startsWith("http://") || cleanBase.startsWith("https://")) {
            cleanBase
        } else {
            "https://$cleanBase"
        }
        val path = when (route) {
            ProfileRoute.HOME -> homePath
            ProfileRoute.LOGIN -> loginPath
            ProfileRoute.GIFT -> giftPath
            ProfileRoute.ACCOUNT -> accountPath
            ProfileRoute.WINGO -> gamePath
        }.trim()
        return if (path.isEmpty()) {
            normalizedBase
        } else if (path.startsWith("http://") || path.startsWith("https://")) {
            path
        } else if (path.startsWith("/") || path.startsWith("#") || path.startsWith("?")) {
            "$normalizedBase$path"
        } else {
            "$normalizedBase/$path"
        }
    }
}

enum class ProfileRoute(val label: String) {
    HOME("Home"),
    LOGIN("Login"),
    GIFT("Gift Page"),
    ACCOUNT("Account"),
    WINGO("Wingo")
}

@Entity(tableName = "tg_monitors")
data class TgMonitorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val label: String,
    val channelHandle: String,
    val gameTag: String,
    val isActive: Boolean = true,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "code_history")
data class CodeHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val code: String,
    val profileScope: String,
    val actionLabel: String,
    val timestamp: Long = System.currentTimeMillis()
)
