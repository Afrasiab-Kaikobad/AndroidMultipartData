package com.example.androidmultipartdata

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class UserActivity : AppCompatActivity() {
    private lateinit var recycler: RecyclerView
    private val adapter = UserAdapter(mutableListOf())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user)
        recycler = findViewById(R.id.recyclerUsers)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        loadUsers()
    }

    private fun loadUsers() {
        lifecycleScope.launch {
            try {
                val resp = RetrofitClient.instance.getUsers()
                if (resp.isSuccessful) {
                    val users = resp.body() ?: emptyList()
                    adapter.update(users)
                    Log.i("Data",resp.body().toString())
                }
            } catch (ex: Exception) {
                Log.e("USERS", "err ${ex.localizedMessage}")
            }
        }
    }
}