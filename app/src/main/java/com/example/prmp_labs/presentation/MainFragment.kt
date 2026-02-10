package com.example.prmp_labs.presentation

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build.*
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.prmp_labs.databinding.FragmentMainBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.prmp_labs.R

/**
 * A simple [Fragment] subclass as the default destination in the navigation.
 */
class MainFragment : Fragment() {

    private var _binding: FragmentMainBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    val viewModel: CalculatorViewModel by viewModels()
    private val binding get() = _binding!!
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var shakeThreshold = 12.0f

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentMainBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val menuHost: MenuHost = requireActivity()
        menuHost.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_main, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_history -> {
                        findNavController().navigate(R.id.action_MainFragment_to_HistoryFragment)
                        true
                    }
                    R.id.action_change_pass -> {
                        (activity as? MainActivity)?.let { mainActivity ->
                            mainActivity.launchBiometric(onSuccess = {
                                mainActivity.showSetupDialog()
                            })
                        }
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        sensorManager = requireContext().getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { state ->
                binding.calculatorDisplay.text = state.display
                state.error?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
            }
        }

        binding.calculatorDisplay.setOnLongClickListener {
            val textToCopy = binding.calculatorDisplay.text.toString()
            if (textToCopy != "Error" && textToCopy != "0") {
                vibrate(100)
                copyToClipboard(textToCopy)
            }
            true
        }

        binding.button0.setOnClickListener { viewModel.onNumberClick("0") }
        binding.button1.setOnClickListener { viewModel.onNumberClick("1") }
        binding.button2.setOnClickListener { viewModel.onNumberClick("2") }
        binding.button3.setOnClickListener { viewModel.onNumberClick("3") }
        binding.button4.setOnClickListener { viewModel.onNumberClick("4") }
        binding.button5.setOnClickListener { viewModel.onNumberClick("5") }
        binding.button6.setOnClickListener { viewModel.onNumberClick("6") }
        binding.button7.setOnClickListener { viewModel.onNumberClick("7") }
        binding.button8.setOnClickListener { viewModel.onNumberClick("8") }
        binding.button9.setOnClickListener { viewModel.onNumberClick("9") }
        binding.buttonC.setOnClickListener { viewModel.onClear() }
        binding.buttonDiv.setOnClickListener { viewModel.onOperator("/") }
        binding.buttonMul.setOnClickListener { viewModel.onOperator("*") }
        binding.buttonBsp.setOnClickListener { viewModel.onBackspace() }
        binding.buttonMinus.setOnClickListener { viewModel.onOperator("-") }
        binding.buttonPlus.setOnClickListener { viewModel.onOperator("+") }
        binding.buttonEq.setOnClickListener { viewModel.onEquals() }
        binding.buttonPercent.setOnClickListener { viewModel.onPercent() }
        binding.buttonComma.setOnClickListener { viewModel.onComma() }
        binding.buttonPlusMinus.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                vibrate(50)
                delay(100)
                vibrate(50)
            }
            viewModel.onToggleSign()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun vibrate(ms: Long) {
        val vibrator = requireContext().getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (VERSION.SDK_INT >= VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(ms)
        }
    }

    private fun copyToClipboard(text: String) {
        val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Calculator Result", text)
        clipboard.setPrimaryClip(clip)

        Toast.makeText(requireContext(), "Скопировано: $text", Toast.LENGTH_SHORT).show()
    }

    private val sensorListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            val acceleration = Math.sqrt((x * x + y * y + z * z).toDouble()).toFloat() - SensorManager.GRAVITY_EARTH

            if (acceleration > shakeThreshold) {
                vibrate(100)
                viewModel.onClear()
                Toast.makeText(requireContext(), "Очищено встряхиванием", Toast.LENGTH_SHORT).show()
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.let {
            sensorManager.registerListener(sensorListener, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(sensorListener)
    }
}