package com.example.foodmanagerapp.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.foodmanagerapp.R
import com.example.foodmanagerapp.model.InventoryItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class ExpiryCheckWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result {

        val user = FirebaseAuth.getInstance().currentUser
            ?: return Result.success()

        val database =
            FirebaseDatabase.getInstance()
                .getReference("Inventory")
                .child(user.uid)

        val latch = CountDownLatch(1)

        database.get().addOnSuccessListener { snapshot ->

            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val today = Date()

            for (data in snapshot.children) {

                val item =
                    data.getValue(InventoryItem::class.java)

                item?.let {

                    try {

                        val expiryDate =
                            sdf.parse(it.expiryDate)

                        expiryDate?.let { exp ->

                            val diff =
                                exp.time - today.time

                            val days =
                                TimeUnit.MILLISECONDS.toDays(diff)

                            if (days in 0..2) {

                                showNotification(
                                    it.name,
                                    days.toInt()
                                )

                            }

                        }

                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                }

            }

            latch.countDown()

        }.addOnFailureListener {

            latch.countDown()

        }

        latch.await()

        return Result.success()
    }


    private fun showNotification(
        foodName: String,
        daysLeft: Int
    ) {

        val manager =
            context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager


        val channelId = "expiry_alert_channel"


        val channel =
            NotificationChannel(
                channelId,
                "Expiry Alerts",
                NotificationManager.IMPORTANCE_HIGH
            )

        manager.createNotificationChannel(channel)


        val message =
            when (daysLeft) {
                0 -> "$foodName expires today ⚠"
                1 -> "$foodName expires tomorrow ⚠"
                else -> "$foodName expires in $daysLeft days ⚠"
            }


        val notification =
            NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Expiry Alert")
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build()


        manager.notify(foodName.hashCode(), notification)

    }
}