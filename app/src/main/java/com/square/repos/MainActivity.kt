package com.square.repos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.square.repos.presentation.theme.SquareReposTheme
import com.square.repos.presentation.ui.screens.RepositoriesScreen
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main Activity serving as the entry point of the application.
 *
 * @author Krunal Pujara
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SquareReposTheme {
                RepositoriesScreen()
            }
        }
    }
}
