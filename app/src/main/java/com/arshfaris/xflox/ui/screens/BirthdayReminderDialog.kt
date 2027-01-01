package com.arshfaris.xflox.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.arshfaris.xflox.notifications.Birthday
import com.arshfaris.xflox.notifications.BirthdayStore

@Composable
fun BirthdayReminderDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    var birthdays by remember { mutableStateOf(BirthdayStore.load(context)) }
    var name by remember { mutableStateOf("") }
    var day by remember { mutableStateOf("") }
    var month by remember { mutableStateOf("") }
    val entry = Birthday(name.trim(), day.toIntOrNull() ?: 0, month.toIntOrNull() ?: 0)
    val number = KeyboardOptions(keyboardType = KeyboardType.Number)

    fun update(list: List<Birthday>) {
        birthdays = list
        BirthdayStore.save(context, list)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        title = { Text("Birthday Reminder") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text("Friend's name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = day,
                        onValueChange = { day = it.filter(Char::isDigit).take(2) },
                        label = { Text("Day") },
                        keyboardOptions = number,
                        singleLine = true,
                        modifier = Modifier.width(90.dp)
                    )
                    OutlinedTextField(
                        value = month,
                        onValueChange = { month = it.filter(Char::isDigit).take(2) },
                        label = { Text("Month") },
                        keyboardOptions = number,
                        singleLine = true,
                        modifier = Modifier.width(100.dp)
                    )
                    TextButton(
                        enabled = entry.isValid,
                        onClick = {
                            update((birthdays + entry).distinct())
                            name = ""
                            day = ""
                            month = ""
                        }
                    ) { Text("Add") }
                }
                birthdays.sortedWith(compareBy({ it.month }, { it.day })).forEach { birthday ->
                    Column {
                        Text("${birthday.name} • ${birthday.day}/${birthday.month}")
                        Row {
                            TextButton(onClick = {
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "\uD83C\uDF82 Happy Birthday ${birthday.name}! \uD83C\uDF89\u2764\uFE0F"
                                    )
                                }
                                context.startActivity(Intent.createChooser(send, "Send wish"))
                            }) { Text("Send wish") }
                            TextButton(onClick = { update(birthdays - birthday) }) { Text("Remove") }
                        }
                    }
                }
            }
        }
    )
}
