package com.ultragradeio.thecalckit.fragments;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ultragradeio.thecalckit.MainActivity;
import com.ultragradeio.thecalckit.database.AppDatabase;
import com.ultragradeio.thecalckit.database.HistoryEntity;
import com.ultragradeio.thecalckit.databinding.FragmentBmiCalculatorBinding;

import java.util.Date;
import java.util.Locale;

public class BmiFragment extends Fragment {

    private FragmentBmiCalculatorBinding binding;
    private AppDatabase db;
    private String calculatorName;
    private String currentResult = "";
    private String currentCategory = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBmiCalculatorBinding.inflate(inflater, container, false);
        db = AppDatabase.getDatabase(requireContext());

        if (getArguments() != null) {
            calculatorName = getArguments().getString("CALCULATOR_NAME", "BMI Calculator");
        } else {
            calculatorName = "BMI Calculator";
        }

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).getSupportActionBar().setTitle(calculatorName);
        }

        setupClickListeners();

        return binding.getRoot();
    }

    private void setupClickListeners() {
        binding.btnCalculateBmi.setOnClickListener(v -> calculateBmi());
        binding.btnReset.setOnClickListener(v -> reset());
        binding.btnCopy.setOnClickListener(v -> copyResult());
        binding.btnShare.setOnClickListener(v -> shareResult());
    }

    private void calculateBmi() {
        String weightStr = binding.etWeight.getText().toString();
        String heightStr = binding.etHeight.getText().toString();

        if (weightStr.isEmpty() || heightStr.isEmpty()) {
            Toast.makeText(getContext(), "Please enter both weight and height", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            float weight = Float.parseFloat(weightStr);
            float height = Float.parseFloat(heightStr) / 100; // Convert cm to meters

            if (weight <= 0 || height <= 0) {
                Toast.makeText(getContext(), "Weight and height must be positive values", Toast.LENGTH_SHORT).show();
                return;
            }

            float bmi = weight / (height * height);
            currentCategory = getBmiCategory(bmi);
            currentResult = String.format(Locale.getDefault(), "%.2f", bmi);

            String resultText = "Your BMI is " + currentResult;
            binding.textResult.setText(resultText);
            binding.textResultCategory.setText(currentCategory);
            binding.resultCard.setVisibility(View.VISIBLE);

            saveToHistory(String.format("Weight: %s kg, Height: %s cm", weightStr, heightStr), resultText + " (" + currentCategory + ")");

        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Invalid number format", Toast.LENGTH_SHORT).show();
        }
    }

    private String getBmiCategory(float bmi) {
        if (bmi < 18.5) return "Underweight";
        if (bmi < 24.9) return "Normal Weight";
        if (bmi < 29.9) return "Overweight";
        return "Obesity";
    }

    private void reset() {
        binding.etWeight.setText("");
        binding.etHeight.setText("");
        binding.resultCard.setVisibility(View.GONE);
        currentResult = "";
        currentCategory = "";
        binding.etWeight.requestFocus();
    }

    private void copyResult() {
        if (currentResult.isEmpty()) {
            Toast.makeText(getContext(), "No result to copy", Toast.LENGTH_SHORT).show();
            return;
        }
        String textToCopy = "BMI: " + currentResult + " (" + currentCategory + ")";
        ClipboardManager clipboard = (ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Copied BMI Result", textToCopy);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(getContext(), "Result copied", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (currentResult.isEmpty()) {
            Toast.makeText(getContext(), "No result to share", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        String shareBody = "I calculated my BMI and the result is " + currentResult + " which is considered " + currentCategory + ".";
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareBody);
        startActivity(Intent.createChooser(shareIntent, "Share BMI Result"));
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