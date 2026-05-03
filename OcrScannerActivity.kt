package com.example.foodmanagerapp

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.foodmanagerapp.model.InventoryItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

class OcrScannerActivity : AppCompatActivity() {

    private val cameraLauncher =
        registerForActivityResult(
            ActivityResultContracts.TakePicturePreview()
        ) { bitmap: Bitmap? ->

            if (bitmap != null) {
                processImage(bitmap)
            } else {
                Toast.makeText(this, "Camera Cancelled", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            cameraLauncher.launch(null)
        } else {
            requestPermissions(arrayOf(Manifest.permission.CAMERA), 100)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 100 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            cameraLauncher.launch(null)
        } else {
            Toast.makeText(this, "Camera Permission Denied", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun processImage(bitmap: Bitmap) {

        val image = InputImage.fromBitmap(bitmap, 0)
        val recognizer =
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        recognizer.process(image)
            .addOnSuccessListener { visionText ->

                val scannedText = visionText.text

                if (scannedText.isBlank()) {
                    Toast.makeText(this, "No Text Detected", Toast.LENGTH_SHORT).show()
                    finish()
                    return@addOnSuccessListener
                }

                processScannedText(scannedText)
            }
            .addOnFailureListener {
                Toast.makeText(this, "Text Recognition Failed", Toast.LENGTH_SHORT).show()
                finish()
            }
    }

    private fun processScannedText(text: String) {

        val expiryRegex =
            Regex("""\b(\d{1,2}[/-]\d{1,2}[/-]\d{2,4})\b""")

        val expiryMatch = expiryRegex.find(text)
        val expiryDate = expiryMatch?.value ?: "Not Found"

        val foodName =
            text.lines().firstOrNull { it.isNotBlank() }
                ?: "Unknown Item"

        saveToInventory(foodName, expiryDate)
    }

    private fun saveToInventory(name: String, expiry: String) {

        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            finish()
            return
        }

        val ref = FirebaseDatabase.getInstance()
            .getReference("Inventory")
            .child(user.uid)

        val id = ref.push().key ?: return

        val item = InventoryItem(
            id = id,
            name = name,
            expiryDate = expiry,
            category = "Scanned",
            addedOn = System.currentTimeMillis()
        )

        ref.child(id).setValue(item)
            .addOnSuccessListener {
                Toast.makeText(this, "Saved Successfully", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Save Failed", Toast.LENGTH_SHORT).show()
                finish()
            }
    }
}