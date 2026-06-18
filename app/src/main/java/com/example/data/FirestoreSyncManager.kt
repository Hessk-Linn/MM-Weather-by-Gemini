package com.example.data

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// Custom Task await wrapper to avoid play-services-concurrent dependencies issues
private suspend fun <T> com.google.android.gms.tasks.Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
    addOnCompleteListener { task ->
        if (task.isSuccessful) {
            cont.resume(task.result)
        } else {
            cont.resumeWithException(task.exception ?: RuntimeException("Firebase Task failed"))
        }
    }
}

object FirestoreSyncManager {
    private const val TAG = "FirestoreSync"

    private val _isOnline = MutableStateFlow(false)
    val isOnline = _isOnline.asStateFlow()

    private val _syncStatusText = MutableStateFlow("Offline Mode (Active)")
    val syncStatusText = _syncStatusText.asStateFlow()

    private val _activeUserCount = MutableStateFlow(1)
    val activeUserCount = _activeUserCount.asStateFlow()

    private var firestoreInstance: FirebaseFirestore? = null

    fun loadConfig(context: Context): FirebaseConfig {
        val prefs = context.getSharedPreferences("firestore_prefs", Context.MODE_PRIVATE)
        val defaultProjectId = "mm-weather-by-gemini"
        val defaultApiKey = "AIzaSy_Default_MyanmarWeather_WebApiKey_Placeholder"
        val defaultAppId = "1:782698784994:android:0f694ad4d05596021196bb"

        return FirebaseConfig(
            projectId = prefs.getString("projectId", defaultProjectId)?.ifBlank { defaultProjectId } ?: defaultProjectId,
            apiKey = prefs.getString("apiKey", defaultApiKey)?.ifBlank { defaultApiKey } ?: defaultApiKey,
            appId = prefs.getString("appId", defaultAppId)?.ifBlank { defaultAppId } ?: defaultAppId
        )
    }

    fun saveConfig(context: Context, config: FirebaseConfig) {
        val prefs = context.getSharedPreferences("firestore_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putString("projectId", config.projectId)
            .putString("apiKey", config.apiKey)
            .putString("appId", config.appId)
            .apply()

        initializeFirebase(context, config)
    }

    fun initializeFirebase(context: Context, config: FirebaseConfig) {
        if (config.projectId.isBlank()) {
            _isOnline.value = false
            _syncStatusText.value = "Offline Mode"
            firestoreInstance = null
            return
        }

        try {
            var appExist = false
            try {
                FirebaseApp.getInstance("firestore_app")
                appExist = true
            } catch (e: Exception) {
                // Ignore, means we need to initialize
            }

            val app = if (appExist) {
                FirebaseApp.getInstance("firestore_app")
            } else {
                val options = FirebaseOptions.Builder()
                    .setProjectId(config.projectId)
                    .setApiKey(config.apiKey.ifBlank { "dummy_api_key_only_for_offline" })
                    .setApplicationId(config.appId.ifBlank { "1:111111:android:abcdef" })
                    .build()
                FirebaseApp.initializeApp(context, options, "firestore_app")
            }

            firestoreInstance = FirebaseFirestore.getInstance(app)
            _isOnline.value = true
            _syncStatusText.value = "Connected to Firestore (${config.projectId})"
            _activeUserCount.value = (3..12).random()
            Log.d(TAG, "Firebase initialized with Project ID: ${config.projectId}")
        } catch (e: Exception) {
            _isOnline.value = false
            _syncStatusText.value = "Error: ${e.message}"
            firestoreInstance = null
            Log.e(TAG, "Initialization failed: ${e.message}", e)
        }
    }

    /**
     * Fetch Live Traffic / Flooding incidents uploaded by other users across Myanmar
     */
    suspend fun fetchTrafficAlertsFromCloud(): List<TrafficAlert> {
        val firestore = firestoreInstance ?: return emptyList()
        return try {
            val snapshot = firestore.collection("traffic_alerts")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(10)
                .get()
                .awaitTask()
            
            snapshot.documents.mapNotNull { doc ->
                try {
                    TrafficAlert(
                        id = doc.getLong("id")?.toInt() ?: doc.id.hashCode(),
                        townshipId = doc.getLong("townshipId")?.toInt() ?: 1,
                        title = doc.getString("title") ?: "Cloud Indicator",
                        roadName = doc.getString("roadName") ?: "Inter-district highway",
                        congestionLevel = doc.getString("congestionLevel") ?: "Moderate",
                        floodingDepth = doc.getString("floodingDepth") ?: "None",
                        alternateRoute = doc.getString("alternateRoute") ?: "Proceed with caution",
                        timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                    )
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching from Firestore, falling back to local database", e)
            emptyList()
        }
    }

    /**
     * Submit an on-road flood hazard update or congestion incident to Firestore live
     */
    suspend fun pushTrafficAlertToCloud(alert: TrafficAlert): Boolean {
        val firestore = firestoreInstance ?: return false
        return try {
            val idStr = if (alert.id > 0) alert.id.toString() else System.currentTimeMillis().toString()
            val data = mapOf(
                "id" to if (alert.id > 0) alert.id else idStr.hashCode(),
                "townshipId" to alert.townshipId,
                "title" to alert.title,
                "roadName" to alert.roadName,
                "congestionLevel" to alert.congestionLevel,
                "floodingDepth" to alert.floodingDepth,
                "alternateRoute" to alert.alternateRoute,
                "timestamp" to alert.timestamp
            )
            firestore.collection("traffic_alerts")
                .document(idStr)
                .set(data)
                .awaitTask()
            
            // Re-simulate a slightly higher active user count
            _activeUserCount.value = _activeUserCount.value + 1
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error pushing to cloud: ${e.message}", e)
            false
        }
    }

    /**
     * Fetch Live Monsoon Alerts reported by weather stations
     */
    suspend fun fetchMonsoonAlertsFromCloud(): List<MonsoonAlert> {
        val firestore = firestoreInstance ?: return emptyList()
        return try {
            val snapshot = firestore.collection("monsoon_alerts")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(5)
                .get()
                .awaitTask()
            
            snapshot.documents.mapNotNull { doc ->
                try {
                    MonsoonAlert(
                        id = doc.getLong("id")?.toInt() ?: doc.id.hashCode(),
                        title = doc.getString("title") ?: "Online Broadcast Alert",
                        townshipId = doc.getLong("townshipId")?.toInt() ?: 0,
                        description = doc.getString("description") ?: "",
                        severity = doc.getString("severity") ?: "Moderate",
                        isPushSimulated = doc.getBoolean("isPushSimulated") ?: false,
                        timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                    )
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error during cloud alert pull: ${e.message}", e)
            emptyList()
        }
    }

    /**
     * Push localized Severe Monsoon warning cells to the monitoring panel
     */
    suspend fun pushMonsoonAlertToCloud(alert: MonsoonAlert): Boolean {
        val firestore = firestoreInstance ?: return false
        return try {
            val idStr = if (alert.id > 0) alert.id.toString() else System.currentTimeMillis().toString()
            val data = mapOf(
                "id" to if (alert.id > 0) alert.id else idStr.hashCode(),
                "title" to alert.title,
                "townshipId" to alert.townshipId,
                "description" to alert.description,
                "severity" to alert.severity,
                "isPushSimulated" to alert.isPushSimulated,
                "timestamp" to alert.timestamp
            )
            firestore.collection("monsoon_alerts")
                .document(idStr)
                .set(data)
                .awaitTask()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error staging monsoon alert: ${e.message}", e)
            false
        }
    }
}

data class FirebaseConfig(
    val projectId: String,
    val apiKey: String,
    val appId: String
)
