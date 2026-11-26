package com.endroid.mic

import android.Manifest
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.endroid.mic.audio.MicLoopback
import com.endroid.mic.data.UserSettings
import com.endroid.mic.ui.MicTheme
import com.endroid.mic.ui.RootScreen

class MainActivity : ComponentActivity() {
    private var loopback: MicLoopback? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val am = getSystemService(AUDIO_SERVICE) as AudioManager
        loopback = MicLoopback(am)
        val repo = (application as MicApp).settingsRepository

        setContent {
            val settings by repo.settings.collectAsState(initial = UserSettings())
            var showSettings by remember { mutableStateOf(false) }
            var listening by remember { mutableStateOf(false) }

            val permissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission(),
            ) { granted ->
                if (granted) {
                    loopback?.start()
                    listening = true
                }
            }

            fun hasMicPermission(): Boolean =
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.RECORD_AUDIO,
                ) == PackageManager.PERMISSION_GRANTED

            fun onPressStart() {
                if (hasMicPermission()) {
                    loopback?.start()
                    listening = true
                } else {
                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            }

            fun onPressEnd() {
                loopback?.stop()
                listening = false
            }

            MicTheme(themeMode = settings.themeMode, palette = settings.colorPalette) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    RootScreen(
                        settings = settings,
                        listening = listening,
                        showSettings = showSettings,
                        onOpenSettings = { showSettings = true },
                        onCloseSettings = { showSettings = false },
                        repository = repo,
                        onMicPress = { onPressStart() },
                        onMicRelease = { onPressEnd() },
                        hasPermission = hasMicPermission(),
                        onRequestPermission = {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        },
                    )
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        loopback?.stop()
    }

    override fun onDestroy() {
        loopback?.stop()
        super.onDestroy()
    }
}
