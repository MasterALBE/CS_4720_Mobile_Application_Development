package edu.virginia.cs4720.bucketlist

data class BucketItem(
    val name: String,
    val dueDate: String,
    val completed: Boolean = false,
    val completedDate: String? = null
)