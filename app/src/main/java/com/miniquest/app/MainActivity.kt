package com.miniquest.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.miniquest.app.ui.theme.AppViewModel
import com.miniquest.app.ui.theme.HomeScreen
import com.miniquest.app.ui.theme.MiniQuestTheme

class MainActivity : ComponentActivity() {
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
            } else {
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            requestPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
        }

        val viewModel: AppViewModel by viewModels { AppViewModel.Factory }

        setContent {
            MiniQuestTheme {
                HomeScreen(viewModel = viewModel)
            }
        }
    }
}