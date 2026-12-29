package br.com.ceuagora.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import br.com.ceuagora.app.BuildConfig
import br.com.ceuagora.app.domain.model.ThemePreference

const val PRIVACY_POLICY_URL = "https://politicasapp.lucasdeveloper.dev.br/ceu-agora/"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutSheet(
    themePreference: ThemePreference,
    onSelectTheme: (ThemePreference) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        AboutSheetContent(
            themePreference = themePreference,
            onSelectTheme = onSelectTheme
        )
    }
}

@Composable
internal fun AboutSheetContent(
    themePreference: ThemePreference,
    onSelectTheme: (ThemePreference) -> Unit,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    val scrollState = rememberScrollState()

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Text(
            text = "Céu Agora",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Versão ${BuildConfig.VERSION_NAME} · Previsão do tempo simples em português, sem login e sem anúncios.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

        Text(
            text = "Aparência",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            ThemePreference.entries.forEach { option ->
                FilterChip(
                    selected = themePreference == option,
                    onClick = { onSelectTheme(option) },
                    label = { Text(option.labelPt) }
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

        val aboutLinkStyles = TextLinkStyles(
            style = SpanStyle(
                color = MaterialTheme.colorScheme.primary,
                textDecoration = TextDecoration.Underline
            )
        )
        val attributionDetails = buildAnnotatedString {
            append("Dados meteorológicos fornecidos por ")
            withLink(LinkAnnotation.Url(url = "https://open-meteo.com/", styles = aboutLinkStyles)) {
                append("Open-Meteo.com")
            }
            append(" e busca de cidades com base no ")
            withLink(LinkAnnotation.Url(url = "https://www.geonames.org/", styles = aboutLinkStyles)) {
                append("GeoNames")
            }
            append(", sob licença ")
            withLink(
                LinkAnnotation.Url(
                    url = "https://creativecommons.org/licenses/by/4.0/",
                    styles = aboutLinkStyles
                )
            ) {
                append("Creative Commons Atribuição 4.0 Internacional (CC BY 4.0)")
            }
            append(".")
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                Text(
                    text = "Fonte de dados e atribuição",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = attributionDetails,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Uso não comercial: esta versão utiliza a API gratuita do Open-Meteo, distribuída gratuitamente sem anúncios, assinaturas ou monetização comercial.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                Text(
                    text = "Privacidade",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Sem conta, sem rastreadores e sem servidor próprio. Ao buscar uma cidade ou consultar o tempo, os termos da busca e as coordenadas geográficas (da cidade escolhida ou da localização aproximada, quando autorizada) são enviados diretamente via HTTPS ao Open-Meteo. A cidade selecionada, as cidades salvas, a preferência de tema e o cache da última previsão podem ficar salvos localmente no dispositivo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(
                            role = Role.Button,
                            onClickLabel = "Abrir política de privacidade no navegador"
                        ) {
                            uriHandler.openUri(PRIVACY_POLICY_URL)
                        }
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Política de privacidade, abre link externo"
                        }
                        .padding(vertical = 8.dp)
                ) {
                    Text(
                        text = "Política de privacidade",
                        style = MaterialTheme.typography.titleSmall.copy(
                            textDecoration = TextDecoration.Underline
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
    }
}
