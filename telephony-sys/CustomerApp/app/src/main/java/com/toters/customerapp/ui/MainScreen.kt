package com.toters.customerapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.linphone.core.RegistrationState
import org.linphone.core.Call

@Composable
fun MainScreen(viewModel: MainViewModel, modifier: Modifier = Modifier) {
    val registrationState by (viewModel.sipManager?.registrationState?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(RegistrationState.None) })
    val backendHealth by viewModel.backendHealth.collectAsStateWithLifecycle()
    val callTriggerStatus by viewModel.callTriggerStatus.collectAsStateWithLifecycle()
    val retryAfter by viewModel.retryAfter.collectAsStateWithLifecycle()
    val currentCall by (viewModel.sipManager?.currentCall?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(null) })
    val incomingCallerId by (viewModel.sipManager?.incomingCallerId?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(null) })
    val canTriggerCall by viewModel.canTriggerCall.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "Toters Customer Demo",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                val sipStatus = when(registrationState) {
                    RegistrationState.Ok -> "Registered"
                    RegistrationState.Progress -> "Registering..."
                    RegistrationState.Failed -> "Registration Failed"
                    else -> "Not Registered"
                }
                StatusRow(label = "SIP Status:", value = sipStatus, color = getRegistrationColor(registrationState))
                StatusRow(label = "Backend:", value = backendHealth, color = if (backendHealth == "Healthy") Color(0xFF4CAF50) else Color.Red)
            }
        }

        if (currentCall != null) {
            CallActiveUI(
                state = currentCall!!.state,
                callerId = incomingCallerId,
                onAnswer = { viewModel.answer() },
                onHangup = { viewModel.hangup() }
            )
        } else {
            Button(
                onClick = { viewModel.triggerCall() },
                enabled = canTriggerCall,
                modifier = Modifier
                    .size(200.dp)
                    .padding(16.dp),
                shape = MaterialTheme.shapes.extraLarge,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("CALL", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }

            callTriggerStatus?.let {
                Text(text = it, color = MaterialTheme.colorScheme.secondary)
            }
            
            retryAfter?.let {
                Text(text = "Retry in $it seconds", color = Color.Red)
            }
        }
    }
}

@Composable
fun StatusRow(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontWeight = FontWeight.Medium)
        Text(text = value, color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun CallActiveUI(
    state: Call.State,
    callerId: String?,
    onAnswer: () -> Unit,
    onHangup: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "INCOMING CALL", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            callerId?.let {
                Text(text = it, style = MaterialTheme.typography.headlineSmall)
            }
            Text(text = "State: $state")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                if (state == Call.State.IncomingReceived) {
                    Button(onClick = onAnswer, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))) {
                        Text("Answer")
                    }
                }
                Button(onClick = onHangup, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                    Text("Hangup")
                }
            }
        }
    }
}

fun getRegistrationColor(state: RegistrationState): Color {
    return when (state) {
        RegistrationState.Ok -> Color(0xFF4CAF50)
        RegistrationState.Progress -> Color(0xFFFF9800)
        RegistrationState.Failed -> Color.Red
        else -> Color.Gray
    }
}
