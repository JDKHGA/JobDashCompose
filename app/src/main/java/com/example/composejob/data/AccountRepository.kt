package com.example.composejob.data

import android.net.Uri
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.exception.AuthErrorCode
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

sealed interface Session {
    data object Loading : Session
    data object LoggedOut : Session

    /** Logged in, but other people have nothing to see yet */
    data object NeedsProfile : Session

    /** Opened a password reset link */
    data object NeedsPassword : Session
    data class Ready(val profile: Profile) : Session
    data class Failed(val error: Throwable) : Session
}

/** The user's login and their public profile. */
object AccountRepository {
    const val MinPasswordLength = 8

    // Supabase only follows these if they're on its list of redirect URLs. See the README.
    private const val ConfirmedLink = "jobdash://auth/confirmed"
    private const val PasswordLink = "jobdash://auth/password"

    private val auth get() = supabase.auth
    private val profiles get() = supabase.from("profiles")
    private val needsPassword = MutableStateFlow(false)

    /** Something to tell the user after they open a link from an email */
    val linkMessage = MutableStateFlow<String?>(null)

    val email: String get() = auth.currentUserOrNull()?.email.orEmpty()

    @OptIn(ExperimentalCoroutinesApi::class)
    fun session(): Flow<Session> = combine(logins(), needsPassword, ::Pair)
        .distinctUntilChanged()
        .flatMapLatest { (login, needsPassword) ->
            when {
                login !is Login.In -> flowOf(
                    when (login) {
                        Login.Offline -> Session.Failed(OfflineException())
                        Login.Out -> Session.LoggedOut
                        else -> Session.Loading
                    }
                )
                needsPassword -> flowOf(Session.NeedsPassword)
                else -> watchProfile(login.id)
                    .map { if (it == null) Session.NeedsProfile else Session.Ready(it) }
                    .onStart { emit(Session.Loading) }
                    .catch { emit(Session.Failed(it)) }
            }
        }

    private sealed interface Login {
        data object Unknown : Login
        data object Out : Login
        data object Offline : Login
        data class In(val id: String) : Login
    }

    private fun logins(): Flow<Login> = auth.sessionStatus.map { status ->
        when (status) {
            SessionStatus.Initializing -> Login.Unknown
            is SessionStatus.Authenticated -> {
                val id = checkNotNull(status.session.user ?: auth.retrieveUserForCurrentSession(true)).id
                userId.value = id
                Login.In(id)
            }
            is SessionStatus.NotAuthenticated -> {
                userId.value = null
                Login.Out
            }
            // Supabase keeps trying
            is SessionStatus.RefreshFailure -> userId.value?.let(Login::In) ?: Login.Offline
        }
    }

    suspend fun logIn(email: String, password: String) {
        linkMessage.value = null
        auth.signInWith(Email) {
            this.email = email.trim()
            this.password = password
        }
    }

    /** True if the user is logged in, false if they must first open a link sent to their email. */
    suspend fun signUp(firstName: String, lastName: String, email: String, password: String): Boolean {
        val user = auth.signUpWith(Email, ConfirmedLink) {
            this.email = email.trim()
            this.password = password
            data = buildJsonObject {
                put("first_name", firstName.trim())
                put("last_name", lastName.trim())
            }
        }
        // How Supabase answers when the address already has an account
        if (user?.identities?.isEmpty() == true) throw EmailTakenException()
        return auth.currentSessionOrNull() != null
    }

    suspend fun resendConfirmation(email: String) =
        auth.resendEmail(OtpType.Email.SIGNUP, email.trim(), redirectUrl = ConfirmedLink)

    suspend fun sendPasswordReset(email: String) =
        auth.resetPasswordForEmail(email.trim(), PasswordLink)

    /** Finishes what a link from one of our emails started. */
    suspend fun openLink(link: Uri) {
        if (link.scheme != "jobdash" || link.host != "auth") return
        val isReset = link.path == "/password"
        val code = link.getQueryParameter("code")
        try {
            if (code != null) {
                auth.exchangeCodeForSession(code)
                needsPassword.value = isReset
                return
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Asked for on another phone, or already used. The address is confirmed all the same.
            if (!isReset) {
                linkMessage.value = "Your email is confirmed. Log in to carry on."
                return
            }
        }
        linkMessage.value = "That link has expired or was already used. Ask for a new one."
    }

    /** After opening a password reset link. */
    suspend fun setNewPassword(password: String) {
        auth.updateUser { this.password = password }
        needsPassword.value = false
    }

    suspend fun logOut() {
        try {
            auth.signOut()
        } finally {
            // Forget the login even when offline
            auth.clearSession()
            needsPassword.value = false
        }
    }

    suspend fun changePassword(current: String, new: String) {
        confirmPassword(current)
        auth.updateUser { password = new }
    }

    private suspend fun confirmPassword(password: String) {
        try {
            logIn(email, password)
        } catch (e: AuthRestException) {
            throw if (e.errorCode == AuthErrorCode.InvalidCredentials) WrongPasswordException() else e
        }
    }

    /** The address changes once the user opens the links sent to both addresses. */
    suspend fun changeEmail(password: String, newEmail: String) {
        confirmPassword(password)
        auth.updateUser(redirectUrl = ConfirmedLink) { email = newEmail.trim() }
    }

    /** Deletes the login, profile, photos and listings. Others keep their jobs and chats. */
    suspend fun deleteAccount(password: String) {
        confirmPassword(password)
        deleteAllMyPhotos()
        supabase.postgrest.rpc("delete_my_account")
        auth.clearSession()
    }

    /** The first and last name given at sign-up. */
    fun signUpName(): Pair<String, String> {
        val data = auth.currentUserOrNull()?.userMetadata
        fun read(key: String) = data?.get(key)?.jsonPrimitive?.content.orEmpty()
        return read("first_name") to read("last_name")
    }

    /** @param oldPhoto where the photo being replaced is stored */
    suspend fun saveProfile(
        firstName: String,
        lastName: String,
        city: String,
        bio: String,
        photo: Picture?,
        oldPhoto: String?
    ) {
        val path = when (photo) {
            null -> null
            is Picture.Stored -> photo.path
            is Picture.Picked -> storePhoto(photo, withSmall = false)
        }
        profiles.upsert(Profile(myId, firstName.trim(), lastName.trim(), city, bio.trim(), path))
        changed(Table.PROFILES)
        if (oldPhoto != null && oldPhoto != path) deletePhotos(listOf(oldPhoto))
    }

    /** Null if the account was deleted. */
    fun watchProfile(id: String): Flow<Profile?> = watch(Table.PROFILES) {
        profiles.select { filter { eq("id", id) } }.decodeSingleOrNull<Profile>()
    }
}
