package com.example.data.security

import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

sealed interface BiometricAvailability {
    data object Ready : BiometricAvailability
    data object NotEnrolled : BiometricAvailability
    data object HardwareUnavailable : BiometricAvailability
    data object Unavailable : BiometricAvailability
}

object BiometricHelper {
    const val ALLOWED_AUTHENTICATORS = BIOMETRIC_STRONG or BIOMETRIC_WEAK

    fun checkAvailability(context: Context): BiometricAvailability {
        return try {
            val manager = BiometricManager.from(context)
            when (manager.canAuthenticate(ALLOWED_AUTHENTICATORS)) {
                BiometricManager.BIOMETRIC_SUCCESS -> BiometricAvailability.Ready
                BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricAvailability.NotEnrolled
                BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> BiometricAvailability.HardwareUnavailable
                else -> BiometricAvailability.Unavailable
            }
        } catch (_: Exception) {
            BiometricAvailability.Unavailable
        }
    }

    fun isDeviceCredentialAvailable(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return false
        return try {
            val manager = BiometricManager.from(context)
            manager.canAuthenticate(ALLOWED_AUTHENTICATORS or DEVICE_CREDENTIAL) == BiometricManager.BIOMETRIC_SUCCESS
        } catch (_: Exception) {
            false
        }
    }

    fun findFragmentActivity(context: Context): FragmentActivity? {
        var current = context
        while (current is ContextWrapper) {
            if (current is FragmentActivity) return current
            current = current.baseContext
        }
        return current as? FragmentActivity
    }

    fun launchEnrollBiometrics(context: Context): Boolean {
        return try {
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Intent(Settings.ACTION_BIOMETRIC_ENROLL).apply {
                    putExtra(Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED, ALLOWED_AUTHENTICATORS)
                }
            } else {
                Intent(Settings.ACTION_SECURITY_SETTINGS)
            }
            if (findFragmentActivity(context) == null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            try {
                val fallback = Intent(Settings.ACTION_SECURITY_SETTINGS)
                if (findFragmentActivity(context) == null) {
                    fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    fun launchPrompt(
        activity: FragmentActivity,
        title: String = "StudyXTasleem Entry Lock",
        subtitle: String = "Verify fingerprint or face recognition to access study materials",
        negativeText: String = "Use Key (Ayangamer95)",
        allowDeviceCredential: Boolean = false,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
        onCancelled: () -> Unit = {},
        onFallbackRequested: () -> Unit = {}
    ) {
        if (activity.isFinishing || activity.isDestroyed) {
            onError("Activity is not active. Enter access key Ayangamer95.")
            return
        }
        try {
            val executor = ContextCompat.getMainExecutor(activity)
            val prompt = BiometricPrompt(
                activity,
                executor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        super.onAuthenticationSucceeded(result)
                        onSuccess()
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        super.onAuthenticationError(errorCode, errString)
                        when (errorCode) {
                            BiometricPrompt.ERROR_NEGATIVE_BUTTON -> onFallbackRequested()
                            BiometricPrompt.ERROR_USER_CANCELED,
                            BiometricPrompt.ERROR_CANCELED -> onCancelled()
                            BiometricPrompt.ERROR_LOCKOUT ->
                                onError("Too many failed attempts. Wait 30 seconds or enter key Ayangamer95.")
                            BiometricPrompt.ERROR_LOCKOUT_PERMANENT ->
                                onError("Biometric sensor locked. Unlock your device or enter key Ayangamer95.")
                            BiometricPrompt.ERROR_NO_BIOMETRICS ->
                                onError("No fingerprint or face enrolled. Use device PIN or key Ayangamer95.")
                            else -> onError(errString.toString())
                        }
                    }

                    override fun onAuthenticationFailed() {
                        super.onAuthenticationFailed()
                        onError("Fingerprint or face not recognized. Try again.")
                    }
                }
            )
            val builder = BiometricPrompt.PromptInfo.Builder()
                .setTitle(title)
                .setSubtitle(subtitle)
                .setConfirmationRequired(false)

            if (allowDeviceCredential && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                builder.setAllowedAuthenticators(ALLOWED_AUTHENTICATORS or DEVICE_CREDENTIAL)
            } else {
                builder
                    .setNegativeButtonText(negativeText)
                    .setAllowedAuthenticators(ALLOWED_AUTHENTICATORS)
            }

            prompt.authenticate(builder.build())
        } catch (e: Exception) {
            onError(e.localizedMessage ?: "Biometric prompt unavailable. Enter key Ayangamer95.")
        }
    }
}
