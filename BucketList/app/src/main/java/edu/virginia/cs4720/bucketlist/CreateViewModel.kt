package edu.virginia.cs4720.bucketlist

import androidx.lifecycle.ViewModel

class CreateViewModel : ViewModel() {

    var name: String = ""

    var dueDate: String = ""

    fun save(): Boolean {

        if (name.isBlank()) {
            return false
        }

        if (dueDate.isBlank()) {
            return false
        }

        BucketRepository.addItem(
            name = name,
            dueDate = dueDate
        )

        return true
    }
}