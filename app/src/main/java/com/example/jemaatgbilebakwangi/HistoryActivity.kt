package com.example.jemaatgbilebakwangi

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class HistoryActivity : ComponentActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        dbHelper = DatabaseHelper(this)

        val data = dbHelper.getAllKehadiran()

        setContent {
            MaterialTheme {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp)
                ) {
                    items(data) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                        ) {
                            Text(
                                text = item,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            }
        }
        setContent {

            var tanggal by remember { mutableStateOf("") }
            var data by remember { mutableStateOf(listOf<Triple<String,String,String>>()) }

            Column(modifier = Modifier.padding(16.dp)) {

                OutlinedTextField(
                    value = tanggal,
                    onValueChange = { tanggal = it },
                    label = { Text("Tanggal (yyyy-MM-dd)") }
                )

                Button(onClick = {
                    data = dbHelper.getKehadiranByTanggal(tanggal)
                }) {
                    Text("FILTER")
                }

                Button(onClick = {
                    if (data.isNotEmpty()) {
                        val path = ExcelHelper.exportToExcel(this@HistoryActivity, data)
                        Toast.makeText(this@HistoryActivity, "Export ke: $path", Toast.LENGTH_LONG).show()
                    }
                }) {
                    Text("EXPORT EXCEL")
                }

                LazyColumn {
                    items(data) { item ->
                        Text("${item.first} | ${item.second} | ${item.third}")
                    }
                }
            }
        }
    }
}