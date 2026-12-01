package cl.triskeledu.aprendoia.ui.screen

import cl.triskeledu.aprendoia.testing.ComposeHostActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import cl.triskeledu.aprendoia.data.remote.RetoRemoto
import cl.triskeledu.aprendoia.ui.viewmodel.RetosOnlineUiState
import org.junit.Rule
import org.junit.Test
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RetosOnlineScreenTest {
    @get:Rule
    val composeRule =
        createAndroidComposeRule<ComposeHostActivity>()

    @Test fun muestraRetosRemotosRecibidos() {
        composeRule.setContent {
            RetosOnlineScreen(
                state = RetosOnlineUiState(retos = listOf(RetoRemoto(1L, "Reto del museo", "Aprender arte", "Bellas Artes", false)), temperatura = 21.0),
                onBack = {}, onRetry = {}, onRefreshClima = {}, onSave = { _,_,_,_,_,_,_ -> }, onDelete = {}
            )
        }
        composeRule.onNodeWithText("Reto del museo").assertIsDisplayed()
        composeRule.onNodeWithText("21.0 °C · Datos públicos de Open-Meteo").assertIsDisplayed()
    }

    @Test fun ofreceReintentoCuandoServidorFalla() {
        composeRule.setContent {
            RetosOnlineScreen(
                state = RetosOnlineUiState(error = "Servicio no disponible"),
                onBack = {}, onRetry = {}, onRefreshClima = {}, onSave = { _,_,_,_,_,_,_ -> }, onDelete = {}
            )
        }
        composeRule.onNodeWithTag("errorRetos").assertIsDisplayed()
        composeRule.onNodeWithText("Reintentar").assertIsDisplayed()
    }

    @Test fun permiteAbrirFormularioDeCreacion() {
        composeRule.setContent {
            RetosOnlineScreen(
                state = RetosOnlineUiState(),
                onBack = {}, onRetry = {}, onRefreshClima = {}, onSave = { _,_,_,_,_,_,_ -> }, onDelete = {}
            )
        }
        composeRule.onNodeWithTag("crearReto").performClick()
        composeRule.onNodeWithText("Título").assertIsDisplayed()
        composeRule.onNodeWithText("Guardar").assertIsDisplayed()
    }
}
