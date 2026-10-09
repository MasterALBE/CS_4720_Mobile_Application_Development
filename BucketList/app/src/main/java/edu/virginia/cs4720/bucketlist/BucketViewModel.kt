package edu.virginia.cs4720.bucketlist

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class BucketViewModel : ViewModel() {

    private val _items = mutableStateOf<List<BucketItem>>(
        listOf(
            BucketItem(
                name = "Eat at Bodo's at 6 AM",
                dueDate = "10/15/2026"
            ),
            BucketItem(
                name = "Visit the Lawn",
                dueDate = "11/01/2026"
            )
        )
    )

    val items: List<BucketItem>
        get() = _items.value

    fun addItem(item: BucketItem) {
        _items.value = _items.value + item
    }

    fun updateItem(index: Int, item: BucketItem) {
        val newList = _items.value.toMutableList()
        newList[index] = item
        _items.value = newList
    }

    fun getSortedItems(): List<Pair<Int, BucketItem>> {
        return _items.value
            .mapIndexed { index, item ->
                Pair(index, item)
            }
            .sortedWith(
                compareBy<Pair<Int, BucketItem>> { it.second.completed }
                    .thenBy { it.second.dueDate }
            )
    }
}