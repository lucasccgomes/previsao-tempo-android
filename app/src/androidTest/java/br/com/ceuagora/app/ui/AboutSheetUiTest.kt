package br.com.ceuagora.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import br.com.ceuagora.app.domain.model.ThemePreference
import br.com.ceuagora.app.ui.screens.AboutSheetContent
import br.com.ceuagora.app.ui.screens.PRIVACY_POLICY_URL
import br.com.ceuagora.app.ui.theme.CeuAgoraTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AboutSheetUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun aboutSheet_lightThemeSmallScreen_scrollsAndOpensPrivacyPolicyUrl() {
        var openedUri: String? = null
        val fakeUriHandler = object : UriHandler {
            override fun openUri(uri: String) {
                openedUri = uri
            }
        }

        composeRule.setContent {
            CompositionLocalProvider(LocalUriHandler provides fakeUriHandler) {
                CeuAgoraTheme(themePreference = ThemePreference.LIGHT) {
                    Box(modifier = Modifier.size(width = 320.dp, height = 420.dp)) {
                        AboutSheetContent(
                            themePreference = ThemePreference.LIGHT,
                            onSelectTheme = {}
                        )
                    }
                }
            }
        }

        composeRule
            .onNodeWithText("Política de privacidade")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()

        assertEquals(PRIVACY_POLICY_URL, openedUri)
    }

    @Test
    fun aboutSheet_darkThemeSmallScreen_scrollsAndOpensPrivacyPolicyUrl() {
        var openedUri: String? = null
        val fakeUriHandler = object : UriHandler {
            override fun openUri(uri: String) {
                openedUri = uri
            }
        }

        composeRule.setContent {
            CompositionLocalProvider(LocalUriHandler provides fakeUriHandler) {
                CeuAgoraTheme(themePreference = ThemePreference.DARK) {
                    Box(modifier = Modifier.size(width = 320.dp, height = 420.dp)) {
                        AboutSheetContent(
                            themePreference = ThemePreference.DARK,
                            onSelectTheme = {}
                        )
                    }
                }
            }
        }

        composeRule
            .onNodeWithText("Política de privacidade")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()

        assertEquals(PRIVACY_POLICY_URL, openedUri)
    }
}
