package com.thrillathon.tenant.ui.organiser

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.card.MaterialCardView
import com.thrillathon.tenant.R
import com.thrillathon.tenant.api.UploadApiService
import com.thrillathon.tenant.repository.TenantAuthRepository
import com.thrillathon.tenant.utils.PreferencesManager
import kotlinx.coroutines.launch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class AddNewGuestActivity : AppCompatActivity() {

    private var imageCapture: ImageCapture? = null
    private lateinit var cameraExecutor: ExecutorService
    private lateinit var viewFinder: PreviewView
    private lateinit var btnCamera: Button
    private lateinit var btnUpload: Button
    private lateinit var imagePreviewCard: MaterialCardView
    private lateinit var imagePreview: ImageView
    
    // OTP related views
    private lateinit var btnGetOtp: Button
    private lateinit var btnVerifyOtp: Button
    private lateinit var nameEditText: EditText
    private lateinit var phoneEditText: EditText
    private lateinit var otpEditText: EditText
    private lateinit var otpContainer: LinearLayout
    private lateinit var preferencesManager: PreferencesManager
    private val authRepository = TenantAuthRepository()
    
    private var isPreviewing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_addnewguest)

        viewFinder = findViewById(R.id.viewFinder)
        btnCamera = findViewById(R.id.btnCamera)
        btnUpload = findViewById(R.id.btnUpload)
        imagePreviewCard = findViewById(R.id.imagePreviewCard)
        imagePreview = findViewById(R.id.imagePreview)
        
        btnGetOtp = findViewById(R.id.btnGetOtp)
        btnVerifyOtp = findViewById(R.id.btnVerifyOtp)
        nameEditText = findViewById(R.id.nameEditText)
        phoneEditText = findViewById(R.id.phoneEditText)
        otpEditText = findViewById(R.id.otpEditText)
        otpContainer = findViewById(R.id.otpContainer)
        
        preferencesManager = PreferencesManager(this)

        // Request camera permissions
        if (allPermissionsGranted()) {
            // Camera will start when first button click happens
        } else {
            ActivityCompat.requestPermissions(
                this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS
            )
        }

        btnCamera.setOnClickListener {
            if (!isPreviewing) {
                startCamera()
                isPreviewing = true
                btnCamera.text = "Capture Image"
            } else {
                takePhoto()
            }
        }
        
        btnUpload.setOnClickListener {
            handleUpload()
        }
        
        btnGetOtp.setOnClickListener {
            handleGetOtp()
        }
        
        btnVerifyOtp.setOnClickListener {
            handleVerifyOtp()
        }

        cameraExecutor = Executors.newSingleThreadExecutor()
    }

    private fun handleUpload() {
        val bitmap = (imagePreview.drawable as? BitmapDrawable)?.bitmap
        if (bitmap == null) {
            Toast.makeText(this, "Please capture an image first", Toast.LENGTH_SHORT).show()
            return
        }

        val guestToken = preferencesManager.getGuestToken()
        if (guestToken.isNullOrEmpty()) {
            Toast.makeText(this, "Please verify OTP first", Toast.LENGTH_SHORT).show()
            return
        }

        btnUpload.isEnabled = false
        btnUpload.text = "Uploading..."

        lifecycleScope.launch {
            val uploadService = UploadApiService(guestToken)
            val result = uploadService.uploadImage(bitmap)
            
            if (result != null && result.optBoolean("success", false)) {
                btnUpload.text = "UPLOADED"
                btnUpload.setBackgroundTintList(ContextCompat.getColorStateList(this@AddNewGuestActivity, R.color.whoopie_success))
                btnUpload.isEnabled = false
                Toast.makeText(this@AddNewGuestActivity, "Image uploaded successfully!", Toast.LENGTH_SHORT).show()
            } else {
                btnUpload.text = "TRY AGAIN"
                btnUpload.isEnabled = true
                btnUpload.setBackgroundTintList(ContextCompat.getColorStateList(this@AddNewGuestActivity, R.color.whoopie_error))
                
                // Clear the image on failure as requested
                imagePreview.setImageDrawable(null)
                imagePreviewCard.visibility = View.GONE
                viewFinder.visibility = View.VISIBLE
                
                Toast.makeText(this@AddNewGuestActivity, "Upload failed. Please try again.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleGetOtp() {
        val phone = phoneEditText.text.toString().trim()
        val tenantId = preferencesManager.getTenantId()

        if (phone.isEmpty()) {
            phoneEditText.error = "Phone number is required"
            return
        }

        if (tenantId == null) {
            Toast.makeText(this, "Tenant ID not found. Please log in again.", Toast.LENGTH_SHORT).show()
            return
        }

        btnGetOtp.isEnabled = false
        btnGetOtp.text = "Sending..."

        lifecycleScope.launch {
            val result = authRepository.requestOtp(phone, tenantId)
            
            if (result.isSuccess) {
                Toast.makeText(this@AddNewGuestActivity, "OTP sent successfully", Toast.LENGTH_SHORT).show()
                btnGetOtp.text = "SENT"
                btnGetOtp.isEnabled = false
                otpContainer.visibility = View.VISIBLE
            } else {
                val error = result.exceptionOrNull()?.message ?: "Failed to send OTP"
                Toast.makeText(this@AddNewGuestActivity, error, Toast.LENGTH_SHORT).show()
                btnGetOtp.text = getString(R.string.btn_get_otp)
                btnGetOtp.isEnabled = true
            }
        }
    }

    private fun handleVerifyOtp() {
        val name = nameEditText.text.toString().trim()
        val phone = phoneEditText.text.toString().trim()
        val otp = otpEditText.text.toString().trim()
        val tenantId = preferencesManager.getTenantId()

        if (name.isEmpty()) {
            nameEditText.error = "Full name is required"
            return
        }

        if (otp.isEmpty()) {
            otpEditText.error = "OTP is required"
            return
        }

        if (tenantId == null) {
            Toast.makeText(this, "Tenant ID not found.", Toast.LENGTH_SHORT).show()
            return
        }

        btnVerifyOtp.isEnabled = false
        btnVerifyOtp.text = "Verifying..."

        lifecycleScope.launch {
            val result = authRepository.verifyOtpAndRegister(phone, tenantId, otp, name)
            
            if (result.isSuccess) {
                val response = result.getOrNull()
                if (response != null) {
                    try {
                        // Extract token from response data
                        val dataObject = response.optJSONObject("data")
                        val token = dataObject?.optString("token", null)
                        
                        if (!token.isNullOrEmpty()) {
                            // Store guest token in SharedPreferences for upload API
                            preferencesManager.saveGuestToken(token)
                            Log.d(TAG, "Guest token stored successfully")
                        }
                        
                        Toast.makeText(this@AddNewGuestActivity, "OTP Verified!", Toast.LENGTH_SHORT).show()
                        btnVerifyOtp.text = "VERIFIED"
                        btnVerifyOtp.setBackgroundTintList(ContextCompat.getColorStateList(this@AddNewGuestActivity, R.color.whoopie_success))
                        btnVerifyOtp.isEnabled = false
                        otpEditText.isEnabled = false
                        nameEditText.isEnabled = false
                    } catch (e: Exception) {
                        Log.e(TAG, "Error processing OTP verification response: ${e.message}", e)
                        Toast.makeText(this@AddNewGuestActivity, "Error storing token", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                val error = result.exceptionOrNull()?.message ?: "Verification failed"
                Toast.makeText(this@AddNewGuestActivity, error, Toast.LENGTH_SHORT).show()
                btnVerifyOtp.text = getString(R.string.btn_verify_otp)
                btnVerifyOtp.isEnabled = true
            }
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            // Used to bind the lifecycle of cameras to the lifecycle owner
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()

            // Preview
            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(viewFinder.surfaceProvider)
                }

            imageCapture = ImageCapture.Builder()
                .build()

            // Select back camera as a default
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                // Unbind use cases before rebinding
                cameraProvider.unbindAll()

                // Bind use cases to camera
                cameraProvider.bindToLifecycle(
                    this, cameraSelector, preview, imageCapture
                )
                
                viewFinder.visibility = View.VISIBLE
                imagePreviewCard.visibility = View.GONE

            } catch (exc: Exception) {
                Log.e(TAG, "Use case binding failed", exc)
            }

        }, ContextCompat.getMainExecutor(this))
    }

    private fun takePhoto() {
        // Get a stable reference of the modifiable image capture use case
        val imageCapture = imageCapture ?: return

        // Set up image capture listener, which is triggered after photo has been taken
        imageCapture.takePicture(
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: androidx.camera.core.ImageProxy) {
                    val bitmap = imageProxyToBitmap(image)
                    image.close()
                    
                    runOnUiThread {
                        imagePreview.setImageBitmap(bitmap)
                        imagePreviewCard.visibility = View.VISIBLE
                        viewFinder.visibility = View.GONE
                        
                        // Reset state
                        isPreviewing = false
                        btnCamera.text = getString(R.string.btn_camera)
                        
                        // Stop camera after capture to save resources
                        ProcessCameraProvider.getInstance(this@AddNewGuestActivity).get().unbindAll()
                    }
                }

                override fun onError(exc: ImageCaptureException) {
                    Log.e(TAG, "Photo capture failed: ${exc.message}", exc)
                }
            }
        )
    }

    private fun imageProxyToBitmap(image: androidx.camera.core.ImageProxy): Bitmap {
        val rotationDegrees = image.imageInfo.rotationDegrees
        val buffer = image.planes[0].buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        
        return if (rotationDegrees != 0) {
            val matrix = Matrix()
            matrix.postRotate(rotationDegrees.toFloat())
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } else {
            bitmap
        }
    }

    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(
            baseContext, it
        ) == PackageManager.PERMISSION_GRANTED
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
        
        // Clear only temporary guest token on activity close (keep guest token for upload API)
        preferencesManager.clearTemporaryGuestToken()
        Log.d(TAG, "Temporary guest token cleared on activity close")
    }

    companion object {
        private const val TAG = "CameraXApp"
        private const val REQUEST_CODE_PERMISSIONS = 10
        private val REQUIRED_PERMISSIONS = arrayOf(Manifest.permission.CAMERA)
    }
}
