
package cl.triskeledu.aprendoia.ui.screen

import androidx.compose.material3.Text
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.triskeledu.aprendoia.testing.ComposeHostActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ComposeDiagnosticoTest {

    @get:Rule
    val composeRule =
        createAndroidComposeRule<ComposeHostActivity>()

    @Test
    fun compruebaInterfazCompose() {
        composeRule.setContent {
            Text("COMPOSE FUNCIONA")
        }

        composeRule.onNodeWithText(
            "COMPOSE FUNCIONA"
        ).assertExists()
    }
}
