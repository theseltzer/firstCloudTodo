package com.example.firstcloudtodo

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class FavoritesActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favorites)

        val userId = intent.getStringExtra("userId") ?: ""
        val username = intent.getStringExtra("username") ?: ""

        val cbHistory = findViewById<CheckBox>(R.id.cbHistory)
        val cbPhilosophy = findViewById<CheckBox>(R.id.cbPhilosophy)
        val cbLeadership = findViewById<CheckBox>(R.id.cbLeadership)
        val cbScience = findViewById<CheckBox>(R.id.cbScience)
        val cbArt = findViewById<CheckBox>(R.id.cbArt)
        val cbSports = findViewById<CheckBox>(R.id.cbSports)
        val btnNext = findViewById<Button>(R.id.btnNext)

        btnNext.setOnClickListener {
            val selected = mutableListOf<String>()
            if (cbHistory.isChecked) selected.add("History")
            if (cbPhilosophy.isChecked) selected.add("Philosophy")
            if (cbLeadership.isChecked) selected.add("Leadership")
            if (cbScience.isChecked) selected.add("Science")
            if (cbArt.isChecked) selected.add("Art")
            if (cbSports.isChecked) selected.add("Sports")

            if (selected.isEmpty()) {
                Toast.makeText(this, "Pick at least one interest", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnNext.isEnabled = false

            db.collection("users").document(userId)
                .update("favorites", selected)
                .addOnSuccessListener {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.putExtra("username", username)
                    intent.putExtra("userId", userId)
                    startActivity(intent)
                }
                .addOnFailureListener {
                    btnNext.isEnabled = true
                    Toast.makeText(this, "Failed to save. Try again.", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
