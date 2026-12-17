package com.example.composejob.data

import io.github.jan.supabase.auth.exception.AuthErrorCode
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import java.io.IOException

class OfflineException : Exception()
class EmailTakenException : Exception()
class WrongPasswordException : Exception()

private const val EmailTaken = "There's already an account with that email. Log in instead."

/** What to tell the user about an error. */
fun Throwable.userMessage(): String = when (this) {
    is OfflineException, is HttpRequestException, is HttpRequestTimeoutException, is IOException ->
        "Can't connect. Check your internet and try again."
    is EmailTakenException -> EmailTaken
    is WrongPasswordException -> "That isn't your current password."
    is AuthRestException -> when (errorCode) {
        AuthErrorCode.InvalidCredentials -> "That email and password don't match an account."
        AuthErrorCode.EmailNotConfirmed -> "Open the link in the email we sent you first."
        AuthErrorCode.UserAlreadyExists, AuthErrorCode.EmailExists -> EmailTaken
        AuthErrorCode.WeakPassword -> "Choose a stronger password, with letters and numbers."
        AuthErrorCode.SamePassword -> "That's already your password. Choose a different one."
        AuthErrorCode.ValidationFailed -> "Enter a full email address, such as ama@example.com."
        AuthErrorCode.OverEmailSendRateLimit, AuthErrorCode.OverRequestRateLimit ->
            "Too many attempts. Wait a while and try again."
        AuthErrorCode.EmailAddressNotAuthorized ->
            "JobDash can't send emails to that address yet. Please contact support."
        AuthErrorCode.SignupDisabled -> "New accounts are closed at the moment."
        else -> when (error) {
            "email_address_invalid" -> "That email address doesn't work. Check it and try again."
            else -> "Something went wrong with your login. Try again."
        }
    }
    is RestException -> {
        val details = message.orEmpty()
        when {
            "one_active_booking" in details -> "You've already asked. See it under Jobs."
            "listing_closed" in details -> "This listing has just closed."
            "status_not_allowed" in details -> "This job has changed. Go back and check it."
            "row-level security" in details -> "That isn't allowed. They may have left JobDash."
            else -> "Something went wrong. Try again."
        }
    }
    else -> "Something went wrong. Try again."
}
