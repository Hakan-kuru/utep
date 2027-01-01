package com.hakankuru.utep_android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.hakankuru.utep_android.core.session.SessionManager
import com.hakankuru.utep_android.core.session.SessionStore
import com.hakankuru.utep_android.ui.navigation.UtepNavHost
import com.hakankuru.utep_android.ui.theme.UtepandroidTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var sessionStore: SessionStore

    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UtepandroidTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    UtepNavHost(sessionStore = sessionStore, sessionManager = sessionManager)
                }
            }
        }
    }
}
