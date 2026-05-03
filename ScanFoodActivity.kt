package com.example.foodmanagerapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Size
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.foodmanagerapp.databinding.ActivityScanFoodBinding
import com.google.firebase.database.FirebaseDatabase
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.Executors
import java.util.regex.Pattern

class ScanFoodActivity : AppCompatActivity() {

    private lateinit var binding: ActivityScanFoodBinding

    // FLASH VARIABLES
    private var camera: Camera? = null
    private var flashOn = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityScanFoodBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // FLASH BUTTON CLICK
        binding.flashButton.setOnClickListener {

            flashOn = !flashOn

            camera?.cameraControl?.enableTorch(flashOn)

            if(flashOn)
                binding.flashButton.text="Flash ON"
            else
                binding.flashButton.text="Flash OFF"
        }

        if (allPermissionsGranted()) {
            startCamera()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                100
            )
        }
    }

    // CAMERA START
    private fun startCamera() {

        val cameraProviderFuture =
            ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({

            val cameraProvider =
                cameraProviderFuture.get()

            val preview =
                Preview.Builder().build().also {

                    it.setSurfaceProvider(
                        binding.previewView.surfaceProvider
                    )
                }

            val imageAnalyzer =
                ImageAnalysis.Builder()
                    .setTargetResolution(Size(1280,720))
                    .setBackpressureStrategy(
                        ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                    )
                    .build()

            val recognizer =
                TextRecognition.getClient(
                    TextRecognizerOptions.DEFAULT_OPTIONS
                )

            imageAnalyzer.setAnalyzer(
                Executors.newSingleThreadExecutor()
            ){ imageProxy ->

                val mediaImage = imageProxy.image

                if(mediaImage != null){

                    val image = InputImage.fromMediaImage(
                        mediaImage,
                        imageProxy.imageInfo.rotationDegrees
                    )

                    recognizer.process(image)
                        .addOnSuccessListener { visionText ->

                            val text =
                                visionText.text

                            val foodName =
                                text.lines().firstOrNull()
                                    ?: "Unknown Food"

                            val expiryDate =
                                detectExpiry(text)

                            if(expiryDate!="Not Found"){

                                saveFood(
                                    foodName,
                                    expiryDate
                                )

                                runOnUiThread {

                                    Toast.makeText(
                                        this,
                                        "Saved: $foodName",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }

                                finish()
                            }
                        }
                        .addOnCompleteListener{
                            imageProxy.close()
                        }
                }else{
                    imageProxy.close()
                }
            }

            val cameraSelector =
                CameraSelector.DEFAULT_BACK_CAMERA

            // IMPORTANT → Camera assigned here
            camera = cameraProvider.bindToLifecycle(
                this,
                cameraSelector,
                preview,
                imageAnalyzer
            )

        },ContextCompat.getMainExecutor(this))
    }

    // DETECT EXPIRY DATE
    private fun detectExpiry(text:String):String{

        val pattern = Pattern.compile(
            "\\d{2}/\\d{2}/\\d{4}"
        )

        val matcher = pattern.matcher(text)

        return if(matcher.find())
            matcher.group()
        else
            "Not Found"
    }

    // SAVE TO FIREBASE
    private fun saveFood(name:String,expiry:String){

        val db =
            FirebaseDatabase.getInstance().reference

        val id = db.push().key!!

        val food = mapOf(
            "name" to name,
            "expiry" to expiry
        )

        db.child("Inventory")
            .child(id)
            .setValue(food)
    }

    private fun allPermissionsGranted() =
        ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        )==PackageManager.PERMISSION_GRANTED
}