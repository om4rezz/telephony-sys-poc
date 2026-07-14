package com.toters.customerapp.sip

import android.content.Context
import org.linphone.core.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SipManager(private val context: Context) {
    private val factory = Factory.instance()
    private val core: Core

    private val _registrationState = MutableStateFlow(RegistrationState.None)
    val registrationState: StateFlow<RegistrationState> = _registrationState

    private val _currentCall = MutableStateFlow<Call?>(null)
    val currentCall: StateFlow<Call?> = _currentCall

    private val _incomingCallerId = MutableStateFlow<String?>(null)
    val incomingCallerId: StateFlow<String?> = _incomingCallerId

    private val coreListener = object : CoreListenerStub() {
        override fun onAccountRegistrationStateChanged(
            core: Core,
            account: Account,
            state: RegistrationState,
            message: String
        ) {
            android.util.Log.d("SipManager", "Registration state changed: $state, $message")
            _registrationState.value = state
        }

        override fun onCallStateChanged(
            core: Core,
            call: Call,
            state: Call.State,
            message: String
        ) {
            android.util.Log.d("SipManager", "Call state changed: $state, $message")
            _currentCall.value = if (state == Call.State.End || state == Call.State.Released || state == Call.State.Error) {
                null
            } else {
                call
            }

            if (state == Call.State.IncomingReceived) {
                _incomingCallerId.value = call.remoteAddress.asStringUriOnly()
            } else if (state == Call.State.Released) {
                _incomingCallerId.value = null
            }
        }
    }

    private val iterateHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private val iterateRunnable = object : Runnable {
        override fun run() {
            core.iterate()
            iterateHandler.postDelayed(this, 20)
        }
    }

    init {
        core = factory.createCore(null, null, context)
        factory.setDebugMode(true, "SipManager")   // add this
        core.addListener(coreListener)
        try {
            core.isAutoIterateEnabled = true
        } catch (e: Exception) {
            android.util.Log.w("SipManager", "isAutoIterateEnabled not supported, using manual loop")
        }
        core.start()
        iterateHandler.post(iterateRunnable)
    }

    fun register() {
        val authInfo = factory.createAuthInfo(
            "customer-demo",
            null,
            "lavCNZ36kCCrhPyxLeVM",
            null,
            null,
            "63.177.37.244",
            "MD5"          // <-- was "sip", must be the digest algorithm
        )
        
        val accountParams = core.createAccountParams()
        val identity = factory.createAddress("sip:customer-demo@63.177.37.244")
        accountParams.identityAddress = identity
        
        val serverAddr = factory.createAddress("sip:63.177.37.244:5060;transport=udp")
        accountParams.serverAddress = serverAddr
        accountParams.isRegisterEnabled = true
        accountParams.expires = 600

        val account = core.createAccount(accountParams)
        core.addAuthInfo(authInfo)
        core.addAccount(account)
        core.defaultAccount = account
    }

    fun answerCall() {
        _currentCall.value?.accept()
    }

    fun hangupCall() {
        _currentCall.value?.terminate()
    }

    fun destroy() {
        iterateHandler.removeCallbacks(iterateRunnable)
        core.stop()
        core.removeListener(coreListener)
    }

    fun iterate() {
        core.iterate()
    }
}
