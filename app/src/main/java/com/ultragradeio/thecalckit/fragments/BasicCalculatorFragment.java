package com.ultragradeio.thecalckit.fragments;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ultragradeio.thecalckit.MainActivity;
import com.ultragradeio.thecalckit.R;
import com.ultragradeio.thecalckit.database.AppDatabase;
import com.ultragradeio.thecalckit.database.HistoryEntity;
import com.ultragradeio.thecalckit.databinding.FragmentBasicCalculatorBinding;

import java.util.Date;
import java.util.Locale;

public class BasicCalculatorFragment extends Fragment {

    private FragmentBasicCalculatorBinding binding;
    private AppDatabase db;
    private String calculatorName;
    private String currentResult = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBasicCalculatorBinding.inflate(inflater, container, false);
        db = AppDatabase.getDatabase(requireContext());

        if (getArguments() != null) {
            calculatorName = getArguments().getString("CALCULATOR_NAME", "Basic Calculator");
        } else {
            calculatorName = "Basic Calculator";
        }

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).getSupportActionBar().setTitle(calculatorName);
        }

        setupSpinner();
        setupClickListeners();

        return binding.getRoot();
    }

    private void setupSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(getContext(),
                R.array.operations_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerOperation.setAdapter(adapter);
    }

    private void setupClickListeners() {
        binding.btnCalculate.setOnClickListener(v -> calculate());
        binding.btnReset.setOnClickListener(v -> reset());
        binding.btnCopy.setOnClickListener(v -> copyResult());
        binding.btnShare.setOnClickListener(v -> shareResult());
    }

    private void calculate() {
        String num1Str = binding.editTextNumber1.getText().toString();
        String num2Str = binding.editTextNumber2.getText().toString();
        String operation = binding.spinnerOperation.getSelectedItem().toString();

        if (num1Str.isEmpty() || num2Str.isEmpty()) {
            Toast.makeText(getContext(), "Please enter both numbers", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double num1 = Double.parseDouble(num1Str);
            double num2 = Double.parseDouble(num2Str);
            double resultValue = 0.0;

            switch (operation) {
                case "+": resultValue = num1 + num2; break;
                case "-": resultValue = num1 - num2; break;
                case "*": resultValue = num1 * num2; break;
                case "/":
                    if (num2 == 0) {
                        Toast.makeText(getContext(), "Cannot divide by zero", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    resultValue = num1 / num2;
                    break;
            }

            currentResult = String.format(Locale.getDefault(), "%.2f", resultValue);
            String resultText = String.format(Locale.getDefault(), "%s %s %s = %s", num1Str, operation, num2Str, currentResult);
            binding.textResult.setText(resultText);
            binding.resultCard.setVisibility(View.VISIBLE);

            saveToHistory(resultText, currentResult);

        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Invalid number format", Toast.LENGTH_SHORT).show();
        }
    }

    private void reset() {
        binding.editTextNumber1.setText("");
        binding.editTextNumber2.setText("");
        binding.spinnerOperation.setSelection(0);
        binding.resultCard.setVisibility(View.GONE);
        currentResult = "";
        binding.editTextNumber1.requestFocus();
    }

    private void copyResult() {
        if (currentResult.isEmpty()) {
            Toast.makeText(getContext(), "No result to copy", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Copied Result", currentResult);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(getContext(), "Result copied to clipboard", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (currentResult.isEmpty()) {
            Toast.makeText(getContext(), "No result to share", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, "The calculated result is: " + currentResult);
        startActivity(Intent.createChooser(shareIntent, "Share Result Using"));
    }

    private void saveToHistory(String inputData, String result) {
        new Thread(() -> {
            HistoryEntity entity = new HistoryEntity();
            entity.calculatorName = calculatorName;
            entity.inputData = inputData;
            entity.result = result;
            entity.timestamp = new Date().getTime();
            db.historyDao().insert(entity);
        }).start();
    }
}
