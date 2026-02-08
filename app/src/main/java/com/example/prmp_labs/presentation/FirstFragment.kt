package com.example.prmp_labs.presentation

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.prmp_labs.R
import com.example.prmp_labs.databinding.FragmentFirstBinding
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
        binding.buttonPlusMinus.setOnClickListener { viewModel.onToggleSign() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}