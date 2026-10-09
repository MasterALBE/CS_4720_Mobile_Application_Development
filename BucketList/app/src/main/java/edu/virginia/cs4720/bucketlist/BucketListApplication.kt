package edu.virginia.cs4720.bucketlist

import android.app.Application
import androidx.lifecycle.ViewModelProvider

class BucketListApplication : Application() {

    val bucketViewModel: BucketViewModel by lazy {
        ViewModelProvider.AndroidViewModelFactory
            .getInstance(this)
            .create(BucketViewModel::class.java)
    }
}