package com.pratyush.infoapp.utils

import android.app.Activity
import com.google.android.play.core.review.ReviewManagerFactory

object PlayReviewHelper {

    fun launchReviewFlow(
        activity: Activity
    ) {

        try {

            val manager =
                ReviewManagerFactory.create(activity)

            val request =
                manager.requestReviewFlow()

            request.addOnCompleteListener {

                if (it.isSuccessful) {

                    val reviewInfo = it.result

                    manager.launchReviewFlow(
                        activity,
                        reviewInfo
                    )
                }
            }

        } catch (e: Exception) {

            e.printStackTrace()
        }
    }
}