package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TrafficAlert
import com.example.ui.WeatherViewModel
import com.example.ui.AppLanguage
import com.example.ui.Localization
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrafficMapScreen(viewModel: WeatherViewModel) {
    val allTrafficAlerts by viewModel.allTrafficAlerts.collectAsState()
    val townships by viewModel.allTownships.collectAsState()
    val currentLanguage by viewModel.currentLanguage.collectAsState()

    var originId by remember { mutableStateOf(1) } // Default Kamayut
    var destinationId by remember { mutableStateOf(9) } // Default Pabedan
    var originExpanded by remember { mutableStateOf(false) }
    var destinationExpanded by remember { mutableStateOf(false) }
    var routeResult by remember { mutableStateOf<RouteDetails?>(null) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Map Header Info
        Card(
            colors = CardDefaults.cardColors(
                containerColor = ElegantSurface
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ElegantDivider, RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Map,
                    contentDescription = null,
                    tint = ElegantPrimary,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        Localization.get("traffic_title", currentLanguage),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = OnElegantSurface
                    )
                    Text(
                        Localization.get("traffic_subtitle", currentLanguage),
                        style = MaterialTheme.typography.bodySmall,
                        color = OnElegantSurfaceVariant
                    )
                }
            }
        }

        // 2. Interactive Route Safety Optimizer when it Rains
        Card(
            colors = CardDefaults.cardColors(
                containerColor = ElegantSurface
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ElegantDivider, RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AltRoute,
                        contentDescription = "Routing Engine",
                        tint = ElegantPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        Localization.get("optimizer_title", currentLanguage),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ElegantPrimary
                    )
                }

                Text(
                    Localization.get("optimizer_desc", currentLanguage),
                    style = MaterialTheme.typography.bodySmall,
                    color = OnElegantSurfaceVariant
                )

                // Selectors
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Start Origin Dropdown
                    Box(modifier = Modifier.weight(1f)) {
                        val originTownship = townships.find { it.id == originId }
                        val originName = if (currentLanguage == AppLanguage.MM) originTownship?.nameMy ?: "စတင်ရာ" else originTownship?.nameEn ?: "Start"
                        OutlinedButton(
                            onClick = { originExpanded = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = OnElegantSurface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, OnElegantSurfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(8.dp)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${if (currentLanguage == AppLanguage.MM) "မှ" else "From"}: $originName",
                                fontSize = 11.sp,
                                maxLines = 1,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        DropdownMenu(
                            expanded = originExpanded,
                            onDismissRequest = { originExpanded = false }
                        ) {
                            townships.take(15).forEach { township ->
                                DropdownMenuItem(
                                    text = { Text(if (currentLanguage == AppLanguage.MM) township.nameMy else township.nameEn) },
                                    onClick = {
                                        originId = township.id
                                        originExpanded = false
                                        routeResult = null
                                    }
                               )
                            }
                        }
                    }

                    // Destination Dropdown
                    Box(modifier = Modifier.weight(1f)) {
                        val destTownship = townships.find { it.id == destinationId }
                        val destName = if (currentLanguage == AppLanguage.MM) destTownship?.nameMy ?: "ပန်းတိုင်" else destTownship?.nameEn ?: "End"
                        OutlinedButton(
                            onClick = { destinationExpanded = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = OnElegantSurface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, OnElegantSurfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(8.dp)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${if (currentLanguage == AppLanguage.MM) "သို့" else "To"}: $destName",
                                fontSize = 11.sp,
                                maxLines = 1,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        DropdownMenu(
                            expanded = destinationExpanded,
                            onDismissRequest = { destinationExpanded = false }
                        ) {
                            townships.take(15).forEach { township ->
                                DropdownMenuItem(
                                    text = { Text(if (currentLanguage == AppLanguage.MM) township.nameMy else township.nameEn) },
                                    onClick = {
                                        destinationId = township.id
                                        destinationExpanded = false
                                        routeResult = null
                                    }
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        routeResult = calculateRainSafeRoute(originId, destinationId, allTrafficAlerts, townships, currentLanguage)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ElegantPrimary, contentColor = DeepPlumBg),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Navigation, contentDescription = null, size = 16.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(Localization.get("route_evaluate_btn", currentLanguage), fontWeight = FontWeight.Bold)
                }

                // 3. Routing Results Block
                routeResult?.let { result ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = if (result.isSafe) ElegantSecondary.copy(alpha = 0.15f) else WarningPink.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = if (result.isSafe) ElegantSecondary else WarningPink,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (result.isSafe) Icons.Default.CheckCircle else Icons.Default.Error,
                                contentDescription = null,
                                tint = if (result.isSafe) ElegantSecondary else WarningPink
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (result.isSafe) {
                                    if (currentLanguage == AppLanguage.MM) "ဘေးကင်းသော လမ်းကြောင်း တွေ့ရှိသည်" else "Clear Safety Pathway Identified"
                                } else {
                                    if (currentLanguage == AppLanguage.MM) "သတိပေးချက် - ရေကြီးသောလမ်းဆုံများ တွေ့ရှိသည်" else "Caution: Flood Intersections on Direct Route"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (result.isSafe) ElegantSecondary else WarningPink
                            )
                        }

                        Text(
                            text = result.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnElegantSurface
                        )

                        if (result.detourNeeded) {
                            HorizontalDivider(color = OnElegantSurfaceVariant.copy(alpha = 0.3f))
                            Text(
                                text = if (currentLanguage == AppLanguage.MM) "💡 လမ်းလွှဲ လမ်းညွှန်ချက် -\n${result.detourAdvice}" else "💡 Detour Guidance:\n${result.detourAdvice}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = ElegantPrimary
                            )
                        }
                    }
                }
            }
        }

        // 4. Live Flooding Intersections List
        Text(
            text = Localization.get("anomaly_title", currentLanguage).replace("%s", allTrafficAlerts.size.toString()),
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp
            ),
            color = OnElegantSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
        )

        allTrafficAlerts.forEach { alert ->
            val matchingTownshipName = if (currentLanguage == AppLanguage.MM) {
                townships.find { it.id == alert.townshipId }?.nameMy ?: "ရန်ကုန်ဆင်ခြေဖုံး"
            } else {
                townships.find { it.id == alert.townshipId }?.nameEn ?: "Yangon Suburb"
            }
            
            val roadNameMM = if (currentLanguage == AppLanguage.MM) {
                when (alert.roadName) {
                    "Hledan Junction" -> "လှည်းတန်းလမ်းဆုံ"
                    "Kabaye Pagoda Road" -> "ကမ္ဘာအေးဘုရားလမ်း"
                    "Insein Road (Near Station)" -> "အင်းစိန်လမ်း (ဘူတာရုံအနီး)"
                    "Strand Road Underpass" -> "ကမ်းနားလမ်းအောက်ဥမင်"
                    else -> alert.roadName
                }
            } else {
                alert.roadName
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = ElegantSurface
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ElegantDivider, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = roadNameMM,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = OnElegantSurface
                            )
                            Text(
                                text = if (currentLanguage == AppLanguage.MM) "မြို့နယ် - $matchingTownshipName" else "Township: $matchingTownshipName",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnElegantSurfaceVariant
                            )
                        }

                        // Waterlogging index icon
                        val severityColor = when (alert.congestionLevel) {
                            "Blocked" -> WarningPink
                            "Heavy" -> Color(0xFFFFD54F) // M3 Yellow
                            else -> ElegantPrimary
                        }

                        val statusLabel = when (alert.congestionLevel) {
                            "Blocked" -> if (currentLanguage == AppLanguage.MM) "လမ်းပိတ်" else "Blocked"
                            "Heavy" -> if (currentLanguage == AppLanguage.MM) "ယာဉ်ကျောပိတ်ဆို့" else "Heavy"
                            "Normal", "Nominal" -> if (currentLanguage == AppLanguage.MM) "ပုံမှန်" else "Nominal"
                            else -> alert.congestionLevel
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(severityColor.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = statusLabel.uppercase(),
                                color = severityColor,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                fontSize = 10.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Water,
                            contentDescription = "Flood depth",
                            tint = ElegantPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        val depthVal = if (currentLanguage == AppLanguage.MM) {
                            when (alert.floodingDepth) {
                                "Ankle Deep (6 cm)" -> "ခြေကျင်းဝတ် (၆ စင်တီမီတာ)"
                                "Knee Deep (35 cm)" -> "ဒူးဆစ်အထိ (၃၅ စင်တီမီတာ)"
                                "Severe (55 cm)" -> "အန္တရာယ်ရှိ (၅၅ စင်တီမီတာ)"
                                "Damp (1 cm)" -> "မိုးရေစိုစွတ်မှု (၁ စင်တီမီတာ)"
                                "Dry" -> "ခြောက်သွေ့"
                                else -> alert.floodingDepth
                            }
                        } else {
                            alert.floodingDepth
                        }
                        Text(
                            text = Localization.get("flood_depth_label", currentLanguage).replace("%s", depthVal),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = OnElegantSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AltRoute,
                            contentDescription = "Alternate route",
                            tint = ElegantTertiary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        val altTextVal = if (currentLanguage == AppLanguage.MM) {
                            when (alert.alternateRoute) {
                                "Use Pyay Road flyover / detour lanes" -> "ပြည်လမ်း ခုံးကျော်တံတား သို့မဟုတ် ရှောင်ကွင်းလမ်းကို သုံးပါ"
                                "Divert through University Avenue" -> "တက္ကသိုလ်ရိပ်သာလမ်းမှ လွှဲပြောင်းမောင်းနှင်ပါ"
                                "Detour via Baho Road secondary corridors" -> "ဗဟိုလမ်း ဘေးထွက်လမ်းသွယ်များမှ ရှောင်မောင်းပါ"
                                "Use elevated bypass lanes on Merchant Road" -> "ကုန်သည်လမ်းရှိ အဆင့်မြင့်ရှောင်ကွင်းလမ်းကို သုံးပါ"
                                else -> alert.alternateRoute
                            }
                        } else {
                            alert.alternateRoute
                        }
                        Text(
                            text = Localization.get("alternate_route_label", currentLanguage).replace("%s", altTextVal),
                            style = MaterialTheme.typography.bodySmall,
                            color = OnElegantSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

data class RouteDetails(
    val isSafe: Boolean,
    val description: String,
    val detourNeeded: Boolean,
    val detourAdvice: String
)

private fun calculateRainSafeRoute(
    originId: Int,
    destId: Int,
    alerts: List<TrafficAlert>,
    townships: List<com.example.data.Township>,
    currentLanguage: AppLanguage
): RouteDetails {
    if (originId == destId) {
        val msgEmpty = if (currentLanguage == AppLanguage.MM) "သင်ရောက်ရှိနေပါပြီ။ ခရီးသွားရန် မလိုအပ်ပါ။" else "You are already at your destination. No travel required."
        return RouteDetails(
            isSafe = true,
            description = msgEmpty,
            detourNeeded = false,
            detourAdvice = ""
        )
    }

    val t1 = if (currentLanguage == AppLanguage.MM) townships.find { it.id == originId }?.nameMy ?: "" else townships.find { it.id == originId }?.nameEn ?: ""
    val t2 = if (currentLanguage == AppLanguage.MM) townships.find { it.id == destId }?.nameMy ?: "" else townships.find { it.id == destId }?.nameEn ?: ""

    // check if any active flood points coincide with origin or destination township
    val originAlerts = alerts.filter { it.townshipId == originId && it.congestionLevel == "Blocked" }
    val destAlerts = alerts.filter { it.townshipId == destId && it.congestionLevel == "Blocked" }
    
    // check if there are major blocked crossroads in Yangon transit corridor
    val pathAlerts = alerts.filter { it.congestionLevel == "Blocked" || it.floodingDepth.contains("Severe", ignoreCase = true) || it.floodingDepth.contains("Knee", ignoreCase = true) }

    return when {
        originAlerts.isNotEmpty() -> {
            RouteDetails(
                isSafe = false,
                description = if (currentLanguage == AppLanguage.MM) "ထွက်ခွာမည့်နေရာ $t1 သည် ရေကြီးရေလျှံမှု အလွန်ဆိုးရွားနေသဖြင့် ပုံမှန်ယာဉ်များ ဖြတ်သန်းခွင့်မပြုပါ။" else "Departure point $t1 is heavily waterlogged. Standing water prevents normal vehicular egress.",
                detourNeeded = true,
                detourAdvice = if (currentLanguage == AppLanguage.MM) "ခရီးစဉ်ကို ရွှေ့ဆိုင်းပါ။ ဒေသတွင်းလမ်းများ ခြေကျင်းဝတ်မှ ဒူးဆစ်အထိ ရေနစ်မြုပ်နေပါသည်။ အရေးပေါ်ကိစ္စများအတွက် ကမ်းနားလမ်းရှောင်ကွင်းလမ်းကို သုံးပါ။" else "Postpone trip. Local roads are ankle to knee deep in sewers. In emergency, use Strand Road bypass links."
             )
        }
        destAlerts.isNotEmpty() -> {
            RouteDetails(
                isSafe = false,
                description = if (currentLanguage == AppLanguage.MM) "ပန်းတိုင်ဖြစ်သော $t2 သည် အဆမတန် မြန်ဆန်စွာရေကြီးမှုကြောင့် ပိတ်ဆို့နေပါသည်။" else "Destination point $t2 is blocked due to active severe flash flooding. Surface runoffs cannot drain.",
                detourNeeded = true,
                detourAdvice = if (currentLanguage == AppLanguage.MM) "အနီးအနားရှိ မြင့်မားသောလမ်းသွယ်များမှ ရှောင်မောင်းပါ။ အိမ်စီးကားအသေးများကို မသုံးပါနှင့်။ ရေတံခါးများပွင့်သည်အထိ ခေတ္တစောင့်ဆိုင်းပါ။" else "Alternative entry via adjacent elevated secondary blocks. Avoid driving passenger sedans. Wait for local tidal gates to open."
            )
        }
        pathAlerts.isNotEmpty() -> {
            val blockedPoint = pathAlerts.first()
            val pointName = if (currentLanguage == AppLanguage.MM) {
                // If it's Hledan Junction
                when (blockedPoint.roadName) {
                    "Hledan Junction" -> "လှည်းတန်းလမ်းဆုံ"
                    "Kabaye Pagoda Road" -> "ကမ္ဘာအေးဘုရားလမ်း"
                    "Insein Road (Near Station)" -> "อင်းစိန်လမ်း (ဘူတာရုံအနီး)"
                    "Strand Road Underpass" -> "ကမ်းနားလမ်းအောက်ဥမင်"
                    else -> blockedPoint.roadName
                }
            } else {
                blockedPoint.roadName
            }
            val altAdvice = if (currentLanguage == AppLanguage.MM) {
                when (blockedPoint.alternateRoute) {
                    "Use Pyay Road flyover / detour lanes" -> "ပြည်လမ်း ခုံးကျော်တံတား သို့မဟုတ် ရှောင်ကွင်းလမ်းကို သုံးပါ"
                    "Divert through University Avenue" -> "တက္ကသိုလ်ရိပ်သာလမ်းမှ လွှဲပြောင်းမောင်းနှင်ပါ"
                    "Detour via Baho Road secondary corridors" -> "ဗဟိုလမ်း ဘေးထွက်လမ်းသွယ်များမှ ရှောင်မောင်းပါ"
                    "Use elevated bypass lanes on Merchant Road" -> "ကုန်သည်လမ်းရှိ အဆင့်မြင့်ရှောင်ကွင်းလမ်းကို သုံးပါ"
                    else -> blockedPoint.alternateRoute
                }
            } else {
                blockedPoint.alternateRoute
            }
            RouteDetails(
                isSafe = false,
                description = if (currentLanguage == AppLanguage.MM) "$t1 မှ $t2 သို့ တိုက်ရိုက်သွားသောလမ်းကြောင်းသည် လမ်းဆုံအတားအဆီး '$pointName' လုံးဝပိတ်ဆို့နေသဖြင့် ပြတ်တောက်နေပါသည်။" else "Standard direct route from $t1 to $t2 is disrupted by a major node barrier: '$pointName' is completely blocked.",
                detourNeeded = true,
                detourAdvice = altAdvice
            )
        }
        else -> {
            RouteDetails(
                isSafe = true,
                description = if (currentLanguage == AppLanguage.MM) "$t1 မှ $t2 သို့ သွားသော တိုက်ရိုက်လမ်းကြောင်း စိုစွတ်သောအဆင့်သာ ရှိပြီး အန္တရာယ်မရှိပါ။ ဆိုးရွားသော ရေဝင်ပိတ်ဆို့မှုများ သို့မဟုတ် နက်ရှိုင်းသော ရေအိုင်များ မရှိပါ။" else "Direct pathways from $t1 to $t2 are operating with nominal damp surfaces. No severe water blocks or deep pooling detected.",
                detourNeeded = false,
                detourAdvice = if (currentLanguage == AppLanguage.MM) "သတိရှိစွာ မောင်းနှင်ပါ။ ဝိုင်ပါများကို ဖွင့်ထားပါ။" else "Drive cautiously under speed limits. Keep wipers active."
            )
        }
    }
}

// Custom Icon helper for this file
@Composable
private fun Icon(imageVector: androidx.compose.ui.graphics.vector.ImageVector, contentDescription: String?, size: androidx.compose.ui.unit.Dp) {
    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        modifier = Modifier.size(size)
    )
}
