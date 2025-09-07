package com.technonext.assignment

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.technonext.assignment.databinding.ActivityMainBinding
import com.technonext.assignment.presentation.MainViewModel
import com.technonext.assignment.presentation.ViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize ViewModel with manual DI
        val appContainer = (application as AssignmentApplication).appContainer
        val viewModelFactory = ViewModelFactory(appContainer)
        viewModel = ViewModelProvider(this, viewModelFactory)[MainViewModel::class.java]
        
        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.testEncryptionBtn.setOnClickListener { testNDKEncryption() }
        binding.testApiBtn.setOnClickListener { testApiCall() }
        binding.healthCheckBtn.setOnClickListener { performHealthCheck() }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.uiState.collect { uiState ->
                displayResult(uiState.result)
                showProgress(uiState.isLoading)
                
                if (uiState.message.isNotEmpty()) {
                    showToast(uiState.message)
                }
            }
        }
    }

    private fun testNDKEncryption() {
        val userId = binding.userIdInput.text.toString().trim()
        val sessionId = binding.sessionIdInput.text.toString().trim()
        viewModel.testNDKEncryption(this, userId, sessionId)
    }

    private fun testApiCall() {
        val userId = binding.userIdInput.text.toString().trim()
        val sessionId = binding.sessionIdInput.text.toString().trim()
        viewModel.testApiCall(this, userId, sessionId)
    }

    private fun performHealthCheck() {
        viewModel.performHealthCheck()
    }

    private fun displayResult(result: String) {
        binding.resultText.text = result
        binding.resultScrollView.post { binding.resultScrollView.fullScroll(View.FOCUS_UP) }
    }

    private fun showProgress(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.testEncryptionBtn.isEnabled = !show
        binding.testApiBtn.isEnabled = !show
        binding.healthCheckBtn.isEnabled = !show
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
