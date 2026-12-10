package uk.ac.chester.fieldjournal.ui.screens

import android.content.Context
import androidx.activity.compose.LocalActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import uk.ac.chester.fieldjournal.ui.theme.FieldJournalTheme

private const val ALLOWED_AUTHENTICATORS = BIOMETRIC_WEAK or DEVICE_CREDENTIAL

fun deviceHasScreenLock(context: Context): Boolean =
    BiometricManager.from(context).canAuthenticate(ALLOWED_AUTHENTICATORS) ==
        BiometricManager.BIOMETRIC_SUCCESS

@Composable
fun LockScreen(
    onUnlocked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activity = LocalActivity.current as FragmentActivity
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var promptShown by rememberSaveable { mutableStateOf(false) }

    val prompt = remember {
        BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(
                    result: BiometricPrompt.AuthenticationResult
                ) {
                    onUnlocked()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    errorMessage = errString.toString()
                }
            }
        )
    }

    val promptInfo = remember {
        BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock Field Journal")
            .setSubtitle("Use your fingerprint or screen lock")
            .setAllowedAuthenticators(ALLOWED_AUTHENTICATORS)
            .build()
    }

    val unlock = {
        errorMessage = null
        prompt.authenticate(promptInfo)
    }

    LaunchedEffect(Unit) {
        if (!promptShown) {
            promptShown = true
            unlock()
        }
    }

    LockContent(
        errorMessage = errorMessage,
        onUnlock = unlock,
        modifier = modifier
    )
}

@Composable
fun LockContent(
    errorMessage: String?,
    onUnlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Field Journal is locked",
            style = MaterialTheme.typography.titleLarge
        )
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
        }
        Button(onClick = onUnlock) {
            Text("Unlock")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LockContentPreview() {
    FieldJournalTheme {
        LockContent(
            errorMessage = null,
            onUnlock = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LockContentErrorPreview() {
    FieldJournalTheme {
        LockContent(
            errorMessage = "Authentication cancelled",
            onUnlock = {}
        )
    }
}
