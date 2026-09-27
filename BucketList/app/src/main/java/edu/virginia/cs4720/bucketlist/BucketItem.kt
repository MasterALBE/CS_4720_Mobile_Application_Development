package edu.virginia.cs4720.bucketlist

data class BucketItem(
    val id: Int,
    val name: String,
    val dueDate: String,
    val completed: Boolean = false,
    val completedDate: String? = null
)