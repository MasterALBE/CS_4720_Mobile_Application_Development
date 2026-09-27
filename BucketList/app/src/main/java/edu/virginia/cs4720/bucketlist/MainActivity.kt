package edu.virginia.cs4720.bucketlist

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import edu.virginia.cs4720.bucketlist.ui.theme.BucketListTheme

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: ListViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel =
            ViewModelProvider(this)[ListViewModel::class.java]

        setContent {
            BucketListTheme {
                BucketListScreen(viewModel)
            }
        }
    }
}

@Composable
fun BucketListScreen(
    viewModel: ListViewModel
) {

    val items by viewModel.items.collectAsState()

    val context = LocalContext.current

    /*
     * Sort:
     * 1. Incomplete items first
     * 2. Then completed items
     * 3. Within each group, earliest due date first
     */
    val sortedItems = items.sortedWith(
        compareBy<BucketItem> { it.completed }
            .thenBy { it.dueDate }
    )

    Scaffold(
        floatingActionButton = {

            FloatingActionButton(
                onClick = {

                    val intent = Intent(
                        context,
                        CreateActivity::class.java
                    )

                    context.startActivity(intent)
                }
            ) {

                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add bucket list item"
                )
            }
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {

            Text(
                text = "My Bucket List",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(
                modifier = Modifier.size(16.dp)
            )

            if (sortedItems.isEmpty()) {

                Text(
                    text = "No bucket list items yet.",
                    style = MaterialTheme.typography.bodyLarge
                )

            } else {

                LazyColumn(
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    items(
                        items = sortedItems,
                        key = { item ->
                            item.id
                        }
                    ) { item ->

                        BucketItemRow(
                            item = item,

                            onToggle = {
                                viewModel.toggleCompletion(item)
                            },

                            onEdit = {

                                val intent = Intent(
                                    context,
                                    DetailActivity::class.java
                                )

                                intent.putExtra(
                                    "ITEM_ID",
                                    item.id
                                )

                                context.startActivity(intent)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BucketItemRow(
    item: BucketItem,
    onToggle: () -> Unit,
    onEdit: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            /*
             * Tapping the checkbox toggles completion.
             */
            Checkbox(
                checked = item.completed,

                onCheckedChange = {
                    onToggle()
                }
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = item.name,
                    style =
                        MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "Due: ${item.dueDate}",
                    style =
                        MaterialTheme.typography.bodyMedium
                )

                if (item.completed) {

                    Text(
                        text =
                            "Completed: ${item.completedDate}",
                        style =
                            MaterialTheme.typography.bodyMedium
                    )
                }
            }

            /*
             * Pencil/edit button
             */
            IconButton(
                onClick = onEdit
            ) {

                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit item"
                )
            }
        }
    }
}