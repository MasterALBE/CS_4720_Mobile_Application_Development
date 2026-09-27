package edu.virginia.cs4720.bucketlist

import android.app.DatePickerDialog
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import edu.virginia.cs4720.bucketlist.ui.theme.BucketListTheme
import java.util.Calendar

class DetailActivity : ComponentActivity() {

    private lateinit var viewModel: DetailViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        /*
         * Get the ID passed from MainActivity.
         */
        val itemId =
            intent.getIntExtra("ITEM_ID", -1)

        viewModel =
            ViewModelProvider(this)[DetailViewModel::class.java]

        viewModel.loadItem(itemId)

        setContent {

            BucketListTheme {

                val item = viewModel.item

                if (item != null) {

                    DetailScreen(
                        item = item,

                        onNameChanged = { name ->
                            viewModel.updateName(name)
                        },

                        onDateChanged = { date ->
                            viewModel.updateDueDate(date)
                        },

                        onToggle = {
                            viewModel.toggleCompletion()
                        },

                        onSave = {
                            viewModel.save()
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
}

@Composable
fun DetailScreen(
    item: BucketItem,
    onNameChanged: (String) -> Unit,
    onDateChanged: (String) -> Unit,
    onToggle: () -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Bucket List Detail",
            style = MaterialTheme.typography.headlineMedium
        )

        /*
         * Name
         */
        OutlinedTextField(
            value = item.name,

            onValueChange = {
                onNameChanged(it)
            },

            modifier = Modifier.fillMaxWidth(),

            label = {
                Text("Item name")
            }
        )

        /*
         * Due date
         */
        Button(
            onClick = {

                val calendar =
                    Calendar.getInstance()

                DatePickerDialog(
                    context,

                    { _, year, month, day ->

                        val selectedDate =
                            "%04d-%02d-%02d".format(
                                year,
                                month + 1,
                                day
                            )

                        onDateChanged(selectedDate)
                    },

                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)

                ).show()
            }
        ) {

            Text(
                text = "Due: ${item.dueDate}"
            )
        }

        /*
         * Completion checkbox
         */
        Row(
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Checkbox(
                checked = item.completed,

                onCheckedChange = {
                    onToggle()
                }
            )

            Text(
                text = "Completed"
            )
        }

        /*
         * Completed date is DISPLAY ONLY.
         *
         * The user cannot directly edit it.
         */
        if (item.completed) {

            Text(
                text =
                    "Completed date: ${item.completedDate}",

                style =
                    MaterialTheme.typography.bodyLarge
            )
        } else {

            Text(
                text = "Completed date: None",

                style =
                    MaterialTheme.typography.bodyLarge
            )
        }

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        /*
         * Cancel / Save
         */
        Row(
            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Button(
                onClick = onCancel
            ) {

                Text("Cancel")
            }

            Button(
                onClick = onSave
            ) {

                Text("Save")
            }
        }
    }
}