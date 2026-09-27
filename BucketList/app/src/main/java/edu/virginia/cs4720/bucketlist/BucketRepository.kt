package edu.virginia.cs4720.bucketlist

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object BucketRepository {

    private val _items = MutableStateFlow<List<BucketItem>>(
        listOf(
            BucketItem(
                id = 1,
                name = "Eat at Bodo's at 6 AM",
                dueDate = "2026-10-15"
            ),
            BucketItem(
                id = 2,
                name = "Visit the Rotunda",
                dueDate = "2026-11-01"
            )
        )
    )

    val items: StateFlow<List<BucketItem>> = _items

    private var nextId = 3

    fun addItem(
        name: String,
        dueDate: String
    ) {
        val newItem = BucketItem(
            id = nextId,
            name = name,
            dueDate = dueDate,
            completed = false,
            completedDate = null
        )

        nextId++

        _items.value = _items.value + newItem
    }

    fun updateItem(updatedItem: BucketItem) {
        _items.value = _items.value.map { item ->
            if (item.id == updatedItem.id) {
                updatedItem
            } else {
                item
            }
        }
    }

    fun getItem(id: Int): BucketItem? {
        return _items.value.find {
            it.id == id
        }
    }
}