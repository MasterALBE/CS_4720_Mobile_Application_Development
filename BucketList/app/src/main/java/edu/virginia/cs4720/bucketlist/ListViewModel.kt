package edu.virginia.cs4720.bucketlist

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate

class ListViewModel : ViewModel() {

    val items: StateFlow<List<BucketItem>> =
        BucketRepository.items

    fun toggleCompletion(item: BucketItem) {

        val updatedItem = if (item.completed) {

            // Un-completing the item
            item.copy(
                completed = false,
                completedDate = null
            )

        } else {

            // Completing the item
            item.copy(
                completed = true,
                completedDate = LocalDate.now().toString()
            )
        }

        BucketRepository.updateItem(updatedItem)
    }
}