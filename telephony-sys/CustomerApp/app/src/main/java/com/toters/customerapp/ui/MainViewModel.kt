package com.toters.customerapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.toters.customerapp.api.MaskedCallRequest
import com.toters.customerapp.api.RetrofitClient
import com.toters.customerapp.sip.SipManager
import com.toters.customerapp.sip.SipService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.linphone.core.RegistrationState
import org.linphone.core.Call

class MainViewModel : ViewModel() {
    private val backendService = RetrofitClient.instance
    
    val sipManager: SipManager?
        get() = SipService.sipManager

    private val _backendHealth = MutableStateFlow("Unknown")
    val backendHealth: StateFlow<String> = _backendHealth

    private val _callTriggerStatus = MutableStateFlow<String?>(null)
    val callTriggerStatus: StateFlow<String?> = _callTriggerStatus

    private val _retryAfter = MutableStateFlow<Int?>(null)
    val retryAfter: StateFlow<Int?> = _retryAfter

    private val _canTriggerCall = MutableStateFlow(true)
    val canTriggerCall: StateFlow<Boolean> = _canTriggerCall

    init {
        startHealthCheck()
    }

    private fun startHealthCheck() {
        viewModelScope.launch {
            while (true) {
                try {
                    val response = backendService.checkHealth()
                    _backendHealth.value = if (response.isSuccessful) "Healthy" else "Unhealthy (${response.code()})"
                } catch (e: Exception) {
                    _backendHealth.value = "Down: ${e.message}"
                }
                delay(5000)
            }
        }
    }

    fun triggerCall() {
        if (!_canTriggerCall.value) return

        viewModelScope.launch {
            _canTriggerCall.value = false          // <-- add: block re-entry immediately
            _callTriggerStatus.value = "Triggering..."
            try {
                val request = MaskedCallRequest(
                    customerEndpoint = "PJSIP/customer-demo",
                    counterpartEndpoint = "PJSIP/shopper-demo"
                )
                val response = backendService.triggerMaskedCall(request)
                if (response.isSuccessful) {
                    _callTriggerStatus.value = "Success! Expecting call..."
                    _canTriggerCall.value = true    // <-- add: re-enable on success
                } else if (response.code() == 503) {
                    val retry = response.headers()["Retry-After"]?.toIntOrNull() ?: 60
                    startRetryCountdown(retry)       // this already re-enables when done
                    _callTriggerStatus.value = "Try again shortly. DID pool exhausted."
                } else {
                    _callTriggerStatus.value = "Failed: ${response.code()}"
                    _canTriggerCall.value = true    // <-- add: re-enable on other failures
                }
            } catch (e: Exception) {
                _callTriggerStatus.value = "Error: ${e.message}"
                _canTriggerCall.value = true         // <-- add: re-enable on exception
            }
        }
    }

    private fun startRetryCountdown(seconds: Int) {
        viewModelScope.launch {
            _canTriggerCall.value = false
            _retryAfter.value = seconds
            for (i in seconds downTo 1) {
                _retryAfter.value = i
                delay(1000)
            }
            _retryAfter.value = null
            _canTriggerCall.value = true
        }
    }

    fun answer() {
        sipManager?.answerCall()
    }

    fun hangup() {
        sipManager?.hangupCall()
    }
}
