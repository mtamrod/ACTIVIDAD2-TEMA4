package com.example.actividad2_tema4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.actividad2_tema4.ui.theme.ACTIVIDAD2TEMA4Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ACTIVIDAD2TEMA4Theme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "principal") {
                    composable("principal") {
                        PantallaPrincipal(
                            onMapaClick = { navController.navigate("mapa") },
                            onSensoresClick = { navController.navigate("sensores") }
                        )
                    }
                    composable("mapa") {
                        PantallaMapa(onVolver = { navController.popBackStack() })
                    }
                    composable("sensores") {
                        PantallaSensores(onVolver = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}
