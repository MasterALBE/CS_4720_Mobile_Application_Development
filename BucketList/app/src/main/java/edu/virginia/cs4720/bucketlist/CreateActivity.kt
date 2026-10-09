package edu.virginia.cs4720.bucketlist

import android.app.Activity
import android.app.DatePickerDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CreateActivity : ComponentActivity() {

    private lateinit var viewModel: BucketViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel =
            (application as BucketListApplication).bucketViewModel

        setContent {
            MaterialTheme {
                CreateScreen(
                    onSave = { name, dueDate ->
                        val newItem = BucketItem(
                            name = name,
                            dueDate = dueDate,
                            completed = false,
                            completedDate = null
                        )

                        viewModel.addItem(newItem)
                        finish()
                    },
                    onCancel = {
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun CreateScreen(
    onSave: (String, String) -> Unit,
    onCancel: () -> Unit
) {
    var name by remember {
        mutableStateOf("")
    }

    var dueDate by remember {
        mutableStateOf("")
    }

    // Obtain the Android context inside the composable.
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Create Bucket Item",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Item Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(
            onClick = {
                // Safely obtain the Activity.
                val activity = context as? Activity

                if (activity != null) {
                    showDatePicker(activity) { selectedDate ->
                        dueDate = selectedDate
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (dueDate.isBlank()) {
                    "Choose Due Date"
                } else {
                    "Due Date: $dueDate"
                }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = onCancel
            ) {
                Text("Cancel")
            }

            Button(
                onClick = {
                    if (name.isNotBlank() && dueDate.isNotBlank()) {
                        onSave(name.trim(), dueDate)
                    }
                },
                enabled = name.isNotBlank() && dueDate.isNotBlank()
            ) {
                Text("Save")
            }
        }
    }
}

fun showDatePicker(
    activity: Activity,
    onDateSelected: (String) -> Unit
) {
    val calendar = Calendar.getInstance()

    DatePickerDialog(
        activity,
        { _, year, month, day ->
            val selectedDate = String.format(
                Locale.US,
                "%02d/%02d/%04d",
                month + 1,
                day,
                year
            )

            onDateSelected(selectedDate)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).show()
}