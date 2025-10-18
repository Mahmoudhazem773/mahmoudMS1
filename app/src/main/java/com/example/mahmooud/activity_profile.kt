package com.example.mahmooud

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class activity_profile : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var databaseRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        auth = FirebaseAuth.getInstance()

        val tvUserInfo = findViewById<TextView>(R.id.tvUserInfo)
        val etName = findViewById<EditText>(R.id.etName)
        val etAddress = findViewById<EditText>(R.id.etAddress)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnSignOut = findViewById<Button>(R.id.btnSignOut)

        val currentUser = auth.currentUser
        if (currentUser != null) {
            val userId = currentUser.uid
            databaseRef = FirebaseDatabase.getInstance("https://mahmooud-b8ecc-default-rtdb.europe-west1.firebasedatabase.app/")
                .getReference("Users")
                .child(userId)

            //  Real-time listener to auto-update profile display
            databaseRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        val name = snapshot.child("name").value.toString()
                        val address = snapshot.child("address").value.toString()
                        val phone = snapshot.child("phone").value.toString()
                        val email = snapshot.child("email").value.toString()

                        // Display user info nicely formatted
                        tvUserInfo.text = "Name: $name\nAddress: $address\nPhone: $phone\nEmail: $email"

                        // Fill fields with current values
                        etName.setText(name)
                        etAddress.setText(address)
                        etPhone.setText(phone)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@activity_profile, "Failed to load: ${error.message}", Toast.LENGTH_LONG).show()
                }
            })
        }

        //  Save updates
        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val address = etAddress.text.toString().trim()
            val phone = etPhone.text.toString().trim()

            val currentUser = auth.currentUser
            if (currentUser == null) {
                Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (name.isEmpty() || address.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val userMap = mapOf(
                "name" to name,
                "address" to address,
                "phone" to phone,
                "email" to currentUser.email
            )

            databaseRef.setValue(userMap)
                .addOnSuccessListener {
                    Toast.makeText(this, "Profile saved successfully!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to save data: ${it.message}", Toast.LENGTH_LONG).show()
                }
        }

        btnSignOut.setOnClickListener {
            auth.signOut()
            val intent = Intent(this, activitylog_in::class.java)
            startActivity(intent)
            finish()
        }
    }
}
