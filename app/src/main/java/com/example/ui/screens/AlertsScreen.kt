package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.WeatherViewModel
import com.example.ui.AppLanguage
import com.example.ui.Localization
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsScreen(viewModel: WeatherViewModel) {
    val alerts by viewModel.monsoonAlerts.collectAsState()
    val townships by viewModel.allTownships.collectAsState()
    val currentLanguage by viewModel.currentLanguage.collectAsState()

    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Form states
    var selectedTownshipIdForReport by remember { mutableStateOf(1) }
    var townshipDropdownExpanded by remember { mutableStateOf(false) }
    var selectedCondition by remember { mutableStateOf("Monsoon Storm") }
    var conditionDropdownExpanded by remember { mutableStateOf(false) }
    var rainLevel by remember { mutableStateOf(40f) }
    var rainProbability by remember { mutableStateOf(95) }
    var windSpeed by remember { mutableStateOf(35f) }
    var humidity by remember { mutableStateOf(90) }

    val conditions = listOf("Monsoon Storm", "Torrential Rain", "Heavy Rain", "Thunderstorm", "Cloudy", "Fair")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Alert Threats Panel
        Text(
            text = Localization.get("active_monsoon_alerts_title", currentLanguage).replace("%s", alerts.size.toString()),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        if (alerts.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(
                        Localization.get("no_alerts_desc", currentLanguage),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            alerts.forEach { alert ->
                val severityColor = when (alert.severity) {
                    "Extreme" -> Color(0xFFEF4444)
                    "Severe" -> Color(0xFFF97316)
                    else -> Color(0xFFEAB308)
                }

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = severityColor.copy(alpha = 0.08f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, severityColor.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = severityColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = alert.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = severityColor
                                )
                            }

                            // Timestamp formatter
                            val dateString = SimpleDateFormat("HH:mm • MMM d", Locale.US).format(Date(alert.timestamp))
                            Text(
                                text = dateString,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                fontSize = 10.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        
                        val alertDescLocalized = if (currentLanguage == AppLanguage.MM) {
                            when (alert.description) {
                                "CRITICAL WATERLOGGING IN PROGRESS" -> "အရေးပေါ်လမ်းများ ရေကြီးရေလျှံမှု ဖြစ်ပွားနေသည်"
                                else -> alert.description
                            }
                        } else {
                            alert.description
                        }

                        Text(
                            text = alertDescLocalized,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // 2. Offline Participatory Crowd-Sourced Weather reporter form
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = "Report Alert",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        Localization.get("crowdsourced_report_title", currentLanguage),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    Localization.get("crowdsourced_report_desc", currentLanguage),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                // Select Township
                Column {
                    Text(Localization.get("select_township_header", currentLanguage), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = Modifier.fillMaxWidth()) {
                        val selectedTownship = townships.find { it.id == selectedTownshipIdForReport }
                        val dispTownshipName = if (currentLanguage == AppLanguage.MM) selectedTownship?.nameMy ?: "" else selectedTownship?.nameEn ?: ""
                        OutlinedButton(
                            onClick = { townshipDropdownExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = if (dispTownshipName.isEmpty()) Localization.get("select_township", currentLanguage) else dispTownshipName)
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = townshipDropdownExpanded,
                            onDismissRequest = { townshipDropdownExpanded = false }
                        ) {
                            townships.take(20).forEach { township ->
                                DropdownMenuItem(
                                    text = { Text(if (currentLanguage == AppLanguage.MM) township.nameMy else township.nameEn) },
                                    onClick = {
                                        selectedTownshipIdForReport = township.id
                                        townshipDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Select Condition
                Column {
                    Text(Localization.get("sky_status_header", currentLanguage), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = Modifier.fillMaxWidth()) {
                        val condDispName = when (selectedCondition) {
                            "Monsoon Storm" -> if (currentLanguage == AppLanguage.MM) "မွန်ဆွန်းမုန်တိုင်း" else "Monsoon Storm"
                            "Torrential Rain" -> if (currentLanguage == AppLanguage.MM) "သည်းထန်စွာရွာသွန်းခြင်း" else "Torrential Rain"
                            "Heavy Rain" -> if (currentLanguage == AppLanguage.MM) "မိုးသည်းထန်ခြင်း" else "Heavy Rain"
                            "Thunderstorm" -> if (currentLanguage == AppLanguage.MM) "ထစ်ချုန်းရွာခြင်း" else "Thunderstorm"
                            "Cloudy" -> if (currentLanguage == AppLanguage.MM) "တိမ်အသင့်အတင့်" else "Cloudy"
                            "Fair" -> if (currentLanguage == AppLanguage.MM) "သာယာသည်" else "Fair"
                            else -> selectedCondition
                        }
                        OutlinedButton(
                            onClick = { conditionDropdownExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = condDispName)
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = conditionDropdownExpanded,
                            onDismissRequest = { conditionDropdownExpanded = false }
                        ) {
                            conditions.forEach { cond ->
                                val label = when (cond) {
                                    "Monsoon Storm" -> if (currentLanguage == AppLanguage.MM) "မွန်ဆွန်းမုန်တိုင်း" else "Monsoon Storm"
                                    "Torrential Rain" -> if (currentLanguage == AppLanguage.MM) "သည်းထန်စွာရွာသွန်းခြင်း" else "Torrential Rain"
                                    "Heavy Rain" -> if (currentLanguage == AppLanguage.MM) "မိုးသည်းထန်ခြင်း" else "Heavy Rain"
                                    "Thunderstorm" -> if (currentLanguage == AppLanguage.MM) "ထစ်ချုန်းရွာခြင်း" else "Thunderstorm"
                                    "Cloudy" -> if (currentLanguage == AppLanguage.MM) "တိမ်အသင့်အတင့်" else "Cloudy"
                                    "Fair" -> if (currentLanguage == AppLanguage.MM) "သာယာသည်" else "Fair"
                                    else -> cond
                                }
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        selectedCondition = cond
                                        conditionDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Sliding selectors: rain level, probability
                Column {
                    Text(
                        text = Localization.get("rain_intensity_header", currentLanguage).replace("%s", rainLevel.toInt().toString()),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Slider(
                        value = rainLevel,
                        onValueChange = { rainLevel = it },
                        valueRange = 0f..100f,
                        steps = 9
                    )
                }

                Column {
                    Text(
                        text = Localization.get("precipitation_chance_header", currentLanguage).replace("%s", rainProbability.toString()),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Slider(
                        value = rainProbability.toFloat(),
                        onValueChange = { rainProbability = it.toInt() },
                        valueRange = 0f..100f,
                        steps = 9
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = Localization.get("wind_speed_header", currentLanguage).replace("%s", windSpeed.toInt().toString()),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Slider(
                            value = windSpeed,
                            onValueChange = { windSpeed = it },
                            valueRange = 0f..60f
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = Localization.get("humidity_header", currentLanguage).replace("%s", humidity.toString()),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Slider(
                            value = humidity.toFloat(),
                            onValueChange = { humidity = it.toInt() },
                            valueRange = 50f..100f
                        )
                    }
                }

                Button(
                    onClick = {
                        viewModel.insertUserReport(
                            townshipId = selectedTownshipIdForReport,
                            condition = selectedCondition,
                            level = String.format("%.1f", rainLevel.toDouble()).toDouble(),
                            prob = rainProbability,
                            wind = String.format("%.1f", windSpeed.toDouble()).toDouble(),
                            hum = humidity
                        )
                        val tName = if (currentLanguage == AppLanguage.MM) {
                            townships.find { it.id == selectedTownshipIdForReport }?.nameMy ?: "Local"
                        } else {
                            townships.find { it.id == selectedTownshipIdForReport }?.nameEn ?: "Local"
                        }
                        val successMsg = if (currentLanguage == AppLanguage.MM) {
                            "$tName အတွက် မိုးလေဝသအစီရင်ခံစာကို ဒေတာဘေ့စ်တွင် အောင်မြင်စွာ သိမ်းဆည်းလိုက်ပါပြီ။"
                        } else {
                            "Successfully updated database cache for $tName!"
                        }
                        Toast.makeText(context, successMsg, Toast.LENGTH_LONG).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null, size = 18.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(Localization.get("publish_offline_report_btn", currentLanguage))
                }
            }
        }
    }
}

// Icon adapter
@Composable
private fun Icon(imageVector: androidx.compose.ui.graphics.vector.ImageVector, contentDescription: String?, size: androidx.compose.ui.unit.Dp) {
    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        modifier = Modifier.size(size)
    )
}
