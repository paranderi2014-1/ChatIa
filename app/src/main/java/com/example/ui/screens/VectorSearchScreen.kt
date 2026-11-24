package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.BookmarkRemove
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.ParaguayLegalCatalog
import com.example.data.local.VectorSearchMatch
import com.example.data.remote.CustomDocumentRecord
import com.example.data.remote.SavedCitationRecord
import com.example.ui.UiState
import com.example.ui.VectorSearchUiState
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VectorSearchScreen(
    searchState: VectorSearchUiState,
    savedCitationsState: UiState<List<SavedCitationRecord>>,
    customDocumentsState: UiState<List<CustomDocumentRecord>>,
    onSearch: (query: String, fuero: String, onlyCustom: Boolean, aiExpansion: Boolean) -> Unit,
    onImportDocument: (title: String, fuero: String, text: String, sourceType: String) -> Unit,
    onAskInChat: (String) -> Unit,
    onSaveCitation: (title: String, fuero: String, sourceName: String, sourceUrl: String, excerpt: String) -> Unit,
    onDeleteCitation: (String) -> Unit,
    onFeedback: (String) -> Unit
) {
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }
    var searchInput by rememberSaveable { mutableStateOf(searchState.query) }
    var showPasteDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val documentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val text = context.contentResolver.openInputStream(uri)?.use { stream ->
                    BufferedReader(InputStreamReader(stream)).readText()
                }.orEmpty()
                if (text.isBlank()) {
                    onFeedback("El archivo seleccionado no contiene texto legible.")
                } else {
                    val fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "Documento adjunto"
                    val fuero = if (searchState.fueroFilter == "Todos") "General" else searchState.fueroFilter
                    onImportDocument(fileName, fuero, text, "IMPORTADO")
                }
            } catch (e: Exception) {
                onFeedback("No se pudo leer el archivo: ${e.localizedMessage ?: "error de lectura"}")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
    ) {
        PrimaryTabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                text = { Text("Índice Vectorial") },
                modifier = Modifier.testTag("subtab_vector_index")
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                text = { Text("Citas Guardadas") },
                modifier = Modifier.testTag("subtab_saved_citations")
            )
        }

        if (selectedSubTab == 0) {
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = searchInput,
                onValueChange = {
                    searchInput = it
                    onSearch(
                        it,
                        searchState.fueroFilter,
                        searchState.onlyCustom,
                        searchState.aiExpansionEnabled
                    )
                },
                placeholder = { Text(stringResource(R.string.vector_search_hint)) },
                leadingIcon = {
                    Icon(Icons.Outlined.Search, contentDescription = null)
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vector_search_input")
            )

            // Filtros compactos y botones de carga documental
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = searchState.aiExpansionEnabled,
                    onClick = {
                        onSearch(
                            searchInput,
                            searchState.fueroFilter,
                            searchState.onlyCustom,
                            !searchState.aiExpansionEnabled
                        )
                    },
                    label = { Text("Expansión IA") },
                    leadingIcon = {
                        Icon(
                            Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("vector_ai_expansion_chip")
                )

                FilterChip(
                    selected = searchState.onlyCustom,
                    onClick = {
                        onSearch(
                            searchInput,
                            searchState.fueroFilter,
                            !searchState.onlyCustom,
                            searchState.aiExpansionEnabled
                        )
                    },
                    label = { Text("Mis documentos") },
                    modifier = Modifier.testTag("vector_only_custom_chip")
                )

                ParaguayLegalCatalog.fueros.forEach { fuero ->
                    FilterChip(
                        selected = searchState.fueroFilter == fuero,
                        onClick = {
                            onSearch(
                                searchInput,
                                fuero,
                                searchState.onlyCustom,
                                searchState.aiExpansionEnabled
                            )
                        },
                        label = { Text(fuero) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        documentPicker.launch(arrayOf("text/plain", "text/markdown", "text/csv", "application/json"))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("import_document_button")
                ) {
                    Icon(Icons.Outlined.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.vector_import_doc),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = { showPasteDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("paste_document_button")
                ) {
                    Icon(Icons.Outlined.NoteAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.vector_paste_doc),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (searchState.isSearching) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                )
            }

            if (searchState.expandedTerms.isNotBlank()) {
                Text(
                    text = "Sinónimos jurídicos: ${searchState.expandedTerms}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            val customDocsCount = (customDocumentsState as? UiState.Success)?.data?.size ?: 0
            Text(
                text = "${searchState.matches.size} fragmentos · $customDocsCount documentos propios sincronizados",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 6.dp)
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (searchState.matches.isEmpty()) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Description,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = "Sin coincidencias en el índice actual.",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Prueba otro término jurídico, limpia los filtros o adjunta tu propio documento.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(searchState.matches, key = { it.chunk.id }) { match ->
                        VectorMatchCard(
                            match = match,
                            onAskInChat = {
                                onAskInChat(
                                    "Analiza jurídicamente el siguiente precepto (${match.chunk.documentTitle} - ${match.chunk.articleRef}): ${match.chunk.content}"
                                )
                            },
                            onSaveCitation = {
                                onSaveCitation(
                                    "${match.chunk.documentTitle} · ${match.chunk.articleRef}",
                                    match.chunk.fuero,
                                    match.chunk.sourceName,
                                    match.chunk.sourceUrl,
                                    match.chunk.content
                                )
                            }
                        )
                    }
                }
            }
        } else {
            SavedCitationsTab(
                savedCitationsState = savedCitationsState,
                onAskInChat = onAskInChat,
                onDeleteCitation = onDeleteCitation
            )
        }
    }

    if (showPasteDialog) {
        PasteLegalDocumentDialog(
            onDismiss = { showPasteDialog = false },
            onConfirm = { title, fuero, text ->
                showPasteDialog = false
                onImportDocument(title, fuero, text, "ESTRUCTURA")
            }
        )
    }
}

@Composable
private fun VectorMatchCard(
    match: VectorSearchMatch,
    onAskInChat: () -> Unit,
    onSaveCitation: () -> Unit
) {
    val chunk = match.chunk
    val pct = (match.score * 100).roundToInt().coerceIn(1, 100)

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = chunk.fuero,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = if (chunk.customDoc) "Propio · $pct%" else "Relevancia $pct%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = chunk.documentTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = chunk.articleRef,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = chunk.content,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onSaveCitation) {
                    Icon(Icons.Outlined.BookmarkAdded, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Guardar")
                }
                TextButton(onClick = onAskInChat) {
                    Icon(Icons.Outlined.Forum, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Consultar en Chat")
                }
            }
        }
    }
}

@Composable
private fun SavedCitationsTab(
    savedCitationsState: UiState<List<SavedCitationRecord>>,
    onAskInChat: (String) -> Unit,
    onDeleteCitation: (String) -> Unit
) {
    when (savedCitationsState) {
        is UiState.Loading -> {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp))
        }
        is UiState.Error -> {
            Text(
                text = savedCitationsState.message,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(16.dp)
            )
        }
        is UiState.Success -> {
            val items = savedCitationsState.data
            if (items.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BookmarkAdded,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text("Aún no guardaste citas normativas.", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Guarda artículos desde el buscador vectorial o respuestas del chat para sincronizarlos en tu cuenta.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items, key = { it.id }) { cit ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${cit.fuero} · ${cit.sourceName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    TextButton(onClick = { onDeleteCitation(cit.id) }) {
                                        Icon(
                                            Icons.Outlined.BookmarkRemove,
                                            contentDescription = "Eliminar cita",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(cit.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    cit.excerpt,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 5,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = {
                                        onAskInChat("Profundiza el alcance académico de: ${cit.title}\n\n${cit.excerpt.take(600)}")
                                    }) {
                                        Icon(Icons.Outlined.Forum, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Analizar en Chat")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PasteLegalDocumentDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, fuero: String, text: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var fuero by remember { mutableStateOf("Constitucional") }
    var bodyText by remember { mutableStateOf("") }
    var fueroExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Indexar documento o estructura") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título del cuerpo legal o estructura") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Fuero:", style = MaterialTheme.typography.labelLarge)
                    OutlinedButton(onClick = { fueroExpanded = true }) {
                        Text(fuero)
                    }
                    DropdownMenu(
                        expanded = fueroExpanded,
                        onDismissRequest = { fueroExpanded = false }
                    ) {
                        ParaguayLegalCatalog.fueros.filter { it != "Todos" }.forEach { f ->
                            DropdownMenuItem(
                                text = { Text(f) },
                                onClick = {
                                    fuero = f
                                    fueroExpanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = bodyText,
                    onValueChange = { bodyText = it },
                    label = { Text("Contenido (se fragmentará por artículos/secciones)") },
                    minLines = 5,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(title, fuero, bodyText) },
                enabled = bodyText.isNotBlank()
            ) {
                Text("Indexar ahora")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
