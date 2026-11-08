package sk.stuba.fei.mobv.xtothg.semestralnezadanie

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.navigation.AppNavigation
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.theme.SemestralneZadanieTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SemestralneZadanieTheme {
                AppNavigation()
            }
        }
    }
}
