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
import androidx.lifecycle.ViewModelProvider
import edu.virginia.cs4720.bucketlist.ui.theme.BucketListTheme
import java.util.Calendar

class CreateActivity : ComponentActivity() {

    private lateinit var viewModel: CreateViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel =
            ViewModelProvider(this)[CreateViewModel::class.java]

        setContent {

            BucketListTheme {

                CreateScreen(
                    viewModel = viewModel,

                    onSaved = {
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
    viewModel: CreateViewModel,
    onSaved: () -> Unit,
    onCancel: () -> Unit
) {

    val context = LocalContext.current

    var name by remember {
        mutableStateOf(viewModel.name)
    }

    var dueDate by remember {
        mutableStateOf(viewModel.dueDate)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Create Bucket List Item",
            style = MaterialTheme.typography.headlineMedium
        )

        /*
         * Item name
         */
        OutlinedTextField(
            value = name,

            onValueChange = { newName ->

                name = newName

                viewModel.name = newName
            },

            modifier = Modifier.fillMaxWidth(),

            label = {
                Text("Item name")
            }
        )

        /*
         * Date picker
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

                        dueDate = selectedDate

                        viewModel.dueDate =
                            selectedDate
                    },

                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)

                ).show()
            }
        ) {

            if (dueDate.isBlank()) {

                Text("Choose Due Date")

            } else {

                Text("Due: $dueDate")
            }
        }

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        /*
         * Cancel and Save
         */
        Row(
            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Button(
                onClick = {
                    onCancel()
                }
            ) {

                Text("Cancel")
            }

            Button(
                onClick = {

                    if (viewModel.save()) {
                        onSaved()
                    }
                }
            ) {

                Text("Save")
            }
        }
    }
}