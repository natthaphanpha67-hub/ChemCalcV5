package com.example.chemcalc;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputLayout;
import java.text.DecimalFormat;

public class MainFormulaActivity extends AppCompatActivity {

    // Input fields
    private EditText etM, etn, etV;
    private TextInputLayout tilM, tilN, tilV;
    private RadioGroup rgCalculationTarget;
    private Button btnCalculate, btnClear;
    private TextView tvResultLabel, tvResultValue;

    // Formatting
    private static final DecimalFormat DF = new DecimalFormat("0.0000");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // กำหนด Layout สำหรับกิจกรรมนี้ (Activity)
        setContentView(R.layout.activity_main_formula); // ใช้ Layout ที่สร้างไว้

        // 1. Initialise UI components
        rgCalculationTarget = findViewById(R.id.rg_calculation_target);
        btnCalculate = findViewById(R.id.btn_calculate);
        btnClear = findViewById(R.id.btn_clear);
        tvResultLabel = findViewById(R.id.tv_result_label);
        tvResultValue = findViewById(R.id.tv_result_value);

        tilM = findViewById(R.id.til_M);
        tilN = findViewById(R.id.til_n);
        tilV = findViewById(R.id.til_V);

        etM = findViewById(R.id.et_M);
        etn = findViewById(R.id.et_n);
        etV = findViewById(R.id.et_V);

        // 2. Set Listeners
        rgCalculationTarget.setOnCheckedChangeListener((group, checkedId) -> updateInputFields(checkedId));
        btnCalculate.setOnClickListener(v -> calculateMolarity());
        btnClear.setOnClickListener(v -> clearAllInputs());

        // 3. Initial state setup
        updateInputFields(rgCalculationTarget.getCheckedRadioButtonId());
        clearAllInputs();
    }

    /**
     * Updates which input fields are enabled/disabled based on the selected output variable.
     * @param checkedId The ID of the selected RadioButton (rb_M, rb_n, or rb_V).
     */
    private void updateInputFields(int checkedId) {
        // Reset all fields to enabled first
        tilM.setEnabled(true);
        tilN.setEnabled(true);
        tilV.setEnabled(true);

        // Disable the input field corresponding to the target variable
        if (checkedId == R.id.rb_M) {
            tilM.setEnabled(false);
            etM.setText(""); // Clear the output field
        } else if (checkedId == R.id.rb_n) {
            tilN.setEnabled(false);
            etn.setText("");
        } else if (checkedId == R.id.rb_V) {
            tilV.setEnabled(false);
            etV.setText("");
        }
        // Clear previous result
        clearResultDisplay();
    }

    /**
     * Attempts to parse a string to a double. Shows an error if parsing fails or input is empty/zero.
     * @param inputField The TextInputLayout containing the input.
     * @param inputName The Thai name of the variable (for error message).
     * @return The parsed double value, or null if validation fails.
     */
    private Double validateAndGetInput(TextInputLayout inputField, String inputName) {
        String inputStr = inputField.getEditText().getText().toString().trim();
        inputField.setError(null); // Clear previous error

        if (inputStr.isEmpty()) {
            inputField.setError("โปรดกรอกค่า " + inputName);
            return null;
        }
        try {
            double value = Double.parseDouble(inputStr);
            if (value <= 0) {
                inputField.setError(inputName + " ต้องมีค่าเป็นบวก");
                return null;
            }
            return value;
        } catch (NumberFormatException e) {
            inputField.setError("โปรดกรอกค่า " + inputName + " เป็นตัวเลขที่ถูกต้อง");
            return null;
        }
    }

    /**
     * Performs the Molarity calculation based on the selected target.
     */
    private void calculateMolarity() {
        int checkedId = rgCalculationTarget.getCheckedRadioButtonId();
        Double M = null;
        Double n = null;
        Double V = null;
        double result = 0;
        String unit = "";
        boolean valid = true;

        // 1. Validate required inputs based on target
        if (checkedId == R.id.rb_M) { // Calculate M = n / V
            n = validateAndGetInput(tilN, "จำนวนโมล (n)");
            V = validateAndGetInput(tilV, "ปริมาตร (V)");
            if (n == null || V == null) valid = false;
        } else if (checkedId == R.id.rb_n) { // Calculate n = M * V
            M = validateAndGetInput(tilM, "ความเข้มข้น (M)");
            V = validateAndGetInput(tilV, "ปริมาตร (V)");
            if (M == null || V == null) valid = false;
        } else if (checkedId == R.id.rb_V) { // Calculate V = n / M
            n = validateAndGetInput(tilN, "จำนวนโมล (n)");
            M = validateAndGetInput(tilM, "ความเข้มข้น (M)");
            if (n == null || M == null) valid = false;
        }

        if (!valid) {
            // Stop calculation if any required field is invalid or missing
            clearResultDisplay();
            return;
        }

        // 2. Perform calculation
        if (checkedId == R.id.rb_M) {
            // M = n / V
            result = n / V;
            unit = "M (mol/L)";
            tvResultLabel.setText("ผลลัพธ์: ความเข้มข้นโมลาร์ (M)");
        } else if (checkedId == R.id.rb_n) {
            // n = M * V
            result = M * V;
            unit = "mol";
            tvResultLabel.setText("ผลลัพธ์: จำนวนโมล (n)");
        } else if (checkedId == R.id.rb_V) {
            // V = n / M
            result = n / M;
            unit = "L (dm³)";
            tvResultLabel.setText("ผลลัพธ์: ปริมาตร (V)");
        }

        // 3. Display result
        tvResultValue.setText(DF.format(result) + " " + unit);
    }

    /**
     * Clears the result display area.
     */
    private void clearResultDisplay() {
        tvResultLabel.setText("ผลลัพธ์จะปรากฏที่นี่");
        tvResultValue.setText("0.00 Unit");
    }

    /**
     * Clears all input fields and resets the result area.
     */
    private void clearAllInputs() {
        etM.setText("");
        etn.setText("");
        etV.setText("");
        tilM.setError(null);
        tilN.setError(null);
        tilV.setError(null);
        clearResultDisplay();
        // Re-apply the disable state for the current checked radio button
        updateInputFields(rgCalculationTarget.getCheckedRadioButtonId());
    }
}
