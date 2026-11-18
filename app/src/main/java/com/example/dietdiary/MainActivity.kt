package com.example.dietdiary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.dietdiary.ui.input.InputScreen
import com.example.dietdiary.ui.list.ListScreen
import com.example.dietdiary.ui.theme.DietDiaryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DietDiaryTheme {
                val nav = rememberNavController()
                NavHost(nav, startDestination = "list") {
                    composable("list") { ListScreen(onAdd = { nav.navigate("input") }) }
                    composable("input") { InputScreen(onDone = { nav.popBackStack() }) }
                }
            }
        }
    }
}
