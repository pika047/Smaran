package com.smaran.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.smaran.app.language.StoredLanguage
import com.smaran.app.navigation.SmaranNavHost
import com.smaran.core.ui.theme.SmaranTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    /** Shows the language chosen in Smaran on Android 12 and older. */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(StoredLanguage.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmaranTheme {
                SmaranNavHost()
            }
        }
    }
}
