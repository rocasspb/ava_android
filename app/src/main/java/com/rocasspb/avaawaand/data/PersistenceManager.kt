package com.rocasspb.avaawaand.data

import android.content.Context
import com.rocasspb.avaawaand.utils.AvalancheConfig
import java.io.File
import androidx.core.content.edit

class PersistenceManager(context: Context) {
    private val json = AvalancheConfig.json
    private val regionsFile = File(context.filesDir, "regions.json")
    private val filesDir = context.filesDir
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun isDisclaimerAccepted(): Boolean {
        return prefs.getBoolean("disclaimer_accepted", false)
    }

    fun setDisclaimerAccepted(accepted: Boolean) {
        prefs.edit { putBoolean("disclaimer_accepted", accepted) }
    }

    fun saveRegions(response: RegionResponse) {
        try {
            regionsFile.writeText(json.encodeToString(response))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getRegions(): RegionResponse? {
        return try {
            if (regionsFile.exists()) {
                json.decodeFromString<RegionResponse>(regionsFile.readText())
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    /** One cache file per language, so cached text is never shown in the wrong language. */
    private fun avalancheFile(language: String) = File(filesDir, "avalanche_$language.json")

    fun saveAvalancheData(language: String, response: AvalancheResponse) {
        try {
            avalancheFile(language).writeText(json.encodeToString(response))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getAvalancheData(language: String): AvalancheResponse? {
        return try {
            val file = avalancheFile(language)
            if (file.exists()) {
                json.decodeFromString<AvalancheResponse>(file.readText())
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }
}
