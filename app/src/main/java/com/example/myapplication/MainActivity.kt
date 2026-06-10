package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.coroutineScope
import com.arkivanov.decompose.defaultComponentContext
import com.example.myapplication.domain.repository.AuthRepository
import com.example.myapplication.presentation.root.RootComponent
import com.example.myapplication.ui.RootContent
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import org.koin.core.parameter.parametersOf

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val rootContext = defaultComponentContext()
        val rootComponent = get<RootComponent> { parametersOf(rootContext) }

        val authRepository: AuthRepository = get()
        lifecycle.coroutineScope.launch {
            authRepository.checkAuthStatus()
        }

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background
                ) {
                    RootContent(component = rootComponent)
                }
            }

        }
    }
}