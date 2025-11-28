package com.example.androidmultipartdata

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.github.dhaval2404.imagepicker.ImagePicker
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream

class MainActivity : AppCompatActivity() {

    private var imageUri: Uri? = null
    private lateinit var imgPreview: ImageView
    private lateinit var edtName: EditText
    private lateinit var edtDob: EditText
    private lateinit var spinnerGender: Spinner
    private lateinit var btnSend: Button
    private lateinit var btnNext: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        imgPreview = findViewById(R.id.imgPreview)
        edtName = findViewById(R.id.edtName)
        edtDob = findViewById(R.id.edtDob)
        spinnerGender = findViewById(R.id.spinnerGender)
        btnSend = findViewById(R.id.btnSend)
        btnNext = findViewById(R.id.btnNext)

        val genderAdapter = ArrayAdapter.createFromResource(this, R.array.gender_array, android.R.layout.simple_spinner_item)
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerGender.adapter = genderAdapter

        imgPreview.setOnClickListener {
            ImagePicker.with(this)
                .crop()
                .compress(1024)
                .maxResultSize(1080, 1080)
                .start()
        }

        btnSend.setOnClickListener {
            val name = edtName.text.toString().trim()
            val dob = edtDob.text.toString().trim()
            val gender = spinnerGender.selectedItem.toString()

            if (name.isEmpty() || dob.isEmpty()) {
                Toast.makeText(this, "Enter name and dob", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val file = imageUri?.let { uriToFile(this, it) }

            lifecycleScope.launch {
                uploadUser(file, name, dob, gender)
            }
        }

        btnNext.setOnClickListener {
            startActivity(Intent(this, UserActivity::class.java))
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK) {
            imageUri = data?.data
            Glide.with(this).load(imageUri).into(imgPreview)
        } else if (resultCode == ImagePicker.RESULT_ERROR) {
            Toast.makeText(this, ImagePicker.getError(data), Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Task Cancelled", Toast.LENGTH_SHORT).show()
        }
    }

    private suspend fun uploadUser(file: File?, name: String, dob: String, gender: String) {
        try {
            val nameReq = name.toRequestBody("text/plain".toMediaTypeOrNull())
            val dobReq = dob.toRequestBody("text/plain".toMediaTypeOrNull())
            val genderReq = gender.toRequestBody("text/plain".toMediaTypeOrNull())

            val part = file?.let {
                val reqFile = it.asRequestBody("image/*".toMediaTypeOrNull())
                MultipartBody.Part.createFormData("file", it.name, reqFile)
            }

            val response = RetrofitClient.instance.uploadUser(part, nameReq, dobReq, genderReq)
            if (response.isSuccessful) {
                val body = response.body()
                Toast.makeText(this, "Uploaded: ${body?.Name}", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Upload failed: ${response.code()}", Toast.LENGTH_LONG).show()
            }
        } catch (ex: Exception) {
            Log.e("UPLOAD", "err: ${ex.localizedMessage}")
        }
    }

    private fun uriToFile(context: Context, uri: Uri): File {
        val input = context.contentResolver.openInputStream(uri)
        val file = File(context.cacheDir, "upload_${System.currentTimeMillis()}.jpg")
        val out = FileOutputStream(file)
        input?.copyTo(out)
        out.close()
        input?.close()
        return file
    }
}