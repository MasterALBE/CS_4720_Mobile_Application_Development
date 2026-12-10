package edu.virginia.cs4720.finalproject

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Reviews are shared by every account on this app installation and stored in app-private JSON. */
object ProductReviewsRepository {
    private val observers = mutableMapOf<String, MutableSet<(List<ProductReview>) -> Unit>>()

    @Synchronized
    fun observe(context: Context, productId: Int, onResult: (List<ProductReview>) -> Unit): AutoCloseable {
        val key = context.applicationContext.filesDir.absolutePath + ":" + productId
        observers.getOrPut(key) { mutableSetOf() }.add(onResult)
        onResult(readReviews(context).filter { it.productId == productId })
        return AutoCloseable {
            synchronized(this) {
                observers[key]?.let { callbacks ->
                    callbacks.remove(onResult)
                    if (callbacks.isEmpty()) observers.remove(key)
                }
            }
        }
    }

    @Synchronized
    fun add(
        context: Context,
        productId: Int,
        userId: String,
        username: String,
        rating: Int,
        comment: String,
        onComplete: (Boolean, String?) -> Unit
    ) {
        val trimmedComment = comment.trim()
        if (rating !in 1..5 || trimmedComment.isEmpty()) {
            onComplete(false, "Choose a rating and enter a comment.")
            return
        }

        val allReviews = readReviews(context).toMutableList()
        val productReviews = allReviews.filter { it.productId == productId }
        val newReview = ProductReview(
            productId = productId,
            userId = userId,
            username = username.trim().take(80).ifBlank { "Shopper" },
            rating = rating,
            comment = trimmedComment.take(1000),
            date = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date())
        )
        allReviews.add(0, newReview)
        try {
            val array = JSONArray()
            allReviews.forEach { review ->
                array.put(
                    JSONObject()
                        .put("productId", review.productId)
                        .put("userId", review.userId)
                        .put("username", review.username)
                        .put("rating", review.rating)
                        .put("comment", review.comment)
                        .put("date", review.date)
                )
            }
            reviewsFile(context).writeText(array.toString(2))
            notifyObservers(context, productId, listOf(newReview) + productReviews)
            onComplete(true, null)
        } catch (_: Exception) {
            onComplete(false, "Could not save the review on this device.")
        }
    }

    private fun readReviews(context: Context): List<ProductReview> = try {
        val root = JSONArray(reviewsFile(context).takeIf(File::exists)?.readText() ?: "[]")
        buildList {
            for (index in 0 until root.length()) {
                val item = root.optJSONObject(index) ?: continue
                add(
                    ProductReview(
                        productId = item.optInt("productId"),
                        userId = item.optString("userId"),
                        username = item.optString("username", "Shopper"),
                        rating = item.optInt("rating").coerceIn(1, 5),
                        comment = item.optString("comment"),
                        date = item.optString("date", "")
                    )
                )
            }
        }
    } catch (_: Exception) {
        emptyList()
    }

    private fun reviewsFile(context: Context) = File(context.applicationContext.filesDir, "reviews.json")

    private fun notifyObservers(context: Context, productId: Int, reviews: List<ProductReview>) {
        val key = context.applicationContext.filesDir.absolutePath + ":" + productId
        observers[key]?.toList()?.forEach { it(reviews) }
    }
}
