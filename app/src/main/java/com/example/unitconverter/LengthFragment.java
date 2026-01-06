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

public class LengthFragment extends Fragment {

    private EditText inputValue;
    private Spinner fromUnitSpinner, toUnitSpinner;
    private TextView resultText;

    // Faktor konversi ke meter (satuan dasar)
    private final double[] lengthFactors = {
            1000,   // km
            100,    // hm
            10,     // dam
            1,      // m
            0.1,    // dm
            0.01,   // cm
            0.001   // mm
    };

    private final String[] lengthUnits = {
            "Kilometer (km)", "Hektometer (hm)", "Dekameter (dam)",
            "Meter (m)", "Desimeter (dm)", "Centimeter (cm)", "Milimeter (mm)"
    };

    public LengthFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_length, container, false);

        // Inisialisasi komponen UI
        inputValue = view.findViewById(R.id.input_value);
        fromUnitSpinner = view.findViewById(R.id.from_unit_spinner);
        toUnitSpinner = view.findViewById(R.id.to_unit_spinner);
        resultText = view.findViewById(R.id.result_text);

        // Setup spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                lengthUnits
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        fromUnitSpinner.setAdapter(adapter);
        toUnitSpinner.setAdapter(adapter);

        // Set default selection
        fromUnitSpinner.setSelection(3); // Meter
        toUnitSpinner.setSelection(6);   // Milimeter

        // Tambahkan listener
        inputValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                convertLength();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        fromUnitSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                convertLength();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        toUnitSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                convertLength();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        return view;
    }

    private void convertLength() {
        String inputStr = inputValue.getText().toString().trim();

        if (inputStr.isEmpty()) {
            resultText.setText("Hasil konversi akan muncul di sini");
            return;
        }

        try {
            double value = Double.parseDouble(inputStr);
            int fromIndex = fromUnitSpinner.getSelectedItemPosition();
            int toIndex = toUnitSpinner.getSelectedItemPosition();

            // Konversi ke meter dulu
            double valueInMeters = value * lengthFactors[fromIndex];

            // Konversi dari meter ke satuan tujuan
            double result = valueInMeters / lengthFactors[toIndex];

            // Format output
            String resultStr;
            if (Math.abs(result) >= 1_000_000 || (Math.abs(result) < 0.001 && result != 0)) {
                resultStr = String.format(Locale.US, "%.4e", result);
            } else {
                resultStr = String.format(Locale.US, "%.6f", result);
                // Hapus trailing zero
                resultStr = resultStr.replaceAll("0*$", "").replaceAll("\\.$", "");
            }

            String fromUnit = lengthUnits[fromIndex].substring(lengthUnits[fromIndex].indexOf("(") + 1,
                    lengthUnits[fromIndex].indexOf(")"));
            String toUnit = lengthUnits[toIndex].substring(lengthUnits[toIndex].indexOf("(") + 1,
                    lengthUnits[toIndex].indexOf(")"));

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