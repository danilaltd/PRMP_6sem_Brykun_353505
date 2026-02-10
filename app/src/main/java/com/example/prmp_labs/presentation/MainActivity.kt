package com.example.prmp_labs.presentation

import DBRepository
import PassKeyManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.biometric.BiometricPrompt
import androidx.biometric.BiometricPrompt.PromptInfo
import android.os.Bundle
import android.util.Log
import android.util.TypedValue
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.example.prmp_labs.R
import com.example.prmp_labs.databinding.ActivityMainBinding
import com.google.android.material.appbar.MaterialToolbar

class MainActivity : AppCompatActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding

    private val repository by lazy { DBRepository(application) }
    private lateinit var passKeyManager: PassKeyManager

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
        }
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        passKeyManager = PassKeyManager(this)
        if (!passKeyManager.isPassKeySet()) {
            showSetupDialog()
        } else {
            showAuthDialog()
        }

        fun getActionBarHeight(): Int {
            val tv = TypedValue()
            return if (theme.resolveAttribute(android.R.attr.actionBarSize, tv, true)) {
                TypedValue.complexToDimensionPixelSize(tv.data, resources.displayMetrics)
            } else 0
        }
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)

        toolbar?.let { view ->
            ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

                v.setPadding(0, systemBars.top, 0, 0)

                val params = v.layoutParams
                params.height = getActionBarHeight() + systemBars.top
                v.layoutParams = params

                insets
            }
        }
        val navController = findNavController(R.id.nav_host_fragment_content_main)
        appBarConfiguration = AppBarConfiguration(navController.graph)
        setupActionBarWithNavController(navController, appBarConfiguration)

        fun isColorDark(color: Int): Boolean {
            val darkness = 1 - (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255
            return darkness >= 0.5
        }
        repository.getCloudTheme { colorHex ->
            try {
                val color = Color.parseColor(colorHex)

                window.statusBarColor = color
                window.navigationBarColor = color
                binding.toolbar.setBackgroundColor(color)
                supportActionBar?.setBackgroundDrawable(ColorDrawable(color))
                val isDarkColor = isColorDark(color)
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !isDarkColor
                    isAppearanceLightNavigationBars = !isDarkColor
                }

            } catch (e: Exception) {
                Log.e("THEME_ERROR", "Invalid color hex: $colorHex")
            }
        }

    }
    fun showAuthDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_auth, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        val pinInput = dialogView.findViewById<EditText>(R.id.pinInput)
        val btnConfirm = dialogView.findViewById<Button>(R.id.btnConfirm)
        val btnReset = dialogView.findViewById<Button>(R.id.btnReset)
        val btnBiometric = dialogView.findViewById<Button>(R.id.btnReset)

        launchBiometric(onSuccess = { dialog.dismiss() })

        btnConfirm.setOnClickListener {
            if (passKeyManager.validatePassKey(pinInput.text.toString())) {
                dialog.dismiss()
            } else {
                Toast.makeText(this, "Неверный код!", Toast.LENGTH_SHORT).show()
            }
        }

        btnBiometric.setOnClickListener { launchBiometric(onSuccess = { dialog.dismiss() }) }
        btnReset.setOnClickListener { launchBiometric(onSuccess = { showSetupDialog() }) }

        dialog.show()
        dialog.window?.let { window ->
            WindowCompat.setDecorFitsSystemWindows(window, false)
        }
    }

    fun showSetupDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_auth, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setTitle("Первичная настройка")
            .setCancelable(false)
            .create()

        val pinInput = dialogView.findViewById<EditText>(R.id.pinInput)
        val btnConfirm = dialogView.findViewById<Button>(R.id.btnConfirm)
        val btnBiometric = dialogView.findViewById<Button>(R.id.btnReset)
        val authTitle = dialogView.findViewById<TextView>(R.id.authTitle)

        authTitle.text = "Придумайте 4-значный код"
        btnBiometric.visibility = android.view.View.GONE

        btnConfirm.setOnClickListener {
            val pin = pinInput.text.toString()
            if (pin.length == 4) {
                passKeyManager.savePassKey(pin)
                dialog.dismiss()
                Toast.makeText(this, "Пароль успешно установлен!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Код должен состоять из 4 цифр", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    fun launchBiometric(onSuccess: () -> Unit) {
        val executor = ContextCompat.getMainExecutor(this)
        val biometricPrompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onSuccess()
            }
        })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Авторизация")
            .setSubtitle("Используйте биометрический датчик")
            .setNegativeButtonText("Отмена")
            .build()

        biometricPrompt.authenticate(promptInfo)
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_content_main)
        return navController.navigateUp(appBarConfiguration)
                || super.onSupportNavigateUp()
    }
}