package com.eyeq.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eyeq.app.core.datastore.UserSettings
import com.eyeq.app.core.datastore.UserSettingsDataStore
import com.eyeq.app.core.navigation.EyeQNavHost
import com.eyeq.app.core.theme.EyeQTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsDataStore: UserSettingsDataStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by settingsDataStore.settings.collectAsStateWithLifecycle(
                initialValue = UserSettings()
            )
            EyeQTheme(settings = settings) {
                EyeQNavHost()
            }
        }
    }
}
