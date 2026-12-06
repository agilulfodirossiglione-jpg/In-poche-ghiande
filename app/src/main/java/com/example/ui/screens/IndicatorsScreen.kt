package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.CurriculumCatalog
import com.example.domain.GlossaryCatalog
import com.example.domain.GlossaryTerm
import com.example.ui.components.EditorialBrandHeader
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkMuted
import com.example.ui.theme.LocalWoodlandColors
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.ParchmentTonal
import kotlin.math.roundToInt

private enum class AtlasSection {
  INDICATORS,
  GLOSSARY,
}

@Composable
fun IndicatorsScreen(modifier: Modifier = Modifier) {
  val woodland = LocalWoodlandColors.current
  var selectedSection by remember { mutableStateOf(AtlasSection.INDICATORS) }
  var pmiValue by remember { mutableFloatStateOf(52f) }
  val isExpansion = pmiValue >= 50f

  var searchQuery by remember { mutableStateOf("") }
  var selectedUnitFilter by remember { mutableStateOf<Int?>(null) }

  val filteredTerms by remember(searchQuery, selectedUnitFilter) {
    derivedStateOf {
      val trimmed = searchQuery.trim().lowercase()
      GlossaryCatalog.terms.filter { entry ->
        val matchesUnit = selectedUnitFilter == null || entry.unitNumber == selectedUnitFilter
        val matchesQuery =
          trimmed.isEmpty() ||
            entry.term.lowercase().contains(trimmed) ||
            entry.shortTag.lowercase().contains(trimmed) ||
            entry.definition.lowercase().contains(trimmed) ||
            (entry.squirrelAnalogy?.lowercase()?.contains(trimmed) == true) ||
            (entry.example?.lowercase()?.contains(trimmed) == true)
        matchesUnit && matchesQuery
      }
    }
  }

  BackHandler(enabled = selectedSection == AtlasSection.GLOSSARY) {
    selectedSection = AtlasSection.INDICATORS
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      EditorialBrandHeader(
        subtitle =
          if (selectedSection == AtlasSection.INDICATORS) "ATLANTE STATISTICO"
          else "GLOSSARIO DEL BOSCO",
        badgeText =
          if (selectedSection == AtlasSection.INDICATORS) "11 indicatori"
          else "${GlossaryCatalog.terms.size} voci",
      )

      // Sub-section switcher (Indicatori | Glossario)
      Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
      ) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = ParchmentTonal,
          border = BorderStroke(1.dp, woodland.cardBorder),
          modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            AtlasSegmentTab(
              label = "Indicatori",
              icon = Icons.Rounded.QueryStats,
              selected = selectedSection == AtlasSection.INDICATORS,
              onClick = { selectedSection = AtlasSection.INDICATORS },
              modifier = Modifier.weight(1f).testTag("atlas_tab_indicators"),
            )
            AtlasSegmentTab(
              label = "Glossario (${GlossaryCatalog.terms.size})",
              icon = Icons.AutoMirrored.Rounded.MenuBook,
              selected = selectedSection == AtlasSection.GLOSSARY,
              onClick = { selectedSection = AtlasSection.GLOSSARY },
              modifier = Modifier.weight(1f).testTag("atlas_tab_glossary"),
            )
          }
        }
      }

      Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
      ) {
        if (selectedSection == AtlasSection.INDICATORS) {
          LazyColumn(
            modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            item {
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = "Indicatori Economici & Scale",
                  style = MaterialTheme.typography.headlineMedium,
                  color = BarkBrown,
                )
                Text(
                  text =
                    "Misure quantitative che trasformano dati grezzi in segnali chiari sull'andamento di un'economia.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = InkMuted,
                )
              }
            }

            // Editorial illustration card using user's BlackRock / Forecast artwork
            item {
              Surface(
                shape = RoundedCornerShape(18.dp),
                color = woodland.illustrationCanvas,
                border = BorderStroke(1.dp, woodland.cardBorder),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Image(
                    painter = painterResource(id = R.drawable.img_mod_9_blackrock),
                    contentDescription = "Albero degli indicatori economici",
                    modifier = Modifier.size(84.dp),
                    contentScale = ContentScale.Fit,
                  )
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                      text = "Indagine Statistica in 4 Fasi",
                      style = MaterialTheme.typography.titleSmall,
                      color = BarkBrown,
                    )
                    Text(
                      text = "1. Progettazione • 2. Rilevazione • 3. Elaborazione • 4. Interpretazione",
                      style = MaterialTheme.typography.bodySmall,
                      color = InkMuted,
                    )
                  }
                }
              }
            }

            // Interactive PMI Threshold Card
            item {
              Surface(
                shape = RoundedCornerShape(18.dp),
                color =
                  if (isExpansion) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                  else woodland.inflationContainer,
                border = BorderStroke(1.dp, woodland.cardBorder),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = "Termometro PMI: ${pmiValue.roundToInt()}",
                      style = MaterialTheme.typography.titleMedium,
                      color = BarkBrown,
                    )
                    Text(
                      text = if (isExpansion) "Sopra 50: Espansione" else "Sotto 50: Contrazione",
                      style = MaterialTheme.typography.labelLarge,
                      color = if (isExpansion) ForestGreen else woodland.inflationAccent,
                    )
                  }
                  Slider(
                    value = pmiValue,
                    onValueChange = { pmiValue = it.roundToInt().toFloat() },
                    valueRange = 35f..65f,
                    colors =
                      SliderDefaults.colors(
                        thumbColor = if (isExpansion) ForestGreen else woodland.inflationAccent,
                        activeTrackColor = if (isExpansion) ForestGreen else woodland.inflationAccent,
                      ),
                    modifier = Modifier.testTag("pmi_atlas_slider"),
                  )
                  Text(
                    text = "Sondaggio ai responsabili acquisti delle aziende per anticipare manifattura e servizi.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                  )
                }
              }
            }

            // All 11 Economic Indicators
            items(CurriculumCatalog.economicIndicators, key = { it.shortCode }) { indicator ->
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, woodland.cardBorder),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                  verticalAlignment = Alignment.Top,
                ) {
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = woodland.metaphorBackground,
                  ) {
                    Text(
                      text = indicator.shortCode,
                      style = MonoMetricMedium,
                      color = BarkBrown,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                  }
                  Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                  ) {
                    Text(indicator.name, style = MaterialTheme.typography.titleSmall, color = BarkBrown)
                    Text(
                      text = indicator.description,
                      style = MaterialTheme.typography.bodySmall,
                      color = InkMuted,
                    )
                  }
                }
              }
            }

            // Economic Crisis & Deflator vs IPC card
            item {
              Surface(
                shape = RoundedCornerShape(18.dp),
                color = woodland.metaphorBackground,
                border = BorderStroke(1.dp, woodland.metaphorBorder),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text = "CRISI ECONOMICA: RECESSIONE VS DEPRESSIONE",
                    style = MaterialTheme.typography.labelLarge,
                    color = BarkBrown,
                  )
                  Text(
                    text =
                      "Una crisi segna la contrazione di produzione, consumi, investimenti e occupazione. Tecnicamente è recessione quando il PIL cala per almeno 2 trimestri consecutivi; nei casi più gravi e duraturi diventa depressione.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BarkBrown,
                  )
                }
              }
            }

            // Linear vs Logarithmic comparison table
            item {
              Text(
                text = "Scala Lineare vs Scala Logaritmica",
                style = MaterialTheme.typography.headlineSmall,
                color = BarkBrown,
                modifier = Modifier.padding(top = 6.dp),
              )
            }

            items(CurriculumCatalog.scaleComparisonRows, key = { it.feature }) { row ->
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, woodland.cardBorder),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  modifier = Modifier.padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(row.feature, style = MaterialTheme.typography.titleSmall, color = ForestGreen)
                  Text("• Lineare: ${row.linearDesc}", style = MaterialTheme.typography.bodySmall)
                  Text("• Logaritmica: ${row.logDesc}", style = MaterialTheme.typography.bodySmall)
                }
              }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
          }
        } else {
          LazyColumn(
            modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            item {
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = "Glossario Economico & Finanziario",
                  style = MaterialTheme.typography.headlineMedium,
                  color = BarkBrown,
                )
                Text(
                  text =
                    "Definizioni sintetiche di sigle, concetti e meccanismi incontrati nelle Unità 1–5.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = InkMuted,
                )
              }
            }

            item {
              OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                placeholder = {
                  Text("Cerca termine, sigla o parola chiave...")
                },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Cerca nel glossario",
                    tint = ForestGreen,
                  )
                },
                trailingIcon = {
                  if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                      Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cancella ricerca",
                      )
                    }
                  }
                },
                shape = RoundedCornerShape(14.dp),
                colors =
                  OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ForestGreen,
                    unfocusedBorderColor = woodland.cardBorder,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                  ),
                modifier = Modifier.fillMaxWidth().testTag("glossary_search_input"),
              )
            }

            item {
              LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                item {
                  UnitFilterChip(
                    label = "Tutte (${GlossaryCatalog.terms.size})",
                    selected = selectedUnitFilter == null,
                    onClick = { selectedUnitFilter = null },
                  )
                }
                items((1..5).toList()) { unitNumber ->
                  UnitFilterChip(
                    label = "Unità $unitNumber",
                    selected = selectedUnitFilter == unitNumber,
                    onClick = {
                      selectedUnitFilter = if (selectedUnitFilter == unitNumber) null else unitNumber
                    },
                  )
                }
              }
            }

            item {
              Text(
                text = "Mostrate ${filteredTerms.size} di ${GlossaryCatalog.terms.size} voci",
                style = MaterialTheme.typography.labelMedium,
                color = InkMuted,
              )
            }

            if (filteredTerms.isEmpty()) {
              item {
                Surface(
                  shape = RoundedCornerShape(18.dp),
                  color = MaterialTheme.colorScheme.surface,
                  border = BorderStroke(1.dp, woodland.cardBorder),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.SearchOff,
                      contentDescription = null,
                      tint = InkMuted,
                      modifier = Modifier.size(36.dp),
                    )
                    Text(
                      text = "Nessuna voce trovata",
                      style = MaterialTheme.typography.titleMedium,
                      color = BarkBrown,
                    )
                    Text(
                      text = "Prova un altro termine oppure azzera i filtri per rivedere tutto il glossario.",
                      style = MaterialTheme.typography.bodySmall,
                      color = InkMuted,
                    )
                    Button(
                      onClick = {
                        searchQuery = ""
                        selectedUnitFilter = null
                      },
                      colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                      modifier = Modifier.heightIn(min = 48.dp).testTag("glossary_reset_filters"),
                    ) {
                      Text("Azzera filtri")
                    }
                  }
                }
              }
            } else {
              items(filteredTerms, key = { it.id }) { term ->
                GlossaryTermCard(entry = term)
              }
            }

            item {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = woodland.metaphorBackground,
                border = BorderStroke(1.dp, woodland.metaphorBorder),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text =
                    "Nota educativa (Valerio Massimo Moracci): le voci hanno scopo esclusivamente divulgativo e descrivono meccanismi generali; non costituiscono consulenza né raccomandazioni finanziarie.",
                  style = MaterialTheme.typography.bodySmall,
                  color = BarkBrown,
                  modifier = Modifier.padding(12.dp),
                )
              }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
          }
        }
      }
    }
  }
}

@Composable
private fun AtlasSegmentTab(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = if (selected) ForestGreen else Color.Transparent,
    modifier =
      modifier
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(12.dp))
        .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) Color.White else BarkBrown,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.size(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        color = if (selected) Color.White else BarkBrown,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun UnitFilterChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
) {
  val woodland = LocalWoodlandColors.current
  FilterChip(
    selected = selected,
    onClick = onClick,
    label = { Text(label) },
    colors =
      FilterChipDefaults.filterChipColors(
        selectedContainerColor = ForestGreen,
        selectedLabelColor = Color.White,
        containerColor = MaterialTheme.colorScheme.surface,
        labelColor = BarkBrown,
      ),
    border =
      FilterChipDefaults.filterChipBorder(
        enabled = true,
        selected = selected,
        borderColor = woodland.cardBorder,
      ),
    modifier = Modifier.heightIn(min = 48.dp),
  )
}

@Composable
private fun GlossaryTermCard(entry: GlossaryTerm) {
  val woodland = LocalWoodlandColors.current
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, woodland.cardBorder),
    modifier = Modifier.fillMaxWidth().testTag("glossary_card_${entry.id}"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = ForestGreenContainer,
        ) {
          Text(
            text = "Unità ${entry.unitNumber}",
            style = MaterialTheme.typography.labelSmall,
            color = ForestGreen,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = woodland.metaphorBackground,
        ) {
          Text(
            text = entry.shortTag,
            style = MaterialTheme.typography.labelSmall,
            color = BarkBrown,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Text(
        text = entry.term,
        style = MaterialTheme.typography.titleMedium,
        color = BarkBrown,
      )

      Text(
        text = entry.definition,
        style = MaterialTheme.typography.bodyMedium,
        color = InkCharcoal,
      )

      if (!entry.squirrelAnalogy.isNullOrBlank()) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = woodland.metaphorBackground.copy(alpha = 0.8f),
          border = BorderStroke(1.dp, woodland.metaphorBorder.copy(alpha = 0.6f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "In poche ghiande: ${entry.squirrelAnalogy}",
            style = MaterialTheme.typography.bodySmall,
            color = BarkBrown,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          )
        }
      }

      if (!entry.example.isNullOrBlank()) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = ForestGreenContainer.copy(alpha = 0.55f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Esempio numerico: ${entry.example}",
            style = MaterialTheme.typography.bodySmall,
            color = BarkBrown,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          )
        }
      }
    }
  }
}
