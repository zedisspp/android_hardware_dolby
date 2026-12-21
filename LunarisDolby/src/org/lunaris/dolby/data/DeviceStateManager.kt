/*
 * Copyright (C) 2026 tranQuila-Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lunaris.dolby.data

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioDeviceInfo

import org.lunaris.dolby.DolbyConstants
import org.lunaris.dolby.domain.models.BandGain
import org.lunaris.dolby.domain.models.BandMode

class DeviceStateManager(private val context: Context) {

    fun deviceKey(device: AudioDeviceInfo): String {
        return when (device.type) {
            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
            AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
            AudioDeviceInfo.TYPE_BLE_HEADSET,
            AudioDeviceInfo.TYPE_BLE_SPEAKER,
            AudioDeviceInfo.TYPE_BLE_BROADCAST -> {
                val addr = device.address?.takeIf { it.isNotBlank() } ?: "unknown"
                "bt_${addr.replace(":", "_")}"
            }
            AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
            AudioDeviceInfo.TYPE_WIRED_HEADSET -> "wired_headphones"
            AudioDeviceInfo.TYPE_USB_HEADSET,
            AudioDeviceInfo.TYPE_USB_DEVICE -> "usb_dac"
            AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "builtin_speaker"
            else -> "device_type_${device.type}"
        }
    }

    fun deviceDisplayName(device: AudioDeviceInfo): String {
        val productName = device.productName?.toString()?.takeIf { it.isNotBlank() }
        return when (device.type) {
            AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "Phone Speaker"
            AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
            AudioDeviceInfo.TYPE_WIRED_HEADSET -> productName ?: "Wired Headphones"
            AudioDeviceInfo.TYPE_USB_HEADSET,
            AudioDeviceInfo.TYPE_USB_DEVICE -> productName ?: "USB Audio"
            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
            AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
            AudioDeviceInfo.TYPE_BLE_HEADSET,
            AudioDeviceInfo.TYPE_BLE_SPEAKER,
            AudioDeviceInfo.TYPE_BLE_BROADCAST -> productName ?: "Bluetooth Device"
            else -> productName ?: "Audio Device"
        }
    }

    fun saveSnapshot(deviceKey: String, repository: DolbyRepository) {
        val profile = repository.getCurrentProfile()
        val prefs = getDevicePrefs(deviceKey)
        val editor = prefs.edit().clear()
        val profiles = repository.getProfileIds()

        editor.putInt(KEY_VERSION, SNAPSHOT_VERSION)
        editor.putBoolean(KEY_DOLBY_ENABLED, repository.getDolbyEnabled())
        editor.putInt(KEY_PROFILE, profile)
        editor.putString(KEY_PROFILES, profiles.joinToString(","))

        profiles.forEach { p ->
            editor.putInt(profileKey(p, KEY_IEQ), repository.getIeqPreset(p))
            editor.putBoolean(profileKey(p, KEY_HP_VIRT), repository.getHeadphoneVirtualizerEnabled(p))
            editor.putBoolean(profileKey(p, KEY_SPK_VIRT), repository.getSpeakerVirtualizerEnabled(p))
            editor.putBoolean(profileKey(p, KEY_DIALOGUE), repository.getDialogueEnhancerEnabled(p))
            editor.putInt(profileKey(p, KEY_DIALOGUE_AMT), repository.getDialogueEnhancerAmount(p))
            editor.putBoolean(profileKey(p, KEY_BASS_ENABLED), repository.getBassEnhancerEnabled(p))
            editor.putInt(profileKey(p, KEY_BASS_LEVEL), repository.getBassLevel(p))
            editor.putInt(profileKey(p, KEY_BASS_CURVE), repository.getBassCurve(p))
            editor.putBoolean(profileKey(p, KEY_TREBLE_ENABLED), repository.getTrebleEnhancerEnabled(p))
            editor.putInt(profileKey(p, KEY_TREBLE_LEVEL), repository.getTrebleLevel(p))
            editor.putBoolean(profileKey(p, KEY_MID_ENABLED), repository.getMidEnhancerEnabled(p))
            editor.putInt(profileKey(p, KEY_MID_LEVEL), repository.getMidLevel(p))

            if (repository.volumeLevelerSupported) {
                editor.putBoolean(profileKey(p, KEY_VOLUME), repository.getVolumeLevelerEnabled(p))
            }
            if (repository.stereoWideningSupported) {
                editor.putInt(profileKey(p, KEY_STEREO), repository.getStereoWideningAmount(p))
            }

            val gains = repository.getEqualizerGains(p, BandMode.TWENTY_BAND)
            editor.putInt(profileKey(p, KEY_EQ_BAND_COUNT), gains.size)
            editor.putString(profileKey(p, KEY_EQ_GAINS), gains.joinToString(",") { it.gain.toString() })
        }

        editor.apply()
        DolbyConstants.dlog(TAG,
            "Snapshot saved for device=$deviceKey profile=$profile profiles=${profiles.size} v=$SNAPSHOT_VERSION")
    }

    fun restoreSnapshot(deviceKey: String, repository: DolbyRepository): Boolean {
        val prefs = getDevicePrefs(deviceKey)

        if (!prefs.contains(KEY_VERSION)) {
            DolbyConstants.dlog(TAG, "No snapshot for device=$deviceKey")
            return false
        }

        val storedVersion = prefs.getInt(KEY_VERSION, -1)
        if (storedVersion != SNAPSHOT_VERSION) {
            DolbyConstants.dlog(TAG,
                "Snapshot version mismatch for $deviceKey: stored=$storedVersion current=$SNAPSHOT_VERSION — discarding")
            clearSnapshot(deviceKey)
            return false
        }

        return try {
            val enabled = prefs.getBoolean(KEY_DOLBY_ENABLED, true)
            val profile = prefs.getInt(KEY_PROFILE, 0)
            val profiles = prefs.getString(KEY_PROFILES, null)
                ?.split(",")
                ?.mapNotNull { it.toIntOrNull() }
                ?.takeIf { it.isNotEmpty() }
                ?: repository.getProfileIds()

            profiles.forEach { p ->
                repository.setIeqPreset(p, prefs.getInt(profileKey(p, KEY_IEQ), 0))
                repository.setHeadphoneVirtualizerEnabled(p, prefs.getBoolean(profileKey(p, KEY_HP_VIRT), false))
                repository.setSpeakerVirtualizerEnabled(p, prefs.getBoolean(profileKey(p, KEY_SPK_VIRT), false))
                repository.setDialogueEnhancerEnabled(p, prefs.getBoolean(profileKey(p, KEY_DIALOGUE), false))
                repository.setDialogueEnhancerAmount(p, prefs.getInt(profileKey(p, KEY_DIALOGUE_AMT), 6))
                repository.setBassCurve(p, prefs.getInt(profileKey(p, KEY_BASS_CURVE), 0))
                repository.setBassLevel(p, prefs.getInt(profileKey(p, KEY_BASS_LEVEL), 0))
                repository.setBassEnhancerEnabled(p, prefs.getBoolean(profileKey(p, KEY_BASS_ENABLED), false))
                repository.setTrebleLevel(p, prefs.getInt(profileKey(p, KEY_TREBLE_LEVEL), 0))
                repository.setTrebleEnhancerEnabled(p, prefs.getBoolean(profileKey(p, KEY_TREBLE_ENABLED), false))
                repository.setMidLevel(p, prefs.getInt(profileKey(p, KEY_MID_LEVEL), 0))
                repository.setMidEnhancerEnabled(p, prefs.getBoolean(profileKey(p, KEY_MID_ENABLED), false))

                if (repository.volumeLevelerSupported) {
                    repository.setVolumeLevelerEnabled(p, prefs.getBoolean(profileKey(p, KEY_VOLUME), false))
                }
                if (repository.stereoWideningSupported) {
                    repository.setStereoWideningAmount(p, prefs.getInt(profileKey(p, KEY_STEREO), 32))
                }

                val storedBandCount = prefs.getInt(profileKey(p, KEY_EQ_BAND_COUNT), -1)
                val gainsStr = prefs.getString(profileKey(p, KEY_EQ_GAINS), null)
                if (gainsStr != null && storedBandCount > 0) {
                    val gains = gainsStr.split(",").mapNotNull { it.toIntOrNull() }
                    if (gains.size == storedBandCount) {
                        val bandGains = gains.mapIndexed { i, g ->
                            BandGain(
                                frequency = DolbyRepository.BAND_FREQUENCIES_20.getOrElse(i) { i },
                                gain = g
                            )
                        }
                        repository.setEqualizerGains(p, bandGains, BandMode.TWENTY_BAND)
                    } else {
                        DolbyConstants.dlog(TAG,
                            "EQ band count mismatch for $deviceKey profile=$p: stored=$storedBandCount actual=${gains.size} — skipping EQ restore")
                    }
                }
            }

            repository.setDolbyEnabled(enabled)
            repository.setCurrentProfile(profile)

            DolbyConstants.dlog(TAG,
                "Snapshot restored for device=$deviceKey profile=$profile profiles=${profiles.size} v=$storedVersion")
            true
        } catch (e: Exception) {
            DolbyConstants.dlog(TAG,
                "Failed to restore snapshot for $deviceKey: ${e.message} — discarding")
            clearSnapshot(deviceKey)
            false
        }
    }

    fun hasSnapshot(deviceKey: String): Boolean {
        val prefs = getDevicePrefs(deviceKey)
        return prefs.contains(KEY_VERSION) &&
                prefs.getInt(KEY_VERSION, -1) == SNAPSHOT_VERSION
    }

    fun clearSnapshot(deviceKey: String) {
        getDevicePrefs(deviceKey).edit().clear().apply()
        DolbyConstants.dlog(TAG, "Snapshot cleared for device=$deviceKey")
    }

    fun getAllDeviceKeys(): List<String> {
        val dir = context.filesDir.parentFile?.let {
            java.io.File(it, "shared_prefs")
        } ?: return emptyList()
        return dir.listFiles()
            ?.filter { it.name.startsWith("device_state_") }
            ?.map { it.name.removePrefix("device_state_").removeSuffix(".xml") }
            ?: emptyList()
    }

    fun clearAllSnapshots(): Int {
        val keys = getAllDeviceKeys()
        keys.forEach { clearSnapshot(it) }
        return keys.size
    }

    private fun getDevicePrefs(deviceKey: String): SharedPreferences =
        context.getSharedPreferences("device_state_$deviceKey", Context.MODE_PRIVATE)

    private fun profileKey(profile: Int, key: String): String = "p${profile}_$key"

    companion object {
        private const val TAG = "DeviceStateManager"

        const val SNAPSHOT_VERSION = 2

        private const val KEY_VERSION = "snapshot_version"
        private const val KEY_DOLBY_ENABLED = "enabled"
        private const val KEY_PROFILE = "profile"
        private const val KEY_PROFILES = "profiles"
        private const val KEY_IEQ = "ieq"
        private const val KEY_HP_VIRT = "hp_virt"
        private const val KEY_SPK_VIRT = "spk_virt"
        private const val KEY_DIALOGUE = "dialogue"
        private const val KEY_DIALOGUE_AMT  = "dialogue_amt"
        private const val KEY_BASS_ENABLED = "bass_enabled"
        private const val KEY_BASS_LEVEL = "bass_level"
        private const val KEY_BASS_CURVE = "bass_curve"
        private const val KEY_TREBLE_ENABLED = "treble_enabled"
        private const val KEY_TREBLE_LEVEL = "treble_level"
        private const val KEY_MID_ENABLED = "mid_enabled"
        private const val KEY_MID_LEVEL = "mid_level"
        private const val KEY_VOLUME = "volume"
        private const val KEY_STEREO = "stereo"
        private const val KEY_EQ_BAND_COUNT = "eq_band_count"
        private const val KEY_EQ_GAINS = "eq_gains"
    }
}
