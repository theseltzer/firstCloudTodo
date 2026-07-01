package com.example.firstcloudtodo

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class UsernameActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_username)

        val etUsername = findViewById<EditText>(R.id.etUsername)
        val btnContinue = findViewById<Button>(R.id.btnContinue)

        btnContinue.setOnClickListener {
            val username = etUsername.text.toString().trim()
            if (username.isEmpty()) {
                Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnContinue.isEnabled = false

            db.collection("users")
                .add(hashMapOf("username" to username))
                .addOnSuccessListener { documentReference ->
                    val intent = Intent(this, FavoritesActivity::class.java)
                    intent.putExtra("userId", documentReference.id)
                    intent.putExtra("username", username)
                    startActivity(intent)
                }
                .addOnFailureListener {
                    btnContinue.isEnabled = true
                    Toast.makeText(this, "Failed to save. Try again.", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
