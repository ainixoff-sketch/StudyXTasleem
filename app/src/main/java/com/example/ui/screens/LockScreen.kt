package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.security.BiometricAvailability
import com.example.data.security.BiometricHelper
import com.example.data.security.SecurityPreferences
import com.example.ui.components.StatusPill
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface

@Composable
fun LockScreen(
    biometricEnabled: Boolean,
    autoTriggerBiometric: Boolean = true,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val activity = remember(context) { BiometricHelper.findFragmentActivity(context) }
    var bioAvailability by remember(context) { mutableStateOf(BiometricHelper.checkAvailability(context)) }
    var deviceCredAvailable by remember(context) { mutableStateOf(BiometricHelper.isDeviceCredentialAvailable(context)) }

    var accessKeyInput by remember { mutableStateOf("") }
    var showKey by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isPromptActive by remember { mutableStateOf(false) }
    var hasAutoPrompted by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                bioAvailability = BiometricHelper.checkAvailability(context)
                deviceCredAvailable = BiometricHelper.isDeviceCredentialAvailable(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val pulseTransition = rememberInfiniteTransition(label = "lock_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    val orbitAngle by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lock_orbit"
    )

    fun triggerBiometric(useDeviceCredentialFallback: Boolean = false) {
        bioAvailability = BiometricHelper.checkAvailability(context)
        deviceCredAvailable = BiometricHelper.isDeviceCredentialAvailable(context)
        val canUseBio = bioAvailability == BiometricAvailability.Ready
        val canUsePin = useDeviceCredentialFallback && deviceCredAvailable
        if (activity != null &&
            activity.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) &&
            (canUseBio || canUsePin)
        ) {
            errorMessage = null
            statusMessage = if (canUseBio) {
                "Waiting for fingerprint or facial recognition..."
            } else {
                "Waiting for device PIN / pattern..."
            }
            isPromptActive = true
            BiometricHelper.launchPrompt(
                activity = activity,
                title = "StudyXTasleem Biometric Lock",
                subtitle = "Authenticate to access study materials & class schedules",
                negativeText = "Use Key (Ayangamer95)",
                allowDeviceCredential = canUsePin,
                onSuccess = {
                    isPromptActive = false
                    statusMessage = null
                    onUnlocked()
                },
                onError = { msg ->
                    isPromptActive = false
                    statusMessage = null
                    errorMessage = msg
                },
                onCancelled = {
                    isPromptActive = false
                    statusMessage = "Biometric scan cancelled. Tap button below or enter key Ayangamer95."
                },
                onFallbackRequested = {
                    isPromptActive = false
                    statusMessage = "Enter fallback key Ayangamer95 below to unlock."
                }
            )
        } else {
            isPromptActive = false
            statusMessage = null
            errorMessage = when (bioAvailability) {
                BiometricAvailability.NotEnrolled -> "No fingerprint or face enrolled. Enroll in settings or enter key Ayangamer95."
                BiometricAvailability.HardwareUnavailable -> "Biometric sensor temporarily unavailable. Enter key Ayangamer95."
                BiometricAvailability.Unavailable -> "Biometric hardware unavailable on this device. Enter key Ayangamer95."
                BiometricAvailability.Ready -> "Unable to open BiometricPrompt right now. Enter key Ayangamer95."
            }
        }
    }

    LaunchedEffect(biometricEnabled, bioAvailability, autoTriggerBiometric) {
        if (autoTriggerBiometric &&
            !hasAutoPrompted &&
            biometricEnabled &&
            bioAvailability == BiometricAvailability.Ready &&
            activity != null
        ) {
            kotlinx.coroutines.delay(350L)
            if (activity.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                hasAutoPrompted = true
                triggerBiometric()
            }
        }
    }

    fun submitAccessKey() {
        if (SecurityPreferences.verifyAccessKey(accessKeyInput)) {
            errorMessage = null
            statusMessage = null
            onUnlocked()
        } else {
            errorMessage = context.getString(R.string.lock_invalid_key_error)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianBg, ObsidianSurface, Color(0xFF06111D))
                )
            )
            .safeDrawingPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatusPill(
                text = "STUDYXTASLEEM // BIOMETRIC ENTRY",
                color = ElectricCyan
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(108.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val pad = 3.dp.toPx()
                    val arcSize = Size(size.width - pad * 2, size.height - pad * 2)
                    val arcOffset = Offset(pad, pad)
                    drawArc(
                        color = ElectricCyan.copy(alpha = 0.85f),
                        startAngle = orbitAngle,
                        sweepAngle = 95f,
                        useCenter = false,
                        topLeft = arcOffset,
                        size = arcSize,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = CyberGold.copy(alpha = 0.75f),
                        startAngle = orbitAngle + 180f,
                        sweepAngle = 75f,
                        useCenter = false,
                        topLeft = arcOffset,
                        size = arcSize,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(102.dp)
                        .scale(pulseScale)
                        .alpha(pulseAlpha)
                        .clip(CircleShape)
                        .border(2.dp, ElectricCyan, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .border(1.dp, CyberGold.copy(alpha = 0.45f), CircleShape)
                        .background(ObsidianBg)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.tasleem_lock_emblem_1795965313162),
                        contentDescription = "StudyXTasleem biometric shield emblem",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.lock_brand_title),
                    style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 1.5.sp),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.lock_subtitle),
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricCyan.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ObsidianCard,
                border = BorderStroke(
                    1.dp,
                    Brush.linearGradient(
                        listOf(ElectricCyan.copy(alpha = 0.45f), ObsidianBorder)
                    )
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = NeonEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Biometric Study Gate",
                                style = MaterialTheme.typography.titleMedium,
                                color = NeonEmerald
                            )
                        }
                        StatusPill(
                            text = when {
                                !biometricEnabled -> "KEY ONLY"
                                isPromptActive -> "SCANNING"
                                bioAvailability == BiometricAvailability.Ready -> "SENSOR READY"
                                bioAvailability == BiometricAvailability.NotEnrolled -> "NOT ENROLLED"
                                else -> "FALLBACK"
                            },
                            color = when {
                                !biometricEnabled -> CyberGold
                                bioAvailability == BiometricAvailability.Ready -> NeonEmerald
                                else -> CyberGold
                            }
                        )
                    }

                    Text(
                        text = "Authenticate with fingerprint or facial recognition to unlock class schedules, notes, and study modules.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (biometricEnabled) {
                        Button(
                            onClick = {
                                triggerBiometric(
                                    useDeviceCredentialFallback = bioAvailability != BiometricAvailability.Ready && deviceCredAvailable
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("lock_biometric_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (bioAvailability == BiometricAvailability.Ready || deviceCredAvailable) {
                                    NeonEmerald
                                } else {
                                    ObsidianSurface
                                },
                                contentColor = if (bioAvailability == BiometricAvailability.Ready || deviceCredAvailable) {
                                    Color(0xFF002116)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.Face,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = when {
                                    bioAvailability == BiometricAvailability.Ready -> stringResource(R.string.lock_biometric_button)
                                    deviceCredAvailable -> "Unlock with Device PIN / Lock"
                                    bioAvailability == BiometricAvailability.NotEnrolled -> "Biometric Not Enrolled"
                                    bioAvailability == BiometricAvailability.HardwareUnavailable -> "Biometric Sensor Busy"
                                    else -> "Biometric Unavailable"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (bioAvailability == BiometricAvailability.NotEnrolled) {
                            OutlinedButton(
                                onClick = {
                                    if (!BiometricHelper.launchEnrollBiometrics(context)) {
                                        errorMessage = "Unable to open device security settings."
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("lock_enroll_biometric_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.65f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = null,
                                    tint = CyberGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.lock_biometric_enroll_button),
                                    color = CyberGold
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = statusMessage != null) {
                        Text(
                            text = statusMessage.orEmpty(),
                            color = ElectricCyan,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag("lock_status_text")
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = ObsidianBorder
                        )
                        Text(
                            text = "OR ACCESS KEY",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = ObsidianBorder
                        )
                    }

                    OutlinedTextField(
                        value = accessKeyInput,
                        onValueChange = {
                            accessKeyInput = it
                            errorMessage = null
                        },
                        label = { Text(stringResource(R.string.lock_passkey_label)) },
                        placeholder = {
                            Text(
                                stringResource(R.string.lock_passkey_placeholder),
                                fontFamily = MonoFontFamily
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Key, contentDescription = null, tint = ElectricCyan)
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { showKey = !showKey },
                                modifier = Modifier.testTag("lock_toggle_visibility")
                            ) {
                                Icon(
                                    imageVector = if (showKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle access key visibility"
                                )
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { submitAccessKey() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = ObsidianBorder,
                            focusedLabelColor = ElectricCyan
                        ),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = MonoFontFamily),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lock_passkey_input")
                    )

                    AnimatedVisibility(visible = errorMessage != null) {
                        Text(
                            text = errorMessage.orEmpty(),
                            color = CrimsonAlert,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag("lock_error_text")
                        )
                    }

                    OutlinedButton(
                        onClick = { submitAccessKey() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("lock_unlock_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.65f))
                    ) {
                        Icon(
                            Icons.Default.LockOpen,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.lock_unlock_button),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = ElectricCyan
                        )
                    }
                }
            }

            Text(
                text = "Made in Tasleem • Fallback Key: Ayangamer95",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF07090F)
@Composable
private fun LockScreenPreview() {
    com.example.ui.theme.TasleemTheme {
        LockScreen(
            biometricEnabled = true,
            onUnlocked = {}
        )
    }
}
