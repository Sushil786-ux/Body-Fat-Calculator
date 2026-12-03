package com.example.bodyfatcalculator;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    Spinner spGender;

    EditText etAge, etHeight, etWeight;
    EditText etWaist, etNeck, etHip;

    LinearLayout hipLayout;

    Button btnCalculate, btnReset;

    TextView tvBodyFat, tvCategory;
    TextView tvFatMass, tvLeanMass;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        spGender = findViewById(R.id.spGender);

        etAge = findViewById(R.id.etAge);
        etHeight = findViewById(R.id.etHeight);
        etWeight = findViewById(R.id.etWeight);

        etWaist = findViewById(R.id.etWaist);
        etNeck = findViewById(R.id.etNeck);
        etHip = findViewById(R.id.etHip);

        hipLayout = findViewById(R.id.hipLayout);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnReset = findViewById(R.id.btnReset);

        tvBodyFat = findViewById(R.id.tvBodyFat);
        tvCategory = findViewById(R.id.tvCategory);
        tvFatMass = findViewById(R.id.tvFatMass);
        tvLeanMass = findViewById(R.id.tvLeanMass);

        // Gender Spinner
        String[] genders = {"Male", "Female"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                genders
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spGender.setAdapter(adapter);

        spGender.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        if (position == 1) {
                            hipLayout.setVisibility(View.VISIBLE);
                        } else {
                            hipLayout.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {
                    }
                }
        );
        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                calculateBodyFat();
            }
        });
        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                resetCalculator();
            }
        });
    }

    private void calculateBodyFat() {
        String ageText = etAge.getText().toString().trim();
        String heightText = etHeight.getText().toString().trim();
        String weightText = etWeight.getText().toString().trim();
        String waistText = etWaist.getText().toString().trim();
        String neckText = etNeck.getText().toString().trim();

        if (ageText.isEmpty()) {
            etAge.setError("Enter age");
            return;
        }

        if (heightText.isEmpty()) {
            etHeight.setError("Enter height");
            return;
        }

        if (weightText.isEmpty()) {
            etWeight.setError("Enter weight");
            return;
        }

        if (waistText.isEmpty()) {
            etWaist.setError("Enter waist measurement");
            return;
        }

        if (neckText.isEmpty()) {
            etNeck.setError("Enter neck measurement");
            return;
        }

        boolean isFemale = spGender.getSelectedItemPosition() == 1;

        String hipText = etHip.getText().toString().trim();

        if (isFemale && hipText.isEmpty()) {
            etHip.setError("Enter hip measurement");
            return;
        }

        double age, height, weight, waist, neck, hip = 0;

        try {

            age = Double.parseDouble(ageText);
            height = Double.parseDouble(heightText);
            weight = Double.parseDouble(weightText);
            waist = Double.parseDouble(waistText);
            neck = Double.parseDouble(neckText);

            if (isFemale) {
                hip = Double.parseDouble(hipText);
            }

        } catch (NumberFormatException e) {

            Toast.makeText(
                    this,
                    "Please enter valid numbers",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (!Double.isFinite(age) ||
                !Double.isFinite(height) ||
                !Double.isFinite(weight) ||
                !Double.isFinite(waist) ||
                !Double.isFinite(neck) ||
                !Double.isFinite(hip) ||
                age < 18 || age > 100 ||
                height <= 0 || height > 300 ||
                weight <= 0 || weight > 500 ||
                waist <= 0 || neck <= 0 ||
                waist > 300 || neck > 100 ||
                (isFemale && (hip <= 0 || hip > 300))) {

            Toast.makeText(
                    this,
                    "Please enter valid measurements. Age must be 18-100.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        // US Navy formula uses inches
        double waistInches = waist / 2.54;
        double neckInches = neck / 2.54;
        double heightInches = height / 2.54;
        double hipInches = hip / 2.54;

        double bodyFat;

        if (!isFemale) {

            double difference = waistInches - neckInches;

            if (difference <= 0) {
                etWaist.setError("Waist must be greater than neck");
                return;
            }

            bodyFat = 86.010 * Math.log10(difference)
                    - 70.041 * Math.log10(heightInches)
                    + 36.76;

        } else {

            double difference = waistInches
                    + hipInches
                    - neckInches;

            if (difference <= 0) {
                etHip.setError("Invalid waist, hip and neck measurements");
                return;
            }

            bodyFat = 163.205 * Math.log10(difference)
                    - 97.684 * Math.log10(heightInches)
                    - 78.387;
        }

        if (!Double.isFinite(bodyFat) ||
                bodyFat <= 0 || bodyFat >= 75) {

            Toast.makeText(
                    this,
                    "Unable to calculate. Please check measurements.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        // Calculate fat mass and lean mass
        double fatMass = weight * bodyFat / 100.0;

        double leanMass = weight - fatMass;

        String category = getBodyFatCategory(bodyFat, isFemale);

        // Display Results
        tvBodyFat.setText(
                String.format(
                        Locale.getDefault(),
                        "Body Fat: %.2f%%",
                        bodyFat
                )
        );

        tvCategory.setText("Category: " + category);

        tvFatMass.setText(
                String.format(
                        Locale.getDefault(),
                        "Fat Mass: %.2f kg",
                        fatMass
                )
        );

        tvLeanMass.setText(
                String.format(
                        Locale.getDefault(),
                        "Lean Body Mass: %.2f kg",
                        leanMass
                )
        );

        Toast.makeText(
                this,
                "Body Fat Calculated Successfully",
                Toast.LENGTH_SHORT
        ).show();
    }

    private String getBodyFatCategory(
            double bodyFat,
            boolean isFemale) {

        if (!isFemale) {

            if (bodyFat < 6) {
                return "Very Low";
            } else if (bodyFat < 14) {
                return "Athletic";
            } else if (bodyFat < 18) {
                return "Fitness";
            } else if (bodyFat < 25) {
                return "Average";
            } else {
                return "High";
            }

        } else {

            if (bodyFat < 14) {
                return "Very Low";
            } else if (bodyFat < 21) {
                return "Athletic";
            } else if (bodyFat < 25) {
                return "Fitness";
            } else if (bodyFat < 32) {
                return "Average";
            } else {
                return "High";
            }
        }
    }

    private void resetCalculator() {
        etAge.setText("");
        etHeight.setText("");
        etWeight.setText("");
        etWaist.setText("");
        etNeck.setText("");
        etHip.setText("");

        spGender.setSelection(0);

        tvBodyFat.setText("Body Fat: -- %");
        tvCategory.setText("Category: --");
        tvFatMass.setText("Fat Mass: -- kg");
        tvLeanMass.setText("Lean Body Mass: -- kg");

        Toast.makeText(
                this,
                "Calculator Reset",
                Toast.LENGTH_SHORT
        ).show();
    }
}