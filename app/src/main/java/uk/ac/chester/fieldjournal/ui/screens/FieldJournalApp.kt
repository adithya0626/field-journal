package uk.ac.chester.fieldjournal.ui.screens

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import uk.ac.chester.fieldjournal.viewmodels.JournalViewModel

@Composable
fun FieldJournalApp() {
    val navController = rememberNavController()
    val viewModel: JournalViewModel = viewModel()

    NavHost(navController = navController, startDestination = "journal") {
        composable("journal") {
            JournalListScreen(
                viewModel = viewModel,
                onNewEntry = { navController.navigate("new") },
                onEntrySelected = {}
            )
        }
        composable("new") {
            NewEntryScreen(
                onSave = { photoPath, note ->
                    viewModel.addEntry(photoPath, note)
                    navController.popBackStack("journal", inclusive = false)
                },
                onCancel = {
                    navController.popBackStack("journal", inclusive = false)
                }
            )
        }
    }
}
