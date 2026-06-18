package com.example.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

enum class AppLanguage {
    EN, MM
}

object Localization {
    fun get(key: String, lang: AppLanguage): String {
        return translations[key]?.get(lang) ?: key
    }

    private val translations = mapOf(
        "app_name" to mapOf(
            AppLanguage.EN to "MonsoonAlert",
            AppLanguage.MM to "မွန်ဆွန်းသတိပေးချက်"
        ),
        // Tabs
        "tab_dashboard" to mapOf(
            AppLanguage.EN to "Dashboard",
            AppLanguage.MM to "ပင်မစာမျက်နှာ"
        ),
        "tab_search" to mapOf(
            AppLanguage.EN to "Search",
            AppLanguage.MM to "ရှာဖွေရန်"
        ),
        "tab_traffic" to mapOf(
            AppLanguage.EN to "Traffic Map",
            AppLanguage.MM to "လမ်းညွှန်းမြေပုံ"
        ),
        "tab_charts" to mapOf(
            AppLanguage.EN to "Rain Charts",
            AppLanguage.MM to "မိုးဇယား"
        ),
        "tab_alerts" to mapOf(
            AppLanguage.EN to "Monsoon Center",
            AppLanguage.MM to "သတိပေးချက်စင်တာ"
        ),

        // Dashboard
        "select_township" to mapOf(
            AppLanguage.EN to "Select Township",
            AppLanguage.MM to "မြို့နယ်ရွေးရန်"
        ),
        "offline_cache" to mapOf(
            AppLanguage.EN to "Running in Offline Cache",
            AppLanguage.MM to "အော့ဖ်လိုင်းစနစ်ဖြင့် အသုံးပြုနေသည်"
        ),
        "online_active" to mapOf(
            AppLanguage.EN to "Live Firestore Online active",
            AppLanguage.MM to "Firestore တိုက်ရိုက်ချိတ်ဆက်ထားသည်"
        ),
        "syncing_satellite" to mapOf(
            AppLanguage.EN to "Syncing Satellite...",
            AppLanguage.MM to "ဂြိုဟ်တုဒေတာ ရယူနေသည်..."
        ),
        "satellite_live" to mapOf(
            AppLanguage.EN to "Satellite Live",
            AppLanguage.MM to "ဂြိုဟ်တုတိုက်ရိုက်"
        ),
        "firestore_live" to mapOf(
            AppLanguage.EN to "Firestore Live",
            AppLanguage.MM to "Firestore တိုက်ရိုက်"
        ),
        "offline_storage" to mapOf(
            AppLanguage.EN to "Offline Storage",
            AppLanguage.MM to "အော့ဖ်လိုင်းစနစ်"
        ),
        "sync_satellite_btn" to mapOf(
            AppLanguage.EN to "Sync Satellite Forecast",
            AppLanguage.MM to "ဂြိုဟ်တုဒေတာ ရယူရန်"
        ),
        "cloud_config_btn" to mapOf(
            AppLanguage.EN to "Cloud Config",
            AppLanguage.MM to "ကလောက်ဒ်စနစ်"
        ),
        "rain_probability_label" to mapOf(
            AppLanguage.EN to "Rain Probability",
            AppLanguage.MM to "မိုးရွာနိုင်ခြေ"
        ),
        "loading_cached" to mapOf(
            AppLanguage.EN to "Loading local cached metrics...",
            AppLanguage.MM to "ဒေသတွင်း အော့ဖ်လိုင်းဒေတာဆွဲယူနေသည်..."
        ),
        "hazard_index_title" to mapOf(
            AppLanguage.EN to "COMMUTER & FARMER HAZARD INDEX",
            AppLanguage.MM to "ခရီးသွားနှင့် လယ်သမား ဘေးအန္တရာယ်ညွှန်းကိန်း"
        ),
        "farmers_alert" to mapOf(
            AppLanguage.EN to "Farmers' Alert",
            AppLanguage.MM to "လယ်သမား သတိပေးချက်"
        ),
        "commuter_plan" to mapOf(
            AppLanguage.EN to "Commuter Plan",
            AppLanguage.MM to "ခရီးသွားအစီအစဉ်"
        ),
        "humidity" to mapOf(
            AppLanguage.EN to "Humidity",
            AppLanguage.MM to "စိုထိုင်းဆ"
        ),
        "hazard_level" to mapOf(
            AppLanguage.EN to "Hazard Level",
            AppLanguage.MM to "အန္တရာယ်အခြေအနေ"
        ),
        "wind" to mapOf(
            AppLanguage.EN to "Wind",
            AppLanguage.MM to "လေတိုက်နှုန်း"
        ),
        "visibility" to mapOf(
            AppLanguage.EN to "Visibility",
            AppLanguage.MM to "မြင်ကွင်း"
        ),
        "air_quality_title" to mapOf(
            AppLanguage.EN to "Local Air Quality Index (AQI)",
            AppLanguage.MM to "လေထုအရည်အသွေး ညွှန်းကိန်း (AQI)"
        ),
        "air_quality_desc" to mapOf(
            AppLanguage.EN to "Current township index is %s which is categorized as %s.",
            AppLanguage.MM to "လက်ရှိမြို့နယ်၏ လေထုအရည်အသွေးညွှန်းကိန်းမှာ %s ဖြစ်ပြီး %s အဆင့်အဖြစ် သတ်မှတ်ထားပါသည်။"
        ),
        "road_flood_map_btn" to mapOf(
            AppLanguage.EN to "Road Flood Map",
            AppLanguage.MM to "လမ်းရေကြီးမှုမြေပုံ"
        ),
        "rainfall_charts_btn" to mapOf(
            AppLanguage.EN to "Rainfall Charts",
            AppLanguage.MM to "မိုးရေချိန်ဇယား"
        ),
        "weather_simulator_title" to mapOf(
            AppLanguage.EN to "Myanmar Monsoon Weather Simulator",
            AppLanguage.MM to "မြန်မာ့မွန်ဆွန်း ရာသီဥတု သရုပ်ပြစနစ်"
        ),
        "weather_simulator_desc" to mapOf(
            AppLanguage.EN to "Test the app's real-time features! Click below to trigger extreme cloud/monsoon warnings, flooding washouts, and severe notifications, then clear them to normal skies.",
            AppLanguage.MM to "အက်ပ်၏ တိုက်ရိုက်သတိပေးစနစ်များကို စမ်းသပ်ပါ။ မုန်တိုင်းနှင့် ရေကြီးမှုများအား စမ်းသပ်သရုပ်ပြနိုင်ပါသည်။"
        ),
        "trigger_storm_btn" to mapOf(
            AppLanguage.EN to "🌩️ Trigger Storm Cell",
            AppLanguage.MM to "🌩️ မုန်တိုင်းဆဲလ် စတင်ရန်"
        ),
        "clear_weather_btn" to mapOf(
            AppLanguage.EN to "☀️ Clear Weather",
            AppLanguage.MM to "☀️ ရာသီဥတု ပြန်လည်ကြည်လင်စေရန်"
        ),
        "severe_monsoon_alert_label" to mapOf(
            AppLanguage.EN to "Severe Monsoon Alert",
            AppLanguage.MM to "ပြင်းထန်မွန်ဆွန်း ရာသီဥတုသတိပေးချက်"
        ),

        // Firestore Dialog
        "firestore_setup_title" to mapOf(
            AppLanguage.EN to "Firestore Hosting Setup",
            AppLanguage.MM to "ဖိုင်ယာစတိုး ချိတ်ဆက်သတ်မှတ်ခြင်း"
        ),
        "firestore_setup_desc" to mapOf(
            AppLanguage.EN to "By default, the app pulls weather forecasts from Open-Meteo satellites and caches them locally inside Room. To activate dynamic cross-user live reports, specify your Firebase Firestore Project ID below:",
            AppLanguage.MM to "အက်ပ်သည် Open-Meteo ဂြိုဟ်တုမှ မိုးလေဝသခန့်မှန်းချက်ကို ရည်ညွှန်းပြီး Room တွင် သိမ်းဆည်းပါသည်။ တိုက်ရိုက်သတင်းပေးပို့မှုစနစ်အတွက် သင်၏ ဖိုင်ယာစတိုး ID ထည့်သွင်းပေးပါ။"
        ),
        "firestore_project_id_label" to mapOf(
            AppLanguage.EN to "Firestore Project ID",
            AppLanguage.MM to "ဖိုင်ယာစတိုး Project ID"
        ),
        "firestore_api_key_label" to mapOf(
            AppLanguage.EN to "Web API Key (Optional)",
            AppLanguage.MM to "Web API Key (ဆန္ဒအလျောက်)"
        ),
        "firestore_app_id_label" to mapOf(
            AppLanguage.EN to "Mobile App ID (Optional)",
            AppLanguage.MM to "Mobile App ID (ဆန္ဒအလျောက်)"
        ),
        "firestore_guide_title" to mapOf(
            AppLanguage.EN to "💡 Quick Setup Guide:",
            AppLanguage.MM to "💡 အမြန်တပ်ဆင်ခြင်း လမ်းညွှန် -"
        ),
        "firestore_authorize_btn" to mapOf(
            AppLanguage.EN to "Authorize & Synced Live",
            AppLanguage.MM to "ခွင့်ပြုချက် ရယူ၍ ချိတ်ဆက်ရန်"
        ),
        "cancel_btn" to mapOf(
            AppLanguage.EN to "Cancel",
            AppLanguage.MM to "မလုပ်တော့ပါ"
        ),

        // Alerts Screen
        "active_monsoon_alerts_title" to mapOf(
            AppLanguage.EN to "ACTIVE MONSOON ALERTS (%s)",
            AppLanguage.MM to "တိုက်ရိုက်မွန်ဆွန်းသတိပေးချက်များ (%s)"
        ),
        "no_alerts_desc" to mapOf(
            AppLanguage.EN to "No active monsoon threats recorded. Sky systems nominal.",
            AppLanguage.MM to "လက်ရှိ မွန်ဆွန်းဘေးအန္တရာယ်သတိပေးချက် မရှိပါ။ ရာသီဥတု ပုံမှန်ရှိပါသည်။"
        ),
        "crowdsourced_report_title" to mapOf(
            AppLanguage.EN to "Local Crowdsourced Weather Report",
            AppLanguage.MM to "ဒေသအလိုက် အများပူးပေါင်းသတင်းပေးပို့ချက်"
        ),
        "crowdsourced_report_desc" to mapOf(
            AppLanguage.EN to "Isolated storm cells occur rapidly. Logging a weather observation directly informs nearby farmers and commuters, syncing live to Firestore online when connected.",
            AppLanguage.MM to "မုန်တိုင်းဆဲလ်များသည် လျင်မြန်စွာ ဖြစ်ပေါ်တတ်ပါသည်။ သင်သတင်းတင်ပြခြင်းဖြင့် အနီးရှိတောင်သူများနှင့် ခရီးသွားများကို အချိန်မီသတိပေးရန် ကူညီရာရောက်ပါသည်။"
        ),
        "select_township_header" to mapOf(
            AppLanguage.EN to "Select Your Township Area",
            AppLanguage.MM to "သင့်မြို့နယ် ရွေးချယ်ရန်"
        ),
        "sky_status_header" to mapOf(
            AppLanguage.EN to "Current Sky Status",
            AppLanguage.MM to "လက်ရှိ ရာသီဥတုအခြေအနေ"
        ),
        "rain_intensity_header" to mapOf(
            AppLanguage.EN to "Rain Intensity Speed: %s mm/h",
            AppLanguage.MM to "မိုးရွာသွန်းမှုနှုန်း - %s မီလီမီတာ/နာရီ"
        ),
        "precipitation_chance_header" to mapOf(
            AppLanguage.EN to "Precipitation Chance: %s %%",
            AppLanguage.MM to "မိုးရွာသွန်းနိုင်ခြေ - %s %%"
        ),
        "wind_speed_header" to mapOf(
            AppLanguage.EN to "Wind: %s km/h",
            AppLanguage.MM to "လေတိုက်နှုန်း - %s ကီလိုမီတာ/နာရီ"
        ),
        "humidity_header" to mapOf(
            AppLanguage.EN to "Humidity: %s %%",
            AppLanguage.MM to "စိုထိုင်းဆ - %s %%"
        ),
        "publish_offline_report_btn" to mapOf(
            AppLanguage.EN to "Publish Offline Incident Report",
            AppLanguage.MM to "အော့ဖ်လိုင်းသတင်းပေးချက် ပေးပို့မည်"
        ),

        // Traffic Screen
        "traffic_title" to mapOf(
            AppLanguage.EN to "Live Monsoon Road Flood Map",
            AppLanguage.MM to "မွန်ဆွန်းရေကြီးမှု တိုက်ရိုက်မြေပုံ"
        ),
        "traffic_subtitle" to mapOf(
            AppLanguage.EN to "Real-time waterlogging levels and route congestion on main Yangon arterials.",
            AppLanguage.MM to "ရန်ကုန်မြို့မဓိကလမ်းမကြီးများ၏ ရေကြီးရေလျှံမှုနှင့် ယာဉ်ကြောပိတ်ဆို့မှု တိုက်ရိုက်အခြေအနေ။"
        ),
        "optimizer_title" to mapOf(
            AppLanguage.EN to "Smart Rain-Route Optimizer",
            AppLanguage.MM to "ရေဘေးကင်းလွတ်ရေး လမ်းညွှန်းစနစ်"
        ),
        "optimizer_desc" to mapOf(
            AppLanguage.EN to "Pick your travel coordinates. Our offline engine cross-references active flood points, blocked junctions, and high-tide forecasts to construct a secure bypass route.",
            AppLanguage.MM to "သင်သွားမည့်ခရီးစဉ်ကို ရွေးချယ်ပါ။ ရေကြီးသောလမ်းပိုင်းများနှင့် ပိတ်ဆို့မှုများကို ရှောင်ကွင်းနိုင်မည့် အန္တရာယ်ကင်းသော လမ်းကြောင်းအား တွက်ချက်ပေးပါမည်။"
        ),
        "route_evaluate_btn" to mapOf(
            AppLanguage.EN to "Evaluate & Optimize Route",
            AppLanguage.MM to "ဘေးကင်းသော လမ်းကြောင်း တွက်ချက်ရန်"
        ),
        "anomaly_title" to mapOf(
            AppLanguage.EN to "LIVE INTERSECTION ANOMALIES (%s)",
            AppLanguage.MM to "တိုက်ရိုက် လမ်းဆုံပိတ်ဆို့ရေကြီးမှုများ (%s)"
        ),
        "flood_depth_label" to mapOf(
            AppLanguage.EN to "Flooding depth: %s",
            AppLanguage.MM to "ရေကြီးမှုအတိမ်အနက် - %s"
        ),
        "alternate_route_label" to mapOf(
            AppLanguage.EN to "Alternate: %s",
            AppLanguage.MM to "ရှောင်ကွင်းလမ်းကြောင်း - %s"
        ),

        // Analytics Screen
        "analytics_subtitle" to mapOf(
            AppLanguage.EN to "Township historical data trends (May - October Monsoon span)",
            AppLanguage.MM to "မြို့နယ်အလိုက် မိုးရွာသွန်းမှု သမိုင်းဝင်အချက်အလက်များ (မေလမှ အောက်တိုဘာလအထိ)"
        ),
        "comparative_regional_title" to mapOf(
            AppLanguage.EN to "Comparative Regional Index",
            AppLanguage.MM to "ဒေသအလိုက် မိုးရေချိန်နှိုင်းယှဉ်ချက်"
        ),
        "matrix_title" to mapOf(
            AppLanguage.EN to "MONSOON SCHEDULING INTERVENTION MATRIX",
            AppLanguage.MM to "မွန်ဆွန်းကာလ လုပ်ငန်းခွင် လမ်းညွှန်ချက်ဇယား"
        ),
        "agricultural_label" to mapOf(
            AppLanguage.EN to "Agricultural",
            AppLanguage.MM to "စိုက်ပျိုးရေးလုပ်ငန်း"
        ),
        "transit_plan_label" to mapOf(
            AppLanguage.EN to "Transit Plan",
            AppLanguage.MM to "ခရီးသွားလာရေး"
        ),
        "search_placeholder" to mapOf(
            AppLanguage.EN to "Search all 45 Yangon townships (e.g. Kamayut)...",
            AppLanguage.MM to "ရန်ကုန် ၄၅ မြို့နယ်ထဲမှ ရှာဖွေပါ (ဥပမာ - ကမာရွတ်)..."
        ),
        "coverage_status" to mapOf(
            AppLanguage.EN to "Coverage Status: Complete (%s found)",
            AppLanguage.MM to "လွှမ်းခြုံမှု - ပြီးပြည့်စုံမှု (%s ခု တွေ့ရှိသည်)"
        ),
        "no_townships_found" to mapOf(
            AppLanguage.EN to "No townships match your search",
            AppLanguage.MM to "သင်ရှာဖွေသော မြို့နယ်မရှိပါ"
        ),
        "try_spelling" to mapOf(
            AppLanguage.EN to "Try spelling in English (e.g., Bahan, Latha)",
            AppLanguage.MM to "အင်္ဂလိပ်လို စာလုံးပေါင်းပြီး ထပ်မံရှာဖွေပါ (ဥပမာ - Bahan, Latha)"
        ),
        "active_badge" to mapOf(
            AppLanguage.EN to "ACTIVE",
            AppLanguage.MM to "ရွေးချယ်ထား"
        )
    )
}
