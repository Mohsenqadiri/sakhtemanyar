package ir.sakhtemanyar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import ir.sakhtemanyar.app.data.AppDatabase
import ir.sakhtemanyar.app.data.Building
import ir.sakhtemanyar.app.data.BuildingRepository
import ir.sakhtemanyar.app.ui.SakhtemanYarApp
import ir.sakhtemanyar.app.ui.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = AppDatabase.get(this)
        val repo = BuildingRepository(db.buildingDao(), db.unitDao(), db.transactionDao())
        setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                val vm: MainViewModel = viewModel(factory = MainViewModel.factory(repo))
                SakhtemanYarApp(vm)
            }
        }
    }
}
