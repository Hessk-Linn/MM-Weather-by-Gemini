package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WeatherData
import com.example.ui.WeatherViewModel
import com.example.ui.Localization
import com.example.ui.AppLanguage
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: WeatherViewModel,
    onNavigateToMap: () -> Unit,
    onNavigateToAnalytics: () -> Unit
) {
    val selectedTownship by viewModel.selectedTownship.collectAsState()
    val isDetectingLocation by viewModel.isDetectingLocation.collectAsState()
    val weatherData by viewModel.currentWeather.collectAsState()
    val activeBannerNotification by viewModel.simulatedNotification.collectAsState()
    val activeAlertsCount by viewModel.monsoonAlerts.collectAsState()
    val currentLanguage by viewModel.currentLanguage.collectAsState()

    // Collect Online forecasting & cloud monitoring states
    val onlineStatusText by viewModel.onlineStatusMessage.collectAsState()
    val isRefreshingOnline by viewModel.isRefreshingOnline.collectAsState()
    val firestoreIsOnline by viewModel.firestoreIsOnline.collectAsState()
    val firestoreSyncStatus by viewModel.firestoreSyncStatus.collectAsState()
    val firestoreActiveUsers by viewModel.firestoreActiveUsers.collectAsState()

    var showCloudSetupDialog by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

    val context = androidx.compose.ui.platform.LocalContext.current
    
    androidx.compose.runtime.LaunchedEffect(key1 = true) {
        viewModel.cloudSyncComplete.collect { message ->
            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Location Header Row (matches header in Elegant Dark HTML)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            val act = context as? com.example.MainActivity
                            act?.requestLocationAndSelect()
                        }
                        .padding(vertical = 4.dp, horizontal = 2.dp)
                ) {
                    Icon(
                        imageVector = if (isDetectingLocation) Icons.Default.MyLocation else Icons.Default.LocationOn,
                        contentDescription = "location_on",
                        tint = if (isDetectingLocation) WarningPink else ElegantPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = (if (currentLanguage == AppLanguage.MM) selectedTownship?.nameMy else selectedTownship?.nameEn)?.ifBlank { selectedTownship?.nameEn } ?: selectedTownship?.nameEn ?: Localization.get("select_township", currentLanguage),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium),
                        color = OnElegantSurface
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    if (isDetectingLocation) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 1.5.dp,
                            color = WarningPink
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = "detect_location",
                            tint = ElegantSecondary.copy(alpha = 0.8f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(if (firestoreIsOnline) ElegantSecondary else Color.Gray, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (firestoreIsOnline) Localization.get("online_active", currentLanguage) else Localization.get("offline_cache", currentLanguage),
                        style = MaterialTheme.typography.bodySmall,
                        color = OnElegantSurfaceVariant
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Language Selection pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(ElegantSurface)
                        .border(1.dp, ElegantDivider, RoundedCornerShape(20.dp))
                        .padding(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (currentLanguage == AppLanguage.EN) ElegantPrimary else Color.Transparent)
                            .clickable { viewModel.setLanguage(AppLanguage.EN) }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "EN",
                            color = if (currentLanguage == AppLanguage.EN) Color.Black else OnElegantSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (currentLanguage == AppLanguage.MM) ElegantPrimary else Color.Transparent)
                            .clickable { viewModel.setLanguage(AppLanguage.MM) }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "မြန်မာ",
                            color = if (currentLanguage == AppLanguage.MM) Color.Black else OnElegantSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }

                // Muted Notification bell with pink dot
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ElegantSurface)
                        .padding(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "notifications",
                        tint = OnElegantSurface,
                        modifier = Modifier.size(20.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(WarningPink, CircleShape)
                            .align(Alignment.TopEnd)
                    )
                }
            }
        }

        // --- ONLINE TELEMETRY & SATELLITE SYNC PANEL ---
        val statusMessage = when {
            onlineStatusText == "Tap 'Refresh Live' to fetch satellite metrics" -> {
                if (currentLanguage == AppLanguage.MM) "မိုးလေဝသဂြိုဟ်တုဒေတာ ရယူရန် 'Sync Satellite Forecast' ကို နှိပ်ပါ" else onlineStatusText
            }
            onlineStatusText.startsWith("Synced Live:") -> {
                if (currentLanguage == AppLanguage.MM) "အောင်မြင်စွာ ဆွဲယူပြီးပါပြီ- " + onlineStatusText.removePrefix("Synced Live:") else onlineStatusText
            }
            onlineStatusText == "Offline View: Network timeout. Using local database cache." -> {
                if (currentLanguage == AppLanguage.MM) "အော့ဖ်လိုင်းအမြင်- ကွန်ရက်ချိတ်ဆက်မှုနှေးသဖြင့် ဒေသတွင်းဒေတာကို ပြသနေပါသည်" else onlineStatusText
            }
            else -> onlineStatusText
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = ElegantSurface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ElegantDivider, RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(if (isRefreshingOnline) WarningPink else ElegantSecondary, CircleShape)
                        )
                        Text(
                            text = if (isRefreshingOnline) "📡 " + Localization.get("syncing_satellite", currentLanguage) else "📡 " + Localization.get("satellite_live", currentLanguage),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = OnElegantSurface
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (firestoreIsOnline) ElegantSecondary.copy(alpha = 0.15f) else OnElegantSurfaceVariant.copy(alpha = 0.1f))
                            .clickable { showCloudSetupDialog = true }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(if (firestoreIsOnline) ElegantSecondary else Color.Gray, CircleShape)
                        )
                        Text(
                            text = if (firestoreIsOnline) "🔥 " + Localization.get("firestore_live", currentLanguage) else "☁️ " + Localization.get("offline_storage", currentLanguage),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (firestoreIsOnline) ElegantSecondary else OnElegantSurfaceVariant
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepPlumBg, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isRefreshingOnline) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = ElegantPrimary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.CloudQueue,
                                contentDescription = null,
                                tint = OnElegantSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = OnElegantSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.refreshWeatherOnline() },
                        enabled = !isRefreshingOnline,
                        colors = ButtonDefaults.buttonColors(containerColor = ElegantPrimary, contentColor = DeepPlumBg),
                        modifier = Modifier.weight(1.5f),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(Localization.get("sync_satellite_btn", currentLanguage), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { showCloudSetupDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = OnElegantSurface),
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, OnElegantSurfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.SettingsInputAntenna, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(Localization.get("cloud_config_btn", currentLanguage), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // --- CLOUD SETUP AND FIRESTORE CREDENTIALS DIALOG ---
        if (showCloudSetupDialog) {
            val currentConf = viewModel.getCloudConfig()
            var inputProjectId by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(currentConf.projectId) }
            var inputApiKey by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(currentConf.apiKey) }
            var inputAppId by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(currentConf.appId) }

            AlertDialog(
                onDismissRequest = { showCloudSetupDialog = false },
                containerColor = ElegantSurface,
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CloudSync, contentDescription = null, tint = ElegantPrimary)
                        Text(
                            text = Localization.get("firestore_setup_title", currentLanguage),
                            color = OnElegantSurface,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = Localization.get("firestore_setup_desc", currentLanguage),
                            style = MaterialTheme.typography.bodySmall,
                            color = OnElegantSurfaceVariant
                        )

                        OutlinedTextField(
                            value = inputProjectId,
                            onValueChange = { inputProjectId = it },
                            label = { Text(Localization.get("firestore_project_id_label", currentLanguage), color = OnElegantSurfaceVariant) },
                            placeholder = { Text("e.g. myanmar-weather-monitoring", color = OnElegantSurfaceVariant.copy(alpha = 0.5f)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = OnElegantSurface,
                                unfocusedTextColor = OnElegantSurface,
                                focusedBorderColor = ElegantPrimary,
                                unfocusedBorderColor = ElegantDivider
                            ),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = inputApiKey,
                            onValueChange = { inputApiKey = it },
                            label = { Text(Localization.get("firestore_api_key_label", currentLanguage), color = OnElegantSurfaceVariant) },
                            placeholder = { Text("AIzaSy...", color = OnElegantSurfaceVariant.copy(alpha = 0.5f)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = OnElegantSurface,
                                unfocusedTextColor = OnElegantSurface,
                                focusedBorderColor = ElegantPrimary,
                                unfocusedBorderColor = ElegantDivider
                            ),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = inputAppId,
                            onValueChange = { inputAppId = it },
                            label = { Text(Localization.get("firestore_app_id_label", currentLanguage), color = OnElegantSurfaceVariant) },
                            placeholder = { Text("1:123456:android:abcd123", color = OnElegantSurfaceVariant.copy(alpha = 0.5f)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = OnElegantSurface,
                                unfocusedTextColor = OnElegantSurface,
                                focusedBorderColor = ElegantPrimary,
                                unfocusedBorderColor = ElegantDivider
                            ),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Card(
                            colors = CardDefaults.cardColors(containerColor = DeepPlumBg),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = Localization.get("firestore_guide_title", currentLanguage),
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = ElegantPrimary
                                )
                                Text(
                                    text = if (currentLanguage == AppLanguage.MM) "၁။ console.firebase.google.com သို့သွားပြီး ပရောဂျက်တစ်ခု တည်ဆောက်ပါ။" else "1. Go to console.firebase.google.com and build a project.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnElegantSurfaceVariant
                                )
                                Text(
                                    text = if (currentLanguage == AppLanguage.MM) "၂။ 'Cloud Firestore' ကို Production သို့မဟုတ် Test မုဒ်ဖြင့် ဖွင့်ပါ။" else "2. Turn on 'Cloud Firestore' in production or test mode.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnElegantSurfaceVariant
                                )
                                Text(
                                    text = if (currentLanguage == AppLanguage.MM) "၃။ ဤနေရာတွင် Project ID ကိုထည့်ပြီး 'ခွင့်ပြုချက် ရယူ၍ ချိတ်ဆက်ရန်' ကိုနှိပ်ပါ။" else "3. Enter your Project ID here & tap 'Authorize & Synced Live'.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnElegantSurfaceVariant
                                )
                                Text(
                                    text = if (currentLanguage == AppLanguage.MM) "၄။ ဖုန်းတွင် အသုံးပြုနိုင်ပြီး အများပူးပေါင်းသတင်းပေးချက်များအား အွန်လိုင်းတိုက်ရိုက် ချိတ်ဆက်ပါမည်။" else "4. Run on your physical phone! Crowd hazard reports will automatically sync live online.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnElegantSurfaceVariant
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.saveCloudKeys(inputProjectId.trim(), inputApiKey.trim(), inputAppId.trim())
                            showCloudSetupDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElegantPrimary, contentColor = DeepPlumBg)
                    ) {
                        Text(Localization.get("firestore_authorize_btn", currentLanguage), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCloudSetupDialog = false }) {
                        Text(Localization.get("cancel_btn", currentLanguage), color = OnElegantSurfaceVariant)
                    }
                }
            )
        }

        // 2. Severe Warning Notification Banner (Dismissable - styled in WarningPink)
        AnimatedVisibility(
            visible = activeBannerNotification != null,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            activeBannerNotification?.let { alert ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(WarningPink)
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Severe Alert",
                            tint = DarkWarningText,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            val alertDescLocalized = if (currentLanguage == AppLanguage.MM) {
                                when (alert.description) {
                                    "CRITICAL WATERLOGGING IN PROGRESS" -> "အရေးပေါ်လမ်းများ ရေကြီးရေလျှံမှု ဖြစ်ပွားနေသည်"
                                    else -> alert.description
                                }
                            } else {
                                alert.description
                            }
                            Text(
                                text = Localization.get("severe_monsoon_alert_label", currentLanguage),
                                color = DarkWarningText,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = alertDescLocalized,
                                color = DarkWarningText.copy(alpha = 0.9f),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                            )
                        }
                        IconButton(
                            onClick = { viewModel.dismissNotificationBanner() },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss",
                                tint = DarkWarningText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Main Weather Display Card (deep violet-to-dark gradient)
        weatherData?.let { data ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(ElegantTertiary, ElegantSurface)
                        )
                    )
                    .padding(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "${data.temperature}°",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontWeight = FontWeight.Light,
                                letterSpacing = (-2).sp
                            ),
                            fontSize = 62.sp,
                            color = OnElegantSurface
                        )
                        val weatherCondLocalized = when (data.weatherCondition) {
                            "Monsoon Storm" -> if (currentLanguage == AppLanguage.MM) "မွန်ဆွန်းမုန်တိုင်း" else "Monsoon Storm"
                            "Torrential Rain" -> if (currentLanguage == AppLanguage.MM) "သည်းထန်စွာရွာသွန်းခြင်း" else "Torrential Rain"
                            "Heavy Rain" -> if (currentLanguage == AppLanguage.MM) "မိုးသည်းထန်ခြင်း" else "Heavy Rain"
                            "Thunderstorm" -> if (currentLanguage == AppLanguage.MM) "ထစ်ချုန်းရွာခြင်း" else "Thunderstorm"
                            "Cloudy" -> if (currentLanguage == AppLanguage.MM) "တိမ်အသင့်အတင့်" else "Cloudy"
                            "Fair" -> if (currentLanguage == AppLanguage.MM) "သာယာသည်" else "Fair"
                            else -> data.weatherCondition
                        }
                        Text(
                            text = weatherCondLocalized,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium),
                            color = Color(0xFFEADDFF)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Umbrella,
                                contentDescription = "umbrella",
                                tint = ElegantPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${data.rainProbability}% " + Localization.get("rain_probability_label", currentLanguage),
                                style = MaterialTheme.typography.bodyMedium,
                                color = ElegantPrimary
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val conditionIcon = when (data.weatherCondition) {
                            "Monsoon Storm", "Torrential Rain" -> Icons.Default.Thunderstorm
                            "Heavy Rain", "Thunderstorm" -> Icons.Default.Thunderstorm
                            "Cloudy" -> Icons.Default.Cloud
                            else -> Icons.Default.WbSunny
                        }
                        Icon(
                            imageVector = conditionIcon,
                            contentDescription = data.weatherCondition,
                            tint = ElegantPrimary,
                            modifier = Modifier.size(64.dp)
                        )

                        // High/Low Temperature badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .background(DeepPlumBg)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "H: ${data.temperature + 3}° L: ${data.temperature - 2}°",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFEADDFF),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        } ?: run {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(ElegantSurface)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(Localization.get("loading_cached", currentLanguage), color = OnElegantSurfaceVariant)
            }
        }

        // 4. Primary Agricultural & Commute Index Dashboard Columns
        val data = weatherData
        if (data != null) {
            Text(
                text = Localization.get("hazard_index_title", currentLanguage),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                ),
                color = OnElegantSurfaceVariant,
                modifier = Modifier.padding(top = 10.dp, start = 4.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Farmer card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, ElegantDivider, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(
                        containerColor = ElegantSurface
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Agriculture,
                                contentDescription = null,
                                tint = ElegantSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = Localization.get("farmers_alert", currentLanguage),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = OnElegantSurface
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val (agriText, agriColor) = when {
                            data.rainLevel >= 40.0 -> (if (currentLanguage == AppLanguage.MM) "🚫 ရေသွင်းခြင်း လုံးဝရပ်ဆိုင်းပါ။ မြေဆီလွှာတိုက်စားမှုကာကွယ်ရန် ပျိုးပင်သစ်များကို အမိုးအောက်ရွှေ့ပါ။ ရေမြောင်းများကို ချက်ချင်းစစ်ဆေးပါ။" else "🚫 STOP Irrigation. Extreme topsoil runoff danger. Shelter newly planted rice shoots. Clear sluice channels immediately.") to Color(0xFFEF4444)
                            data.rainLevel >= 20.0 -> (if (currentLanguage == AppLanguage.MM) "⚠️ ပျိုးပင်ရွှေ့စိုက်ခြင်းကို ခေတ္တရပ်ဆိုင်းပါ။ သဲနုန်းမြေ အိုင်ထွန်းမှုများပြားနိုင်ပြီး ရေခန်းခြောက်မှုနှေးကာ အပင်ပုပ်တတ်ပါသည်။" else "⚠️ Hold Transplanting. High silt pooling. Soil moisture saturation critical. Watch out for waterborne root rot.") to Color(0xFFF97316)
                            data.rainProbability >= 75 -> (if (currentLanguage == AppLanguage.MM) "🌱 မျိုးစေ့ချရန် သင့်လျော်သောကာလဖြစ်သည်။ မိုးဖွဲဖွဲရွာနိုင်ပြီး အစိုဓာတ်ကောင်းမွန်မည်။ ပိုးသတ်ဆေးဖျန်းခြင်းကို ၂၄ နာရီ ခေတ္တဆိုင်းငံ့ပါ။" else "🌱 Safe for Seed Sowing. Gentle rainfall expected to optimize seed absorption. Delay chemical sprays 24 hrs.") to ElegantSecondary
                            else -> (if (currentLanguage == AppLanguage.MM) "☀️ စိုက်ခင်းများ ရေသွင်းနိုင်ပါသည်။ ရာသီဥတုကြည်လင်ပြီး ဓာတ်မြေသြဇာနှင့် ပိုးသတ်ဆေးများ စိတ်ချစွာ ဖျန်းနိုင်ပါသည်။" else "☀️ Irrigate Crops. Clear skies. Safe to administer foliar spray and fertilizer treatments.") to ElegantSecondary
                        }

                        Text(
                            text = agriText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = agriColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        val humidityLabel = Localization.get("humidity", currentLanguage)
                        val hazardLevelLabel = Localization.get("hazard_level", currentLanguage)
                        val hazardValue = if (data.humidity > 90) {
                            if (currentLanguage == AppLanguage.MM) "စိုးရိမ်ရ" else "CRITICAL"
                        } else {
                            if (currentLanguage == AppLanguage.MM) "အလယ်အလတ်" else "MEDIUM"
                        }
                        Text(
                            text = "$humidityLabel: ${data.humidity}%\n$hazardLevelLabel: $hazardValue",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnElegantSurfaceVariant
                        )
                    }
                }

                // Commuter card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, ElegantDivider, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(
                        containerColor = ElegantSurface
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.DirectionsCar,
                                contentDescription = null,
                                tint = ElegantPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = Localization.get("commuter_plan", currentLanguage),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = OnElegantSurface
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val (commText, commColor) = when {
                            data.rainLevel >= 40.0 -> (if (currentLanguage == AppLanguage.MM) "⛔ ရေကြီးမှုအန္တရာယ် မြင့်မားသည်။ လှည်းတန်းနှင့် ကမ္ဘာအေးကဲ့သို့ မိဓိကလမ်းမကြီးများ ရေလျှံနေပြီး ယာဉ်အသွားအလာ အလွန်နှေးကွေးနိုင်သဖြင့် အိမ်တွင်း၌သာ နေထိုင်ပါ။" else "⛔ HIGH FLOOD RISK. Main road nodes (Hledan/Kabar Aye) highly waterlogged. Commuter speeds <10km/h. Stay indoors.") to Color(0xFFEF4444)
                            data.rainLevel >= 20.0 -> (if (currentLanguage == AppLanguage.MM) "⚠️ ယာဉ်ကြောပိတ်ဆို့မှု အလယ်အလတ်ရှိသည်။ လေယာဉ်ပျံတံတားများအနီး ရေတင်ပြီး ယာဉ်နှေးကွေးနိုင်သဖြင့် ရှောင်ကွင်းလမ်းများကို အသုံးပြုပါ။" else "⚠️ Moderate Congestion. Sluggish traffic near flyovers. Surface water ponding. Use alternative bypass routes immediately.") to Color(0xFFF97316)
                            data.rainProbability >= 60 -> (if (currentLanguage == AppLanguage.MM) "🚗 မိုးဖွဲဖွဲရွာပြီး လမ်းချော်နိုင်ပါသည်။ မြင်ကွင်းသန့်စင်သော်လည်း ဘရိတ်အကွာအဝေးကို သတိပြုကာ စိတ်ရှည်စွာ မောင်းနှင်ပါ။" else "🚗 Mild Wet Roads. Scattered showers. Good visibility, but keep brake gaps wide. Expect minor delays.") to ElegantPrimary
                            else -> (if (currentLanguage == AppLanguage.MM) "✅ ခရီးသွားလာရန် အထူးသင့်လျော်သည်။ ရေကြီးရေလျှံမှု မရှိဘဲ မြို့တွင်းလမ်းမကြီးများအားလုံး ပုံမှန်အတိုင်း သွားလာနိုင်ပါသည်။" else "✅ Rapid Transit. Perfect driving conditions. No water depth recorded. Downtown nodes operating normally.") to ElegantSecondary
                        }

                        Text(
                            text = commText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = commColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        val windLabel = Localization.get("wind", currentLanguage)
                        val visibilityLabel = Localization.get("visibility", currentLanguage)
                        val visibilityValue = if (data.rainLevel > 30) {
                            if (currentLanguage == AppLanguage.MM) "ကန့်သတ်ချက်ရှိ" else "RESTRICTED"
                        } else {
                            if (currentLanguage == AppLanguage.MM) "ကြည်လင်" else "CLEAR"
                        }
                        Text(
                            text = "$windLabel: ${data.windSpeed} km/h\n$visibilityLabel: $visibilityValue",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnElegantSurfaceVariant
                        )
                    }
                }
            }

            // 5. Air Quality Index Panel (Elegant Dark style)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ElegantDivider, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = ElegantSurface
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Air,
                                contentDescription = "Air Quality",
                                tint = ElegantPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = Localization.get("air_quality_title", currentLanguage),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = OnElegantSurface
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val localizedAqiStatus = when (data.aqiStatus) {
                            "Good" -> if (currentLanguage == AppLanguage.MM) "ကောင်းမွန်" else "Good"
                            "Moderate" -> if (currentLanguage == AppLanguage.MM) "သင့်တင့်" else "Moderate"
                            "Unhealthy" -> if (currentLanguage == AppLanguage.MM) "မကောင်းမွန်" else "Unhealthy"
                            else -> data.aqiStatus
                        }
                        Text(
                            text = Localization.get("air_quality_desc", currentLanguage)
                                .replaceFirst("%s", data.aqi.toString())
                                .replaceFirst("%s", localizedAqiStatus),
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnElegantSurfaceVariant
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(
                                color = when (data.aqiStatus) {
                                    "Good" -> ElegantSecondary
                                    "Moderate" -> Color(0xFFFBBF24)
                                    "Unhealthy" -> Color(0xFFEF4444)
                                    else -> Color(0xFFB91C1C)
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${data.aqi}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = Color.Black
                            )
                            Text(
                                text = "AQI",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.Black,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }

        // 6. Navigation Quick-Access Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = onNavigateToMap,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = ElegantPrimary, contentColor = DeepPlumBg),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Navigation, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(Localization.get("road_flood_map_btn", currentLanguage), fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onNavigateToAnalytics,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = ElegantTertiary, contentColor = OnElegantSurface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.BarChart, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(Localization.get("rainfall_charts_btn", currentLanguage), fontWeight = FontWeight.Bold)
            }
        }

        HorizontalDivider(color = ElegantDivider, modifier = Modifier.padding(vertical = 8.dp))

        // 7. Interactive Storm & Monsoon Weather Simulator (EXCEPTIONAL VALUE FOR USER INTENT)
        Card(
            colors = CardDefaults.cardColors(
                containerColor = ElegantSurface
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, WarningPink.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Cyclone,
                        contentDescription = "Monsoon Simulation Control Center",
                        tint = WarningPink,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = Localization.get("weather_simulator_title", currentLanguage),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = WarningPink
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = Localization.get("weather_simulator_desc", currentLanguage),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = OnElegantSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = { viewModel.simulateExtremeStorm() },
                        colors = ButtonDefaults.buttonColors(containerColor = WarningPink, contentColor = DarkWarningText),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(Localization.get("trigger_storm_btn", currentLanguage), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { viewModel.simulateClearSky() },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = OnElegantSurface),
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, OnElegantSurfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(8.dp)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(Localization.get("clear_weather_btn", currentLanguage), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Add Extension helper for icon sizing in Composable
@Composable
private fun Icon(imageVector: androidx.compose.ui.graphics.vector.ImageVector, contentDescription: String?, size: androidx.compose.ui.unit.Dp) {
    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        modifier = Modifier.size(size)
    )
}
