package com.waautosender.app

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.waautosender.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var settingsManager: SettingsManager
    private val handler = Handler(Looper.getMainLooper())
    private var isSending = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        settingsManager = SettingsManager(this)
        loadSettings()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        updateAccessibilityStatus()
    }

    private fun loadSettings() {
        binding.etPhoneNumber.setText(settingsManager.phoneNumber)
        binding.etMessage.setText(settingsManager.message)
        binding.etMessageCount.setText(settingsManager.messageCount.toString())
        binding.etDelay.setText(settingsManager.delaySeconds.toString())
    }

    private fun saveSettings() {
        settingsManager.phoneNumber = binding.etPhoneNumber.text.toString().trim()
        settingsManager.message = binding.etMessage.text.toString().trim()
        settingsManager.messageCount = getMessageCount()
        settingsManager.delaySeconds = getDelay()
    }

    private fun getMessageCount(): Int {
        return try {
            binding.etMessageCount.text.toString().trim().toInt()
        } catch (e: NumberFormatException) {
            5
        }
    }

    private fun getDelay(): Int {
        return try {
            binding.etDelay.text.toString().trim().toInt()
        } catch (e: NumberFormatException) {
            3
        }
    }

    private fun setupListeners() {
        binding.btnStart.setOnClickListener { startSending() }
        binding.btnStop.setOnClickListener { stopSending() }
        binding.btnEnableAccessibility.setOnClickListener { openAccessibilitySettings() }
    }

    private fun startSending() {
        val phoneNumber = binding.etPhoneNumber.text.toString().trim()
        val message = binding.etMessage.text.toString().trim()
        val count = getMessageCount()
        val delay = getDelay()

        if (phoneNumber.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_empty_number), Toast.LENGTH_SHORT).show()
            return
        }
        if (message.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_empty_message), Toast.LENGTH_SHORT).show()
            return
        }
        if (count < 1) {
            Toast.makeText(this, getString(R.string.error_invalid_count), Toast.LENGTH_SHORT).show()
            return
        }
        if (delay < 1) {
            Toast.makeText(this, getString(R.string.error_invalid_delay), Toast.LENGTH_SHORT).show()
            return
        }

        if (!isAccessibilityServiceEnabled()) {
            showAccessibilityDialog()
            return
        }

        saveSettings()

        isSending = true
        updateUIForSending(true)

        val formattedNumber = formatPhoneNumber(phoneNumber)

        WAAccessibilityService.startSending(message, count, delay) { current, total, isDone ->
            runOnUiThread {
                updateProgress(current, total, isDone)
            }
        }

        val whatsappIntent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse("https://wa.me/$formattedNumber")
            setPackage("com.whatsapp")
        }

        try {
            startActivity(whatsappIntent)
        } catch (e: Exception) {
            Toast.makeText(this, "WhatsApp tidak ditemukan!", Toast.LENGTH_SHORT).show()
            isSending = false
            updateUIForSending(false)
        }
    }

    private fun stopSending() {
        WAAccessibilityService.stopSending()
        isSending = false
        updateUIForSending(false)

        binding.tvStatus.text = getString(R.string.status_stopped, getMessageCount())
        binding.tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_stopped))
    }

    private fun updateProgress(current: Int, total: Int, isDone: Boolean) {
        binding.progressBar.visibility = android.view.View.VISIBLE
        binding.tvProgress.visibility = android.view.View.VISIBLE
        binding.progressBar.max = total
        binding.progressBar.progress = current
        binding.tvProgress.text = "$current / $total"

        if (isDone) {
            isSending = false
            updateUIForSending(false)
            binding.tvStatus.text = getString(R.string.status_completed, current)
            binding.tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_success))
        } else {
            binding.tvStatus.text = getString(R.string.status_sending, current, total)
            binding.tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_sending))
        }
    }

    private fun updateUIForSending(sending: Boolean) {
        binding.btnStart.isEnabled = !sending
        binding.btnStop.isEnabled = sending
        binding.etPhoneNumber.isEnabled = !sending
        binding.etMessage.isEnabled = !sending
        binding.etMessageCount.isEnabled = !sending
        binding.etDelay.isEnabled = !sending

        if (sending) {
            binding.progressBar.visibility = android.view.View.VISIBLE
            binding.tvProgress.visibility = android.view.View.VISIBLE
            binding.progressBar.progress = 0
            binding.tvStatus.text = "Memulai pengiriman..."
            binding.tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_sending))
        }
    }

    private fun formatPhoneNumber(number: String): String {
        var formatted = number.replace("[^0-9+]".toRegex(), "")
        if (formatted.startsWith("0")) {
            formatted = "62${formatted.substring(1)}"
        }
        if (formatted.startsWith("+")) {
            formatted = formatted.substring(1)
        }
        return formatted
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val am = getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabledServices = am.getEnabledAccessibilityServiceList(
            AccessibilityServiceInfo.FEEDBACK_GENERIC
        )
        return enabledServices.any {
            it.resolveInfo.serviceInfo.packageName == packageName &&
                    it.resolveInfo.serviceInfo.name == WAAccessibilityService::class.java.name
        }
    }

    private fun updateAccessibilityStatus() {
        val isEnabled = isAccessibilityServiceEnabled()
        if (isEnabled) {
            binding.tvAccessibilityStatus.text = "Aktif"
            binding.tvAccessibilityStatus.setTextColor(
                ContextCompat.getColor(this, R.color.status_success)
            )
            binding.cardAccessibility.strokeColor =
                ContextCompat.getColor(this, R.color.status_success)
            binding.cardAccessibility.setCardBackgroundColor(
                ContextCompat.getColor(this, android.R.color.white)
            )
            binding.btnEnableAccessibility.text = "Aktif"
            binding.btnEnableAccessibility.isEnabled = false
        } else {
            binding.tvAccessibilityStatus.text = "Belum diaktifkan"
            binding.tvAccessibilityStatus.setTextColor(
                ContextCompat.getColor(this, R.color.status_stopped)
            )
            binding.cardAccessibility.strokeColor =
                ContextCompat.getColor(this, R.color.status_stopped)
            binding.cardAccessibility.setCardBackgroundColor(0xFFFFF3E0.toInt())
            binding.btnEnableAccessibility.text = "Aktifkan"
            binding.btnEnableAccessibility.isEnabled = true
        }
    }

    private fun showAccessibilityDialog() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.dialog_accessibility_title))
            .setMessage(getString(R.string.dialog_accessibility_message))
            .setPositiveButton(getString(R.string.btn_open_settings)) { _, _ ->
                openAccessibilitySettings()
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }

    private fun openAccessibilitySettings() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        startActivity(intent)
    }
}
