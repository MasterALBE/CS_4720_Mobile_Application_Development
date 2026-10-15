package edu.virginia.cs4720.bucketlist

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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.util.Calendar

class DetailActivity : ComponentActivity() {

    private lateinit var viewModel: BucketViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel =
            (application as BucketListApplication).bucketViewModel

        val index =
            intent.getIntExtra(
                "ITEM_INDEX",
                -1
            )

        if (index == -1) {
            finish()
            return
        }

        val item =
            viewModel.items[index]

        setContent {

            MaterialTheme {

                DetailScreen(

                    item = item,

                    onSave = { updatedItem ->

                        viewModel.updateItem(
                            index,
                            updatedItem
                        )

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

@androidx.compose.runtime.Composable
fun DetailScreen(
    item: BucketItem,
    onSave: (BucketItem) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current

    var name by remember {
        mutableStateOf(item.name)
    }

    var dueDate by remember {
        mutableStateOf(item.dueDate)
    }

    var completed by remember {
        mutableStateOf(item.completed)
    }

    var completedDate by remember {
        mutableStateOf(item.completedDate)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Edit Bucket Item",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = name,

            onValueChange = {
                name = it
            },

            label = {
                Text("Item Name")
            },

            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {

                showDetailDatePicker(
                    activity = context as android.app.Activity,

                    onDateSelected = {
                        dueDate = it
                    }
                )
            },

            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                "Due Date: $dueDate"
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Checkbox(
                checked = completed,

                onCheckedChange = { checked ->

                    completed = checked

                    completedDate =
                        if (checked) {
                            getToday()
                        } else {
                            null
                        }
                }
            )

            Text("Completed")
        }

        Text(
            text =
                if (completed) {
                    "Completed Date: $completedDate"
                } else {
                    "Completed Date: None"
                }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            Button(
                onClick = onCancel
            ) {
                Text("Cancel")
            }

            Button(
                onClick = {

                    val updatedItem =
                        item.copy(
                            name = name,
                            dueDate = dueDate,
                            completed = completed,
                            completedDate = completedDate
                        )

                    onSave(updatedItem)
                }
            ) {
                Text("Save")
            }
        }
    }
}

fun showDetailDatePicker(
    activity: android.app.Activity,
    onDateSelected: (String) -> Unit
) {

    val calendar = Calendar.getInstance()

    DatePickerDialog(

        activity,

        { _, year, month, day ->

            val selectedDate =
                String.format(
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