package com.example.unitconverter;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import java.util.Locale;

public class WeightFragment extends Fragment {

    private EditText inputValue;
    private Spinner fromUnitSpinner, toUnitSpinner;
    private TextView resultText;

    // Faktor konversi ke gram (satuan dasar)
    private final double[] weightFactors = {
            1000,   // kg
            100,    // hg
            10,     // dag
            1,      // g
            0.1,    // dg
            0.01,   // cg
            0.001   // mg
    };

    private final String[] weightUnits = {
            "Kilogram (kg)", "Hektogram (hg)", "Dekagram (dag)",
            "Gram (g)", "Desigram (dg)", "Centigram (cg)", "Miligram (mg)"
    };

    public WeightFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_weight, container, false);

        // Inisialisasi komponen UI
        inputValue = view.findViewById(R.id.input_value);
        fromUnitSpinner = view.findViewById(R.id.from_unit_spinner);
        toUnitSpinner = view.findViewById(R.id.to_unit_spinner);
        resultText = view.findViewById(R.id.result_text);

        // Setup spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                weightUnits
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        fromUnitSpinner.setAdapter(adapter);
        toUnitSpinner.setAdapter(adapter);

        // Set default selection
        fromUnitSpinner.setSelection(0); // Kilogram
        toUnitSpinner.setSelection(3);   // Gram

        // Tambahkan listener
        inputValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                convertWeight();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        fromUnitSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                convertWeight();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        toUnitSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                convertWeight();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        return view;
    }

    private void convertWeight() {
        String inputStr = inputValue.getText().toString().trim();

        if (inputStr.isEmpty()) {
            resultText.setText("Hasil konversi akan muncul di sini");
            return;
        }

        try {
            double value = Double.parseDouble(inputStr);
            int fromIndex = fromUnitSpinner.getSelectedItemPosition();
            int toIndex = toUnitSpinner.getSelectedItemPosition();

            // Konversi ke gram dulu
            double valueInGrams = value * weightFactors[fromIndex];

            // Konversi dari gram ke satuan tujuan
            double result = valueInGrams / weightFactors[toIndex];

            // Format output
            String resultStr;
            if (Math.abs(result) >= 1_000_000 || (Math.abs(result) < 0.001 && result != 0)) {
                resultStr = String.format(Locale.US, "%.4e", result);
            } else {
                resultStr = String.format(Locale.US, "%.6f", result);
                // Hapus trailing zero
                resultStr = resultStr.replaceAll("0*$", "").replaceAll("\\.$", "");
            }

            String fromUnit = weightUnits[fromIndex].substring(weightUnits[fromIndex].indexOf("(") + 1,
                    weightUnits[fromIndex].indexOf(")"));
            String toUnit = weightUnits[toIndex].substring(weightUnits[toIndex].indexOf("(") + 1,
                    weightUnits[toIndex].indexOf(")"));

            resultText.setText(String.format("%s %s = %s %s",
                    formatNumber(value), fromUnit, resultStr, toUnit));

        } catch (NumberFormatException e) {
            resultText.setText("Masukkan angka yang valid");
        }
    }

    private String formatNumber(double num) {
        if (num == (long) num) {
            return String.format(Locale.US, "%d", (long) num);
        } else {
            return String.format(Locale.US, "%s", num);
        }
    }
}