
package com.foundry.chemistry

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                FoundryApp()
            }
        }
    }
}

@Composable
fun FoundryApp() {
    var weight by remember { mutableStateOf("315") }

    var cAim by remember { mutableStateOf("3.3") }
    var cResult by remember { mutableStateOf("3.37") }
    var cRecovery by remember { mutableStateOf("85") }

    var siAim by remember { mutableStateOf("1.95") }
    var siResult by remember { mutableStateOf("1.87") }
    var siRecovery by remember { mutableStateOf("65") }

    var mnAim by remember { mutableStateOf("0.8") }
    var mnResult by remember { mutableStateOf("0.58") }
    var mnRecovery by remember { mutableStateOf("60") }

    var msC by remember { mutableStateOf("0.15") }
    var msSi by remember { mutableStateOf("0") }
    var msMn by remember { mutableStateOf("0") }

    val w = weight.toDoubleOrNull() ?: 0.0
    val ca = cAim.toDoubleOrNull() ?: 0.0
    val cr = cResult.toDoubleOrNull() ?: 0.0
    val cRec = cRecovery.toDoubleOrNull() ?: 0.0

    val sa = siAim.toDoubleOrNull() ?: 0.0
    val sr = siResult.toDoubleOrNull() ?: 0.0
    val sRec = siRecovery.toDoubleOrNull() ?: 0.0

    val ma = mnAim.toDoubleOrNull() ?: 0.0
    val mr = mnResult.toDoubleOrNull() ?: 0.0
    val mRec = mnRecovery.toDoubleOrNull() ?: 0.0

    val msCarbon = msC.toDoubleOrNull() ?: 0.0
    val msSilicon = msSi.toDoubleOrNull() ?: 0.0
    val msManganese = msMn.toDoubleOrNull() ?: 0.0

    val msAddition = if (
        w > 0 && cr > ca && ca > msCarbon
    ) {
        w * (cr - ca) / (ca - msCarbon)
    } else 0.0

    val finalWeight = w + msAddition

    val adjustedC = if (finalWeight > 0)
        (w * cr + msAddition * msCarbon) / finalWeight
    else 0.0

    val adjustedSi = if (finalWeight > 0)
        (w * sr + msAddition * msSilicon) / finalWeight
    else 0.0

    val adjustedMn = if (finalWeight > 0)
        (w * mr + msAddition * msManganese) / finalWeight
    else 0.0

    fun addition(aim: Double, current: Double,
                 mass: Double, recovery: Double): Double {
        return if (aim > current && mass > 0 && recovery > 0)
            (aim - current) * mass / (recovery / 100.0)
        else 0.0
    }

    val cAdd = addition(ca, adjustedC, finalWeight, cRec)
    val siAdd = addition(sa, adjustedSi, finalWeight, sRec)
    val mnAdd = addition(ma, adjustedMn, finalWeight, mRec)

    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "FOUNDRY CHEMISTRY",
            style = MaterialTheme.typography.headlineSmall
        )

        Text("Offline charge calculation")

        HorizontalDivider()

        Text("LIQUID METAL", style = MaterialTheme.typography.titleMedium)

        NumberField("Liquid metal weight (kg)", weight) { weight = it }

        Text("CARBON (C)", style = MaterialTheme.typography.titleMedium)

        NumberField("C Aim (%)", cAim) { cAim = it }
        NumberField("C Spectro result (%)", cResult) { cResult = it }
        NumberField("C Recovery (%)", cRecovery) { cRecovery = it }

        Text("SILICON (Si)", style = MaterialTheme.typography.titleMedium)

        NumberField("Si Aim (%)", siAim) { siAim = it }
        NumberField("Si Spectro result (%)", siResult) { siResult = it }
        NumberField("Si Recovery (%)", siRecovery) { siRecovery = it }

        Text("MANGANESE (Mn)", style = MaterialTheme.typography.titleMedium)

        NumberField("Mn Aim (%)", mnAim) { mnAim = it }
        NumberField("Mn Spectro result (%)", mnResult) { mnResult = it }
        NumberField("Mn Recovery (%)", mnRecovery) { mnRecovery = it }

        HorizontalDivider()

        Text("MS CORRECTION", style = MaterialTheme.typography.titleMedium)

        Text(
            "Enter the actual MS chemistry from its material certificate."
        )

        NumberField("MS Carbon (%)", msC) { msC = it }
        NumberField("MS Silicon (%)", msSi) { msSi = it }
        NumberField("MS Manganese (%)", msMn) { msMn = it }

        HorizontalDivider()

        Text("CALCULATION RESULTS", style = MaterialTheme.typography.titleLarge)

        ResultCard("MS addition", msAddition, "kg")

        ResultCard("Weight after MS addition", finalWeight, "kg")

        ResultCard("Carbon addition", cAdd, "kg")

        ResultCard("Silicon addition", siAdd, "kg")

        ResultCard("Manganese addition", mnAdd, "kg")

        Text(
            "Important: After MS addition, take a fresh spectrometer reading. " +
            "The Si and Mn calculations shown here are estimates based on " +
            "the entered MS chemistry. Recalculate using the new reading " +
            "before making additions.",
            style = MaterialTheme.typography.bodySmall
        )

        Text(
            "Check material certificates, recovery values and plant procedures.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun NumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal
        ),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun ResultCard(label: String, value: Double, unit: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.titleMedium)

            val result = if (value > 0.000001)
                String.format(Locale.US, "%.2f %s", value, unit)
            else
                "No addition required"

            Text(result, style = MaterialTheme.typography.headlineSmall)
        }
    }
}
