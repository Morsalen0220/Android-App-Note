package com.example.noteapp.ui


import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
import com.example.noteapp.R
import com.example.noteapp.sync.AuthManager
import com.example.noteapp.sync.BackupManager
import com.example.noteapp.sync.RestoreManager
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {

    private lateinit var authManager: AuthManager
    private lateinit var backupManager: BackupManager
    private lateinit var restoreManager: RestoreManager

    private lateinit var tvAccountStatus: TextView
    private lateinit var tvSyncStatus: TextView
    private lateinit var btnSignIn: Button
    private lateinit var btnBackup: Button
    private lateinit var btnRestore: Button
    private lateinit var btnSignOut: Button

    private val signInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                task.getResult(ApiException::class.java)
                updateUI()
                Toast.makeText(this, "Signed in successfully", Toast.LENGTH_SHORT).show()
            } catch (e: ApiException) {
                Toast.makeText(this, "Sign in failed: Error Code ${e.statusCode}", Toast.LENGTH_LONG).show()
                android.util.Log.e("GoogleSignIn", "Error code: ${e.statusCode}")
            }
        } else {
            Toast.makeText(this, "Sign in cancelled or failed", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        authManager = AuthManager(this)
        backupManager = BackupManager(this)
        restoreManager = RestoreManager(this)

        setupViews()
        updateUI()
    }

    private fun setupViews() {
        tvAccountStatus = findViewById(R.id.tvAccountStatus)
        tvSyncStatus = findViewById(R.id.tvSyncStatus)
        btnSignIn = findViewById(R.id.btnSignIn)
        btnBackup = findViewById(R.id.btnBackup)
        btnRestore = findViewById(R.id.btnRestore)
        btnSignOut = findViewById(R.id.btnSignOut)

        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        btnSignIn.setOnClickListener {
            signIn()
        }

        btnBackup.setOnClickListener {
            performBackup()
        }

        btnRestore.setOnClickListener {
            performRestore()
        }

        btnSignOut.setOnClickListener {
            signOut()
        }

        // Social Media Buttons (Using View to avoid ClassCastException)
        findViewById<View>(R.id.btnFacebook).setOnClickListener {
            openUrl("https://www.facebook.com/Morsalen0230")
        }

        findViewById<View>(R.id.btnWhatsapp).setOnClickListener {
            val url = "https://api.whatsapp.com/send?phone=+8801762783339"
            openUrl(url)
        }
    }

    private fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Could not open link", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateUI() {
        val isSignedIn = authManager.isSignedIn()
        val account = authManager.getLastSignedInAccount()

        if (isSignedIn && account != null) {
            tvAccountStatus.text = "Signed in as:${account.email}"
            btnSignIn.visibility = View.GONE
            btnBackup.isEnabled = true
            btnRestore.isEnabled = true
            btnSignOut.visibility = View.VISIBLE
            btnSignOut.isEnabled = true
        } else {
            tvAccountStatus.text = "Not signed in"
            btnSignIn.visibility = View.VISIBLE
            btnBackup.isEnabled = false
            btnRestore.isEnabled = false
            btnSignOut.visibility = View.GONE
        }
    }

    private fun signIn() {
        val intent = authManager.getSignInIntent()
        signInLauncher.launch(intent)
    }

    private fun signOut() {
        authManager.signOut {
            updateUI()
            Toast.makeText(this, "Signed out", Toast.LENGTH_SHORT).show()
        }
    }

    private fun performBackup() {
        tvSyncStatus.visibility = View.VISIBLE
        tvSyncStatus.text = "Backing up..."
        btnBackup.isEnabled = false

        lifecycleScope.launch {
            backupManager.createBackup()
                .onSuccess {
                    tvSyncStatus.text = "Backup completed successfully"
                    Toast.makeText(
                        this@SettingsActivity,
                        "Backup completed",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .onFailure { e ->
                    tvSyncStatus.text = "Backup failed: ${e.message}"
                    Toast.makeText(
                        this@SettingsActivity,
                        "Backup failed: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }

            btnBackup.isEnabled = true
        }
    }

    private fun performRestore() {
        tvSyncStatus.visibility = View.VISIBLE
        tvSyncStatus.text = "Restoring..."
        btnRestore.isEnabled = false

        lifecycleScope.launch {
            restoreManager.restoreBackup()
                .onSuccess { count ->
                    tvSyncStatus.text = "Restored $count notes successfully"
                    Toast.makeText(
                        this@SettingsActivity,
                        "Restored $count notes",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .onFailure { e ->
                    tvSyncStatus.text = "Restore failed: ${e.message}"
                    Toast.makeText(
                        this@SettingsActivity,
                        "Restore failed: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }

            btnRestore.isEnabled = true
        }
    }
}