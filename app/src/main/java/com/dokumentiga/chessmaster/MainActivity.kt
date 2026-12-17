package com.dokumentiga.chessmaster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.dokumentiga.chessmaster.ui.ChessMasterApp
import com.dokumentiga.chessmaster.ui.theme.ChessMasterTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChessMasterTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ChessMasterApp()
                }
            }
        }
    }
}
