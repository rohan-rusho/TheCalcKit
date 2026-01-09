package com.ultragradeio.thecalckit.fragments;

import android.app.DatePickerDialog;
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
import com.ultragradeio.thecalckit.databinding.FragmentAgeCalculatorBinding;

import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.time.LocalDate;
import java.time.Period;

public class AgeFragment extends Fragment {

    private FragmentAgeCalculatorBinding binding;
    private AppDatabase db;
    private String calculatorName;
    private Calendar selectedBirthDate;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAgeCalculatorBinding.inflate(inflater, container, false);
        db = AppDatabase.getDatabase(requireContext());
        selectedBirthDate = Calendar.getInstance();

        if (getArguments() != null) {
            calculatorName = getArguments().getString("CALCULATOR_NAME", "Age Calculator");
        } else {
            calculatorName = "Age Calculator";
        }

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).getSupportActionBar().setTitle(calculatorName);
        }

        binding.etDob.setOnClickListener(v -> showDatePickerDialog());
        binding.btnCalculateAge.setOnClickListener(v -> calculateAge());

        return binding.getRoot();
    }

    private void showDatePickerDialog() {
        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(getContext(), (view, year1, monthOfYear, dayOfMonth) -> {
            selectedBirthDate.set(year1, monthOfYear, dayOfMonth);
            String formattedDate = String.format(Locale.getDefault(), "%d/%d/%d", dayOfMonth, monthOfYear + 1, year1);
            binding.etDob.setText(formattedDate);
        }, year, month, day);

        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis()); // Cannot be born in the future
        datePickerDialog.show();
    }

    private void calculateAge() {
        if (binding.etDob.getText().toString().isEmpty()) {
            Toast.makeText(getContext(), "Please select a date of birth", Toast.LENGTH_SHORT).show();
            return;
        }

        LocalDate today = LocalDate.now();
        LocalDate birthday = LocalDate.of(selectedBirthDate.get(Calendar.YEAR), selectedBirthDate.get(Calendar.MONTH) + 1, selectedBirthDate.get(Calendar.DAY_OF_MONTH));

        Period period = Period.between(birthday, today);

        String resultText = String.format(Locale.getDefault(), "%d years, %d months, and %d days",
                period.getYears(), period.getMonths(), period.getDays());

        binding.textAgeResult.setText(resultText);
        binding.resultCard.setVisibility(View.VISIBLE);

        saveToHistory(binding.etDob.getText().toString(), resultText);
    }

    private void saveToHistory(String dob, String result) {
        new Thread(() -> {
            String inputData = "Date of Birth: " + dob;
            HistoryEntity entity = new HistoryEntity();
            entity.calculatorName = calculatorName;
            entity.inputData = inputData;
            entity.result = result;
            entity.timestamp = new Date().getTime();
            db.historyDao().insert(entity);
        }).start();
    }
}