package com.vision2027.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun OnboardingScreen(vm: MainViewModel) {
    var opening by remember { mutableStateOf("") }
    var reserve by remember { mutableStateOf("") }
    var applySeed by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Welcome to Vision 2027", style = MaterialTheme.typography.headlineSmall)
        Text(
            "This app works offline. Everything stays on this device.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(8.dp))
        Text("Example data", style = MaterialTheme.typography.titleMedium)
        Text(
            "The bundled seed is FICTIONAL (Salary 60,000, Side work 45,000, a few bills and goals). " +
            "Edit numbers and add your own after onboarding. Do not use this seed as your real budget until you edit it.",
            style = MaterialTheme.typography.bodySmall
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Start with fictional seed")
            Switch(checked = applySeed, onCheckedChange = { applySeed = it })
        }
        OutlinedTextField(
            value = opening, onValueChange = { opening = it },
            label = { Text("Opening cash (KES) — leave blank if unknown") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = reserve, onValueChange = { reserve = it },
            label = { Text("Minimum cash reserve (KES) — leave blank if unknown") },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            "If opening cash or reserve are blank, the forecast will be marked provisional.",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                val o = opening.toLongOrNull()?.times(100)
                val r = reserve.toLongOrNull()?.times(100)
                vm.completeOnboarding(applySeed, o, r)
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Continue") }
    }
}