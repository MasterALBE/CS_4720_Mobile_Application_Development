package edu.virginia.cs4720.bucketlist

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: BucketViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel =
            (application as BucketListApplication).bucketViewModel

        setContent {
            MaterialTheme {
                BucketListScreen(
                    viewModel = viewModel,
                    onCreateClick = {
                        startActivity(
                            Intent(this, CreateActivity::class.java)
                        )
                    },
                    onEditClick = { index ->
                        val intent =
                            Intent(this, DetailActivity::class.java)

                        intent.putExtra("ITEM_INDEX", index)

                        startActivity(intent)
                    }
                )
            }
        }
    }
}

fun getToday(): String {
    val formatter =
        SimpleDateFormat("MM/dd/yyyy", Locale.US)

    return formatter.format(Date())
}

@OptIn(ExperimentalMaterial3Api::class)
@androidx.compose.runtime.Composable
fun BucketListScreen(
    viewModel: BucketViewModel,
    onCreateClick: () -> Unit,
    onEditClick: (Int) -> Unit
) {
    val items = viewModel.getSortedItems()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Bucket List")
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {

            Button(
                onClick = onCreateClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add"
                )

                Spacer(modifier = Modifier.padding(4.dp))

                Text("Add Bucket Item")
            }

            Spacer(modifier = Modifier.padding(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {

                items(items) { pair ->

                    val index = pair.first
                    val item = pair.second

                    BucketRow(
                        item = item,

                        onCheckedChange = { checked ->

                            val updatedItem =
                                if (checked) {
                                    item.copy(
                                        completed = true,
                                        completedDate = getToday()
                                    )
                                } else {
                                    item.copy(
                                        completed = false,
                                        completedDate = null
                                    )
                                }

                            viewModel.updateItem(
                                index,
                                updatedItem
                            )
                        },

                        onEditClick = {
                            onEditClick(index)
                        }
                    )
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
fun BucketRow(
    item: BucketItem,
    onCheckedChange: (Boolean) -> Unit,
    onEditClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        Checkbox(
            checked = item.completed,
            onCheckedChange = onCheckedChange
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = item.name,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Due: ${item.dueDate}",
                style = MaterialTheme.typography.bodyMedium
            )

            if (item.completed) {
                Text(
                    text = "Completed: ${item.completedDate}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        IconButton(
            onClick = onEditClick
        ) {

            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Edit"
            )
        }
    }
}