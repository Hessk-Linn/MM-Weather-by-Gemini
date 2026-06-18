package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.WeatherViewModel
import com.example.ui.AppLanguage
import com.example.ui.Localization
import com.example.ui.components.RainfallChart

@Composable
fun AnalyticsScreen(viewModel: WeatherViewModel) {
    val selectedTownship by viewModel.selectedTownship.collectAsState()
    val historicalData by viewModel.historicalTrends.collectAsState()
    val generalData by viewModel.generalHistoricaltrends.collectAsState()
    val currentLanguage by viewModel.currentLanguage.collectAsState()

    val scrollState = rememberScrollState()

    val name = if (currentLanguage == AppLanguage.MM) selectedTownship?.nameMy ?: "ရန်ကုန်" else selectedTownship?.nameEn ?: "Yangon"
    val analyticsSuffix = if (currentLanguage == AppLanguage.MM) "ဆန်းစစ်ချက်အညွှန်းကိန်းများ" else "Analytics"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Title Banner
        Column {
            Text(
                text = "$name $analyticsSuffix",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = Localization.get("analytics_subtitle", currentLanguage),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // 2. Custom Canvas Graph Block
        if (historicalData.isNotEmpty()) {
            RainfallChart(
                historicalData = historicalData,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (currentLanguage == AppLanguage.MM) "ဒေသတွင်း မိုးရေချိန်လမ်းကြောင်းတွက်ချက်နေပါသည်..." else "Initializing local trend analytics...",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 3. Comparative Analytics Metric Card
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CompareArrows,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        Localization.get("comparative_regional_title", currentLanguage),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                val totalTownshipRain = historicalData.sumOf { it.averageRainfall }
                val totalYangonRain = generalData.sumOf { it.averageRainfall }

                val textOutput = if (currentLanguage == AppLanguage.MM) {
                    if (totalTownshipRain > totalYangonRain) {
                        "⚠️ မိုးရွာသွန်းမှု မြင့်မားနိုင်သောမုဒ်\nသင်ရွေးချယ်ထားသောမြို့နယ် '$name' သည် စုစုပေါင်းပျမ်းမျှမိုးရေချိန် ${totalTownshipRain.toInt()}မီလီမီတာ ရှိပြီး ရန်ကုန်မြို့တစ်ဝှမ်းလုံး၏ ပျမ်းမျှမိုးရေချိန် ${totalYangonRain.toInt()}မီလီမီတာထက် ပိုမိုများပြားပါသည်။ မြေစေးမြေဆီလွှာများ လျင်မြန်စွာ ရေပြည့်ဝနိုင်သဖြင့် ရေနုတ်မြောင်းများကို ကြိုတင်ရှင်းလင်းထားပါ။"
                    } else {
                        "✅ ပုံမှန် မိုးရေချိန် အခြေအနေ\nသင်ရွေးချယ်ထားသောမြို့နယ် '$name' သည် စုစုပေါင်းပျမ်းမျှမိုးရေချိန် ${totalTownshipRain.toInt()}မီလီမီတာ ရှိပြီး ရန်ကုန်မြို့တစ်ဝှမ်းလုံး၏ ပျမ်းမျှအညွှန်းကိန်းအောက် လျော့နည်းပါသည်။ သီးနှံရင့်မှည့်ချိန်အတွင်း မြန်ဆန်စွာ ရေထုတ်နိုင်မည့် အခြေအနေကောင်း ဖြစ်ပါသည်။"
                    }
                } else {
                    if (totalTownshipRain > totalYangonRain) {
                        "⚠️ HIGH WATER ACCUMULATION BOUND\nYour selected township '$name' averages ${totalTownshipRain.toInt()}mm cumulative monsoonal load, exceeding the general Yangon average of ${totalYangonRain.toInt()}mm. Silt clay soils will saturate rapidly. Clear supplementary field channels."
                    } else {
                        "✅ STANDARD HYDROLOGIC DISCHARGE\nYour selected township '$name' averages ${totalTownshipRain.toInt()}mm, slightly below the district max levels. Ideal for rapid irrigation draining during crop maturation phases."
                    }
                }

                Text(
                    text = textOutput,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (totalTownshipRain > totalYangonRain) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )
            }
        }

        // 4. Farmer & Commuter Monthly Scheduling Matrix (UTTERLY COMPLETE METRIC)
        Text(
            text = Localization.get("matrix_title", currentLanguage),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
        )

        val phases = if (currentLanguage == AppLanguage.MM) {
            listOf(
                PhaseItem(
                    title = "၁။ ပျိုးထောင်မျိုးစေ့ချကာလ (မေလ)",
                    color = Color(0xFF10B981),
                    farmers = "ပျိုးခင်းများကို သေချာစွာပြင်ဆင်ပါ။ သဘာဝမြေဆွေးထည့်သွင်းပေးပါ။ လယ်ကွက်အနားသတ်များတွင် ရေနုတ်မြောင်းများ လုံလောက်စွာ စီစဉ်ထားပါ။",
                    commuters = "ကားဘရိတ်များကို စစ်ဆေးပါ။ မိုးကာဝိုင်ပါအဟောင်းများကို အသစ်လဲလှယ်ပါ။ အင်တာနက်မလိုဘဲ သုံးနိုင်သည့် အော့ဖ်လိုင်းမြေပုံအညွှန်းများ သိမ်းဆည်းထားပါ။"
                ),
                PhaseItem(
                    title = "၂။ ကောက်စိုက်ပျိုးပင်ရွှေ့ကာလ (ဇွန်လ - ဇူလိုင်လ)",
                    color = Color(0xFF3B82F6),
                    farmers = "ပျိုးပင်များကို ရေတင်နေသော စိုက်ခင်းများသို့ ရွှေ့ပြောင်းစိုက်ပျိုးပါ။ ပျိုးပင်၏ထိပ်ဖျားအထက် ရေမြုပ်မှုမရှိစေရန် သေချာစွာထိန်းညှိပါ။",
                    commuters = "နေ့စဉ်လမ်းဆုံများတွင် ရေကြီးခြင်းကို ကြိုတင်မျှော်လင့်ထားပါ။ သွားလာချိန်အား ၃၀ မိနစ်စောထွက်ပါ။ ဒီရေတက်ချိန် လမ်းမကြီးများပေါ် ဖြတ်မောင်းခြင်းမှ ရှောင်ကြဉ်ပါ။"
                ),
                PhaseItem(
                    title = "၃။ သည်းထန်စွာမိုးရွာသွန်းကာလ (သြဂုတ်လ - စက်တင်ဘာလ)",
                    color = Color(0xFFF59E0B),
                    farmers = "ပဲများ၊ စပါးများ ဘက်တီးရီးယားပုပ်ခြင်းမှ စစ်ဆေးပါ။ ရိတ်သိမ်းပြီးအသီးအနှံများကို မိုးကာများဖြင့် ဖုံးအုပ်ထားပါ။ ပိုးသတ်ဆေးဖျန်းခြင်းကို ရှောင်ကြည်ပါ။",
                    commuters = "လျှပ်စစ်မီးပြတ်တောက်ခြင်းနှင့် လမ်းပိတ်ဆို့မှုများ မြင့်မားသည်။ လမ်းညွှန်းမြေပုံပေါ်ရှိ အခြားလမ်းရှောင်များကို သုံးပါ။ ရေနက်သော ချိုင့်ခွက်လမ်းများကို ရှောင်ပါ။"
                ),
                PhaseItem(
                    title = "၄။ ရိတ်သိမ်းချိန်ကာလ (အောက်တိုဘာလ)",
                    color = Color(0xFFEF4444),
                    farmers = "မရိတ်သိမ်းမီ ၂ ပတ်အလိုတွင် ကွင်းပြင်အတွင်းမှ ရေပိုများကို ဖောက်ထုတ်ပါ။ ရိတ်သိမ်းပြီး စပါးများကို နေပူရှိန်အောက်တွင် ချက်ချင်း အခြောက်ခံလှန်းပေးပါ။",
                    commuters = "မွန်ဆွန်းရာသီလေပြင်းများ တဖြည်းဖြည်း မိုးစဲသွားပါမည်။ ရန်ကုန်လမ်းမများပေါ်တွင် သန့်ရှင်းကြည်လင်သော မြင်ကွင်းပြန်လည်ရရှိပြီဖြစ်၍ စိတ်အေးချမ်းစွာ မောင်းနှင်ပါ။"
                )
            )
        } else {
            listOf(
                PhaseItem(
                    title = "1. SOWING PHASE (May)",
                    color = Color(0xFF10B981),
                    farmers = "Prepare nursery beds. Administer organic compost. Ensure complete drainage ditches from paddy limits.",
                    commuters = "Service car brakes. Swap expired wiper blades. Stock emergency offline map indexes."
                ),
                PhaseItem(
                    title = "2. TRANSPLANTING ARRIVAL (June - July)",
                    color = Color(0xFF3B82F6),
                    farmers = "Transplant rice seedlings to soaked acreage. Ensure standing water doesn't climb above nursery crown heights.",
                    commuters = "Expect daily intersection floods. Commute with a 30-min schedule margin. Avoid driving during tidal peaks."
                ),
                PhaseItem(
                    title = "3. HIGH MONSOON OUTAGES (Aug - Sept)",
                    color = Color(0xFFF59E0B),
                    farmers = "Surveil fields for bacterial rot. Protect grains under tarp cache. Refrain from applying chemical foliar spray.",
                    commuters = "High threat of grid collapse and blockages. Check alternative routes on road map. Avoid flooded low roads."
                ),
                PhaseItem(
                    title = "4. HARVEST PHASE (October)",
                    color = Color(0xFFEF4444),
                    farmers = "Drain excess field water 2 weeks prior. Dry harvested paddy kernels immediately under clear sun parameters.",
                    commuters = "Monsoon winds subside. Clear vision restored on Yangon road nodes. Drive safe."
                )
            )
        }

        phases.forEach { phase ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, phase.color.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = phase.title,
                        color = phase.color,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Farmer column
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Agriculture, contentDescription = null, tint = phase.color, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(Localization.get("agricultural_label", currentLanguage), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(phase.farmers, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 15.sp)
                        }

                        // Commuter column
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = phase.color, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(Localization.get("transit_plan_label", currentLanguage), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(phase.commuters, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 15.sp)
                        }
                    }
                }
            }
        }
    }
}

data class PhaseItem(
    val title: String,
    val color: Color,
    val farmers: String,
    val commuters: String
)

// Helper Custom Icon
@Composable
private fun Icon(imageVector: androidx.compose.ui.graphics.vector.ImageVector, contentDescription: String?, tint: Color, size: androidx.compose.ui.unit.Dp) {
    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        tint = tint,
        modifier = Modifier.size(size)
    )
}
