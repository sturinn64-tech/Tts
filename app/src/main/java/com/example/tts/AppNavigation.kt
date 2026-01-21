package com.example.tts

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tts.ui.theme.login.LoginScreen
import com.example.tts.ui.theme.main.MainScreen
import com.example.tts.ui.theme.main.HistoryScreen
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AppNavigation() {
    val auth = FirebaseAuth.getInstance()
    var currentUser by remember { mutableStateOf(auth.currentUser) }

    LaunchedEffectWithAuthListener(auth) { user ->
        currentUser = user
    }

    if (currentUser != null) {
        MainRoute(user = currentUser!!, onSignOut = {
            auth.signOut()
            currentUser = null
        })
    } else {
        LoginScreen()
    }
}

@Composable
fun MainRoute(
    user: com.google.firebase.auth.FirebaseUser,
    onSignOut: () -> Unit
) {
    val viewModel: com.example.tts.ui.theme.main.MainViewModel = viewModel()
    var currentScreen by remember { mutableStateOf("main") }

    androidx.compose.runtime.LaunchedEffect(user.uid) {
        viewModel.loadMessages(userId = user.uid)
    }

    when (currentScreen) {
        "main" -> {
            val hasPermission = androidx.core.content.ContextCompat.checkSelfPermission(
                androidx.compose.ui.platform.LocalContext.current,
                android.Manifest.permission.RECORD_AUDIO
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED

            com.example.tts.ui.theme.main.MainScreen(
                user = user,
                onGoToHistory = { currentScreen = "history" },
                hasRecordPermission = hasPermission,
                onSignOut = onSignOut,
                onSaveRecording = { fileName ->
                    viewModel.saveRecording(fileName, user.uid)
                }
            )
        }
        "history" -> com.example.tts.ui.theme.main.HistoryScreen(
            uiState = viewModel.uiState.collectAsState().value,
            onBack = { currentScreen = "main" },
            onSignOut = onSignOut,
            viewModel = viewModel
        )
    }
}