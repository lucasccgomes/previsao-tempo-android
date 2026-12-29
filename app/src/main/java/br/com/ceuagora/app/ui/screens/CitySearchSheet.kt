package br.com.ceuagora.app.ui.screens

import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.ceuagora.app.domain.model.CityLocation
import br.com.ceuagora.app.domain.model.DefaultCities
import br.com.ceuagora.app.ui.state.CitySearchState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitySearchSheet(
    selectedCity: CityLocation,
    savedCities: List<CityLocation>,
    searchState: CitySearchState,
    locationNoticePt: String?,
    onQueryChange: (String) -> Unit,
    onSelectCity: (CityLocation) -> Unit,
    onToggleFavorite: (CityLocation) -> Unit,
    onRemoveFavorite: (String) -> Unit,
    onRequestLocation: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Escolher cidade",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = searchState.query,
                onValueChange = onQueryChange,
                placeholder = { Text("Buscar cidade no Brasil ou no mundo") },
                singleLine = true,
                leadingIcon = {
                    Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (searchState.query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(imageVector = Icons.Rounded.Close, contentDescription = "Limpar busca")
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onRequestLocation,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text("Usar minha localização aproximada")
            }

            if (locationNoticePt != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = locationNoticePt,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            val searchLinkStyles = TextLinkStyles(
                style = SpanStyle(
                    color = MaterialTheme.colorScheme.primary,
                    textDecoration = TextDecoration.Underline
                )
            )
            val searchCreditText = buildAnnotatedString {
                append("Busca de cidades por ")
                withLink(LinkAnnotation.Url(url = "https://open-meteo.com/", styles = searchLinkStyles)) {
                    append("Open-Meteo")
                }
                append(" com dados do ")
                withLink(LinkAnnotation.Url(url = "https://www.geonames.org/", styles = searchLinkStyles)) {
                    append("GeoNames")
                }
                append(" (")
                withLink(
                    LinkAnnotation.Url(
                        url = "https://creativecommons.org/licenses/by/4.0/",
                        styles = searchLinkStyles
                    )
                ) {
                    append("CC BY 4.0")
                }
                append("). Os termos digitados são enviados ao Open-Meteo para localizar a cidade.")
            }
            Text(
                text = searchCreditText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (searchState.query.trim().length >= 2) {
                SearchResultsSection(
                    searchState = searchState,
                    savedCities = savedCities,
                    onSelectCity = onSelectCity,
                    onToggleFavorite = onToggleFavorite
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (savedCities.isNotEmpty()) {
                        item(key = "saved_header") {
                            Text(
                                text = "Cidades salvas",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(savedCities, key = { "saved-${it.id}" }) { city ->
                            CityRowItem(
                                city = city,
                                isSelected = city.id == selectedCity.id,
                                isSaved = true,
                                canRemove = savedCities.size > 1,
                                onClick = { onSelectCity(city) },
                                onActionClick = { onRemoveFavorite(city.id) },
                                useDeleteIcon = true
                            )
                        }
                    }

                    item(key = "suggestions_header") {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Sugestões rápidas",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(DefaultCities.suggestions, key = { "sug-${it.id}" }) { city ->
                        val isSaved = savedCities.any { it.id == city.id }
                        CityRowItem(
                            city = city,
                            isSelected = city.id == selectedCity.id,
                            isSaved = isSaved,
                            canRemove = true,
                            onClick = { onSelectCity(city) },
                            onActionClick = { onToggleFavorite(city) },
                            useDeleteIcon = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultsSection(
    searchState: CitySearchState,
    savedCities: List<CityLocation>,
    onSelectCity: (CityLocation) -> Unit,
    onToggleFavorite: (CityLocation) -> Unit
) {
    when {
        searchState.isSearching -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(vertical = 16.dp)
            ) {
                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                Text(
                    text = "Buscando cidades...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        searchState.errorPt != null -> {
            Text(
                text = searchState.errorPt,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }

        searchState.results.isEmpty() -> {
            Text(
                text = "Nenhuma cidade encontrada para \"${searchState.query.trim()}\".",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }

        else -> {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(searchState.results, key = { it.id }) { city ->
                    val isSaved = savedCities.any { it.id == city.id }
                    CityRowItem(
                        city = city,
                        isSelected = false,
                        isSaved = isSaved,
                        canRemove = true,
                        onClick = { onSelectCity(city) },
                        onActionClick = { onToggleFavorite(city) },
                        useDeleteIcon = false
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                }
            }
        }
    }
}

@Composable
private fun CityRowItem(
    city: CityLocation,
    isSelected: Boolean,
    isSaved: Boolean,
    canRemove: Boolean,
    onClick: () -> Unit,
    onActionClick: () -> Unit,
    useDeleteIcon: Boolean
) {
    Surface(
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = city.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (city.subtitle.isNotBlank()) {
                    Text(
                        text = city.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (!useDeleteIcon || canRemove) {
                IconButton(onClick = onActionClick) {
                    Icon(
                        imageVector = when {
                            useDeleteIcon -> Icons.Rounded.DeleteOutline
                            isSaved -> Icons.Rounded.Star
                            else -> Icons.Rounded.StarBorder
                        },
                        contentDescription = if (useDeleteIcon) "Remover cidade" else "Favoritar cidade",
                        tint = if (useDeleteIcon) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                }
            }
        }
    }
}
