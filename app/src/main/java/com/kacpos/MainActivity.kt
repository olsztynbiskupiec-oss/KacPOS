
package com.kacpos

import android.app.Activity
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.IsoDep
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class MainActivity : ComponentActivity(), NfcAdapter.ReaderCallback {

    private var nfcAdapter: NfcAdapter? = null
    private var waitingForCard = false

    private var message by mutableStateOf("Gotowy do pracy")
    private var amount by mutableStateOf("0.00")
    private var cardDetected by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        nfcAdapter = NfcAdapter.getDefaultAdapter(this)

        setContent {
            KacPOSScreen()
        }
    }

    @Composable
    fun KacPOSScreen() {
        var price by remember { mutableStateOf("") }

        val dark = Color(0xFF101722)
        val green = Color(0xFF26D69A)

        MaterialTheme {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(dark)
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(30.dp))

                Text(
                    "KacPOS",
                    color = Color.White,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black
                )

                Text(
                    "PAYMENT TERMINAL SIMULATOR",
                    color = green,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(55.dp))

                Text("KWOTA DO ZAPŁATY", color = Color.Gray)

                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Kwota (PLN)") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = green,
                        unfocusedBorderColor = Color.Gray
                    )
                )

                Spacer(modifier = Modifier.height(30.dp))

                Button(
                    onClick = {
                        val value = price.replace(",", ".").toDoubleOrNull()

                        if (value == null || value <= 0) {
                            message = "Wpisz prawidłową kwotę"
                        } else if (nfcAdapter == null) {
                            message = "Ten telefon nie obsługuje NFC"
                        } else if (nfcAdapter?.isEnabled != true) {
                            message = "Włącz NFC w ustawieniach telefonu"
                        } else {
                            amount = String.format(Locale.US, "%.2f", value)
                            message = "PRZYŁÓŻ KARTĘ DO TYŁU TELEFONU"
                            waitingForCard = true
                            cardDetected = false
                            enableReader()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(65.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = green
                    ),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Text(
                        "PRZYJMIJ PŁATNOŚĆ",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))

                Text(
                    message,
                    color = if (cardDetected) green else Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(15.dp))

                Text(
                    if (waitingForCard) "Kwota: $amount zł" else "Terminal gotowy",
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    "KacPOS DEMO • NFC",
                    color = Color.Gray,
                    fontSize = 11.sp
                )
            }
        }
    }

    private fun enableReader() {
        nfcAdapter?.enableReaderMode(
            this,
            this,
            NfcAdapter.FLAG_READER_NFC_A or
                NfcAdapter.FLAG_READER_NFC_B or
                NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK,
            null
        )
    }

    override fun onTagDiscovered(tag: Tag) {
        if (!waitingForCard) return

        waitingForCard = false
        nfcAdapter?.disableReaderMode(this)

        val hasIsoDep = IsoDep.get(tag) != null

        runOnUiThread {
            cardDetected = true
            message = if (hasIsoDep) {
                "KARTA NFC WYKRYTA – DEMO"
            } else {
                "TAG NFC WYKRYTY – DEMO"
            }
        }
    }

    override fun onPause() {
        super.onPause()
        nfcAdapter?.disableReaderMode(this)
    }

    override fun onResume() {
        super.onResume()
        if (waitingForCard) enableReader()
    }
}
