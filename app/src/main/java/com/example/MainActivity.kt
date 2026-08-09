package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.AppLockOverlay
import com.example.ui.navigation.AppNavHost
import com.example.ui.theme.IdeaVaultTheme
import com.example.ui.viewmodel.IdeaVaultViewModel

class MainActivity : FragmentActivity() {
  private val viewModel: IdeaVaultViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val isDarkMode by viewModel.isDarkMode.collectAsState()
      val isAppLocked by viewModel.isAppLocked.collectAsState()
      val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsState()
      val navController = rememberNavController()

      IdeaVaultTheme(darkTheme = isDarkMode) {
        Box(modifier = Modifier.fillMaxSize()) {
          AppNavHost(
            navController = navController,
            viewModel = viewModel
          )

          AppLockOverlay(
            isLocked = isAppLocked,
            onUnlockAttempt = { pin -> viewModel.unlockApp(pin) },
            isBiometricEnabled = isBiometricEnabled,
            onBiometricClick = { triggerBiometricPrompt() }
          )
        }
      }
    }
  }

  override fun onStart() {
    super.onStart()
    viewModel.checkAppLockOnStartOrResume()
  }

  override fun onStop() {
    super.onStop()
    viewModel.lockApp()
  }

  private fun triggerBiometricPrompt() {
    val biometricManager = BiometricManager.from(this)
    val canAuth = biometricManager.canAuthenticate(
      BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK
    )
    if (canAuth == BiometricManager.BIOMETRIC_SUCCESS) {
      val executor = ContextCompat.getMainExecutor(this)
      val prompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
          viewModel.unlockAppWithBiometric()
        }
        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
          // Fallback to PIN entry
        }
      })
      val promptInfo = BiometricPrompt.PromptInfo.Builder()
        .setTitle("Unlock IdeaVault")
        .setSubtitle("Use your biometric credential to access your vault")
        .setNegativeButtonText("Use PIN")
        .build()

      prompt.authenticate(promptInfo)
    }
  }
}
