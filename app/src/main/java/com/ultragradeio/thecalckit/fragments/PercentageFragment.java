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
import com.ultragradeio.thecalckit.databinding.FragmentPercentageCalculatorBinding;

import java.util.Date;
import java.util.Locale;

public class PercentageFragment extends Fragment {

    private FragmentPercentageCalculatorBinding binding;
    private AppDatabase db;
    private String calculatorName;
    private String currentResult = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPercentageCalculatorBinding.inflate(inflater, container, false);
        db = AppDatabase.getDatabase(requireContext());

        if (getArguments() != null) {
            calculatorName = getArguments().getString("CALCULATOR_NAME", "Percentage Calculator");
        } else {
            calculatorName = "Percentage Calculator";
        }

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).getSupportActionBar().setTitle(calculatorName);
        }

        setupClickListeners();

        return binding.getRoot();
    }

    private void setupClickListeners() {
        binding.btnCalculatePercentage.setOnClickListener(v -> calculatePercentage());
        binding.btnReset.setOnClickListener(v -> reset());
        binding.btnCopy.setOnClickListener(v -> copyResult());
        binding.btnShare.setOnClickListener(v -> shareResult());
    }

    private void calculatePercentage() {
        String percentageStr = binding.etPercentage.getText().toString();
        String totalNumberStr = binding.etTotalNumber.getText().toString();

        if (percentageStr.isEmpty() || totalNumberStr.isEmpty()) {
            Toast.makeText(getContext(), "Please enter both fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double percentage = Double.parseDouble(percentageStr);
            double totalNumber = Double.parseDouble(totalNumberStr);

            double resultValue = (percentage / 100.0) * totalNumber;
            currentResult = String.format(Locale.getDefault(), "%.2f", resultValue);

            String resultText = String.format(Locale.getDefault(), "%.2f%% of %.2f = %s", percentage, totalNumber, currentResult);
            binding.textResult.setText(resultText);
            binding.resultCard.setVisibility(View.VISIBLE);

            saveToHistory(String.format("Calc %s%% of %s", percentageStr, totalNumberStr), currentResult);

        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Invalid number format", Toast.LENGTH_SHORT).show();
        }
    }

    private void reset() {
        binding.etPercentage.setText("");
        binding.etTotalNumber.setText("");
        binding.resultCard.setVisibility(View.GONE);
        currentResult = "";
        binding.etPercentage.requestFocus();
    }

    private void copyResult() {
        if (currentResult.isEmpty()) {
            Toast.makeText(getContext(), "No result to copy", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Copied Result", currentResult);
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
        String shareBody = "The calculated percentage is: " + currentResult;
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareBody);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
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