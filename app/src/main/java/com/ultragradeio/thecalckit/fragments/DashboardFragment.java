package com.ultragradeio.thecalckit.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ultragradeio.thecalckit.HistoryActivity;
import com.ultragradeio.thecalckit.MainActivity;
import com.ultragradeio.thecalckit.R;
import com.ultragradeio.thecalckit.databinding.FragmentDashboardBinding;

public class DashboardFragment extends Fragment implements View.OnClickListener {

    private FragmentDashboardBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // Set up click listeners on all calculator cards
        binding.cardBasic.setOnClickListener(this);
        binding.cardBmi.setOnClickListener(this);
        binding.cardPercentage.setOnClickListener(this);
        binding.cardAge.setOnClickListener(this);
        binding.cardEmi.setOnClickListener(this);
        binding.cardHistory.setOnClickListener(this);

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).getSupportActionBar().setTitle("Dashboard");
        }

        return root;
    }

    @Override
    public void onClick(View v) {
        String calculatorName = "";
        Fragment nextFragment = null;

        if (v.getId() == R.id.card_basic) {
            calculatorName = "Basic Calculator";
            nextFragment = new BasicCalculatorFragment();
        } else if (v.getId() == R.id.card_bmi) {
            calculatorName = "BMI Calculator";
            nextFragment = new BmiFragment();
        } else if (v.getId() == R.id.card_percentage) {
            calculatorName = "Percentage Calculator";
            nextFragment = new PercentageFragment();
        } else if (v.getId() == R.id.card_age) {
            calculatorName = "Age Calculator";
            nextFragment = new AgeFragment();
        } else if (v.getId() == R.id.card_emi) {
            calculatorName = "Discount/EMI Calculator";
            nextFragment = new DiscountEmiFragment();
        } else if (v.getId() == R.id.card_history) {
            Intent intent = new Intent(getActivity(), HistoryActivity.class);
            startActivity(intent);
            return; // No fragment to load, just start the activity
        }

        if (nextFragment != null && getActivity() instanceof MainActivity) {
            Bundle args = new Bundle();
            args.putString("CALCULATOR_NAME", calculatorName);
            nextFragment.setArguments(args);

            MainActivity mainActivity = (MainActivity) getActivity();
            mainActivity.loadFragment(nextFragment);
        } else {
            Toast.makeText(getContext(), "Error loading fragment.", Toast.LENGTH_SHORT).show();
        }
    }
}