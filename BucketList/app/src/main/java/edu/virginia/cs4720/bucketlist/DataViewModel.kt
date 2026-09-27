package edu.virginia.cs4720.bucketlist

import androidx.lifecycle.ViewModel
import java.time.LocalDate

class DetailViewModel : ViewModel() {

    var item: BucketItem? = null

    fun loadItem(id: Int) {
        item = BucketRepository.getItem(id)
    }

    fun updateName(name: String) {

        val currentItem = item ?: return

        item = currentItem.copy(
            name = name
        )
    }

    fun updateDueDate(dueDate: String) {

        val currentItem = item ?: return

        item = currentItem.copy(
            dueDate = dueDate
        )
    }

    fun toggleCompletion() {

        val currentItem = item ?: return

        item = if (currentItem.completed) {

            currentItem.copy(
                completed = false,
                completedDate = null
            )

        } else {

            currentItem.copy(
                completed = true,
                completedDate = LocalDate.now().toString()
            )
        }
    }

    fun save() {

        val currentItem = item ?: return

        BucketRepository.updateItem(currentItem)
    }
}