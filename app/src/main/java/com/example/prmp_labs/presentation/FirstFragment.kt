package com.example.prmp_labs.presentation

import android.Manifest
import android.content.Context
import android.os.Build
import android.os.Build.*
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.prmp_labs.databinding.FragmentFirstBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * A simple [Fragment] subclass as the default destination in the navigation.
 */
class FirstFragment : Fragment() {

    private var _binding: FragmentFirstBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentFirstBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val viewModel: CalculatorViewModel by viewModels()

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { state ->
                binding.calculatorDisplay.text = state.display
                state.error?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
            }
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
                vibrate()
                delay(100)
                vibrate()
            }
            viewModel.onToggleSign()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun vibrate() {
        val vibrator = requireContext().getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        val ms: Long = 50
        if (VERSION.SDK_INT >= VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(ms)
        }
    }
}