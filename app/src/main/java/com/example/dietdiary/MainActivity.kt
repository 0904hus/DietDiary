package com.example.dietdiary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.navArgument
import com.example.dietdiary.ui.detail.DetailScreen
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.dietdiary.ui.analysis.AnalysisScreen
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
                    composable("list") {
                        ListScreen(
                            onAdd = { nav.navigate("input") },
                            onOpen = { nav.navigate("detail/$it") },
                            onAnalysis = { nav.navigate("analysis") },
                        )
                    }
                    composable("analysis") { AnalysisScreen(onBack = { nav.popBackStack() }) }
                    composable("detail/{id}", listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                        DetailScreen(
                            id = entry.arguments!!.getLong("id"),
                            onBack = { nav.popBackStack() },
                            onEdit = { nav.navigate("input?editId=$it") },
                        )
                    }
                    composable(
                        "input?editId={editId}",
                        listOf(navArgument("editId") { type = NavType.LongType; defaultValue = -1L }),
                    ) { entry ->
                        val editId = entry.arguments!!.getLong("editId").takeIf { it >= 0 }
                        InputScreen(onDone = { nav.popBackStack() }, editId = editId)
                    }
                }
            }
        }
    }
}
