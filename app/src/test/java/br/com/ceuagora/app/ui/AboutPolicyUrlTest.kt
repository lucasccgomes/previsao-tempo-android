package br.com.ceuagora.app.ui

import br.com.ceuagora.app.ui.screens.PRIVACY_POLICY_URL
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AboutPolicyUrlTest {

    @Test
    fun privacyPolicyUrl_usesExpectedHttpsAddress() {
        assertEquals("https://politicasapp.lucasdeveloper.dev.br/ceu-agora/", PRIVACY_POLICY_URL)
        assertTrue(PRIVACY_POLICY_URL.startsWith("https://"))
    }
}
