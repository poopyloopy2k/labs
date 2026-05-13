package com.shvarsman.guessthenumber

import android.content.Context
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import kotlinx.coroutines.flow.Flow
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

// Сериализатор для настроек приложения
object AppSettingsSerializer : Serializer<AppSettings> {
    override val defaultValue: AppSettings = AppSettings.getDefaultInstance()
    override suspend fun readFrom(input: InputStream): AppSettings = AppSettings.parseFrom(input)
    override suspend fun writeTo(t: AppSettings, output: OutputStream) = t.writeTo(output)
}

// Сериализатор для профиля пользователя
object UserProfileSerializer : Serializer<UserProfile> {
    override val defaultValue: UserProfile = UserProfile.getDefaultInstance()
    override suspend fun readFrom(input: InputStream): UserProfile = UserProfile.parseFrom(input)
    override suspend fun writeTo(t: UserProfile, output: OutputStream) = t.writeTo(output)
}

val Context.appProtoStore by dataStore("settings.pb", AppSettingsSerializer)
val Context.userProtoStore by dataStore("user_profile.pb", UserProfileSerializer)

class ProtoManager(private val context: Context) {

    val appSettingsFlow: Flow<AppSettings> = context.appProtoStore.data
    val userProfileFlow: Flow<UserProfile> = context.userProtoStore.data

    suspend fun incrementLaunchCount() {
        context.appProtoStore.updateData { current ->
            current.toBuilder().setLaunchCount(current.launchCount + 1).build()
        }
    }

    suspend fun ensureUniqueId() {
        context.appProtoStore.updateData { current ->
            if (current.uniqueId.isNullOrEmpty()) {
                current.toBuilder().setUniqueId(UUID.randomUUID().toString()).build()
            } else current
        }
    }

    suspend fun saveBestScore(score: Int) {
        context.appProtoStore.updateData { it.toBuilder().setBestScore(score).build() }
    }

    suspend fun login(email: String, pass: String) {
        context.userProtoStore.updateData {
            it.toBuilder().setEmail(email).setPassword(pass).setIsLoggedIn(true).build()
        }
    }
}