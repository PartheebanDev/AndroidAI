package com.parthee.cleanarchitecture

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.initialize
import com.parthee.cleanarchitecture.sampler.SamplingPlaygroundScreen
import com.parthee.cleanarchitecture.ui.theme.CleanArchitectureTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Firebase App Check with Debug Provider for local debugging
        Firebase.initialize(this)
        Firebase.appCheck.installAppCheckProviderFactory(
            if (BuildConfig.DEBUG) {
                println("APP_CHECK - ON DEBUG SIMULATOR MODE ************************")
                DebugAppCheckProviderFactory.getInstance()
            } else {
                println("APP_CHECK - ON RELEASE MODE ************************")
                PlayIntegrityAppCheckProviderFactory.getInstance()
            }
        )

        setContent {
            CleanArchitectureTheme {
                SamplingPlaygroundScreen()
            }
        }
    }
}
