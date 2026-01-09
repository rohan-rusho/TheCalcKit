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
import com.ultragradeio.thecalckit.databinding.FragmentDiscountEmiCalculatorBinding;

import java.util.Date;
import java.util.Locale;

public class DiscountEmiFragment extends Fragment {

    private FragmentDiscountEmiCalculatorBinding binding;
    private AppDatabase db;
    private String calculatorName;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDiscountEmiCalculatorBinding.inflate(inflater, container, false);
        db = AppDatabase.getDatabase(requireContext());

        if (getArguments() != null) {
            calculatorName = getArguments().getString("CALCULATOR_NAME", "Discount Calculator");
        } else {
            calculatorName = "Discount Calculator";
        }

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).getSupportActionBar().setTitle(calculatorName);
        }

        binding.btnCalculateDiscount.setOnClickListener(v -> calculateDiscount());
        binding.btnCopy.setOnClickListener(v -> copyResult());
        binding.btnShare.setOnClickListener(v -> shareResult());
        binding.btnReset.setOnClickListener(v -> resetCalculator());

        return binding.getRoot();
    }

    private void calculateDiscount() {
        String priceStr = binding.etOriginalPrice.getText().toString();
        String discountStr = binding.etDiscountPercentage.getText().toString();

        if (priceStr.isEmpty() || discountStr.isEmpty()) {
            Toast.makeText(getContext(), "Please enter both price and discount", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double originalPrice = Double.parseDouble(priceStr);
            double discountPercent = Double.parseDouble(discountStr);

            if (originalPrice < 0 || discountPercent < 0) {
                Toast.makeText(getContext(), "Values cannot be negative", Toast.LENGTH_SHORT).show();
                return;
            }

            double savedAmount = (discountPercent / 100.0) * originalPrice;
            double finalPrice = originalPrice - savedAmount;

            String finalPriceText = String.format(Locale.getDefault(), "Final Price: %.2f", finalPrice);
            String savedText = String.format(Locale.getDefault(), "You Saved: %.2f", savedAmount);

            binding.tvFinalPrice.setText(finalPriceText);
            binding.tvYouSaved.setText(savedText);
            binding.resultCard.setVisibility(View.VISIBLE);

            saveToHistory(priceStr, discountStr, finalPriceText + ", " + savedText);

        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Invalid number format", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        String result = binding.tvFinalPrice.getText().toString() + "\n" + binding.tvYouSaved.getText().toString();
        ClipboardManager clipboard = (ClipboardManager) requireActivity().getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("discount-result", result);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(getContext(), "Result copied to clipboard", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        String result = binding.tvFinalPrice.getText().toString() + "\n" + binding.tvYouSaved.getText().toString();
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, result);
        startActivity(Intent.createChooser(shareIntent, "Share result via"));
    }

    private void resetCalculator() {
        binding.etOriginalPrice.setText("");
        binding.etDiscountPercentage.setText("");
        binding.resultCard.setVisibility(View.GONE);
        Toast.makeText(getContext(), "Calculator reset", Toast.LENGTH_SHORT).show();
    }


    private void saveToHistory(String price, String discount, String result) {
        new Thread(() -> {
            String inputData = String.format("Price: %s, Discount: %s%%", price, discount);
            HistoryEntity entity = new HistoryEntity();
            entity.calculatorName = calculatorName;
            entity.inputData = inputData;
            entity.result = result;
            entity.timestamp = new Date().getTime();
            db.historyDao().insert(entity);
        }).start();
    }
}