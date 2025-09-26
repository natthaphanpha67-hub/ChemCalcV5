package com.example.chemcalc;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.DecimalFormat;

public class DilutionFormulaActivity extends AppCompatActivity {

    // --- 1. ประกาศตัวแปรตามสไตล์ของเฮีย ---
    private TextInputLayout tilM1, tilV1, tilM2, tilV2;
    private TextInputEditText etM1, etV1, etM2, etV2;
    private RadioGroup rgDilutionTarget;
    private TextView tvResultLabel, tvResultValue;
    private Button btnCalculate, btnClear;

    // Formatter for result display
    private static final DecimalFormat DF = new DecimalFormat("#,##0.####");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dilution_formula);

        // --- 2. เรียก initializeUI และ setupListeners ---
        initializeUI();
        setupListeners();

        // 3. ตั้งค่าการทำงานเริ่มต้น (ให้ M1 เป็นค่าเริ่มต้นตาม XML)
        updateInputFields(rgDilutionTarget.getCheckedRadioButtonId());
    }

    private void initializeUI() {
        tilM1 = findViewById(R.id.til_M1);
        etM1 = findViewById(R.id.et_M1);
        tilV1 = findViewById(R.id.til_V1);
        etV1 = findViewById(R.id.et_V1);
        tilM2 = findViewById(R.id.til_M2);
        etM2 = findViewById(R.id.et_M2);
        tilV2 = findViewById(R.id.til_V2);
        etV2 = findViewById(R.id.et_V2);

        rgDilutionTarget = findViewById(R.id.rg_dilution_target);

        tvResultLabel = findViewById(R.id.tv_result_label);
        tvResultValue = findViewById(R.id.tv_result_value);
        btnCalculate = findViewById(R.id.btn_calculate);
        btnClear = findViewById(R.id.btn_clear);
    }

    private void setupListeners() {
        // ตั้งค่า Listener เมื่อมีการเปลี่ยนตัวเลือกเป้าหมาย
        rgDilutionTarget.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                updateInputFields(checkedId);
            }
        });

        // ตั้งค่า Listener สำหรับปุ่ม
        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateDilution();
            }
        });

        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearAllInputs();
            }
        });
    }

    // --- 4. สร้างฟังก์ชัน updateInputFields และ setFieldState ให้เหมือนตัวอย่าง ---

    /**
     * ฟังก์ชันสำหรับปิด/เปิดช่องกรอกข้อมูลตามตัวแปรที่เลือกเป็นเป้าหมาย (Output)
     */
    private void updateInputFields(int checkedId) {
        boolean isM1Target = checkedId == R.id.rb_M1;
        boolean isV1Target = checkedId == R.id.rb_V1;
        boolean isM2Target = checkedId == R.id.rb_M2;
        boolean isV2Target = checkedId == R.id.rb_V2;

        setFieldState(tilM1, "M₁ ความเข้มข้นเริ่มต้น (mol/L)", "M₁ (ความเข้มข้นเริ่มต้น) - ผลลัพธ์", isM1Target);
        setFieldState(tilV1, "V₁ ปริมาตรเริ่มต้น", "V₁ (ปริมาตรเริ่มต้น) - ผลลัพธ์", isV1Target);
        setFieldState(tilM2, "M₂ ความเข้มข้นสุดท้าย (mol/L)", "M₂ (ความเข้มข้นสุดท้าย) - ผลลัพธ์", isM2Target);
        setFieldState(tilV2, "V₂ ปริมาตรสุดท้าย", "V₂ (ปริมาตรสุดท้าย) - ผลลัพธ์", isV2Target);

        // เคลียร์ค่าเก่าและรีเซ็ตผลลัพธ์ทุกครั้งที่เปลี่ยนตัวเลือก
        clearAllInputs();
    }

    /**
     * ฟังก์ชันช่วยในการตั้งค่าสถานะของ TextInputLayout และเคลียร์ค่าในช่องที่ถูก disable
     */
    private void setFieldState(TextInputLayout layout, String inputHint, String outputHint, boolean isTarget) {
        layout.setEnabled(!isTarget);
        layout.setHint(isTarget ? outputHint : inputHint);

        if (isTarget && layout.getEditText() != null) {
            layout.getEditText().setText("");
        }
    }


    /**
     * Main calculation logic for M1V1 = M2V2.
     */
    private void calculateDilution() {
        int targetId = rgDilutionTarget.getCheckedRadioButtonId();
        double result = 0.0;
        String resultUnit = "Unit";
        String resultLabel = "ผลลัพธ์คือ:";

        try {
            // อ่านค่าจากทุกช่อง
            Double m1Value = parseDouble(etM1.getText().toString());
            Double v1Value = parseDouble(etV1.getText().toString());
            Double m2Value = parseDouble(etM2.getText().toString());
            Double v2Value = parseDouble(etV2.getText().toString());

            // --- 5. เปลี่ยนมาใช้ if-else if และเช็คค่า null เหมือนในตัวอย่าง ---
            if (targetId == R.id.rb_M1) { // คำนวณหา M1
                if (v1Value == null || m2Value == null || v2Value == null)
                    throw new IllegalArgumentException("กรุณาป้อนค่า V₁, M₂, และ V₂");
                if (v1Value <= 0)
                    throw new IllegalArgumentException("V₁ (ปริมาตรเริ่มต้น) ต้องไม่เป็นศูนย์หรือติดลบ");

                result = (m2Value * v2Value) / v1Value;
                resultUnit = "mol/L";
                resultLabel = "ความเข้มข้นเริ่มต้น (M₁) คือ:";

            } else if (targetId == R.id.rb_V1) { // คำนวณหา V1
                if (m1Value == null || m2Value == null || v2Value == null)
                    throw new IllegalArgumentException("กรุณาป้อนค่า M₁, M₂, และ V₂");
                if (m1Value <= 0)
                    throw new IllegalArgumentException("M₁ (ความเข้มข้นเริ่มต้น) ต้องไม่เป็นศูนย์หรือติดลบ");

                result = (m2Value * v2Value) / m1Value;
                resultUnit = "(หน่วยเดียวกับ V₂)"; // หน่วยปริมาตรเหมือนกับอีกฝั่ง
                resultLabel = "ปริมาตรเริ่มต้น (V₁) คือ:";

            } else if (targetId == R.id.rb_M2) { // คำนวณหา M2
                if (m1Value == null || v1Value == null || v2Value == null)
                    throw new IllegalArgumentException("กรุณาป้อนค่า M₁, V₁, และ V₂");
                if (v2Value <= 0)
                    throw new IllegalArgumentException("V₂ (ปริมาตรสุดท้าย) ต้องไม่เป็นศูนย์หรือติดลบ");

                result = (m1Value * v1Value) / v2Value;
                resultUnit = "mol/L";
                resultLabel = "ความเข้มข้นสุดท้าย (M₂) คือ:";

            } else if (targetId == R.id.rb_V2) { // คำนวณหา V2
                if (m1Value == null || v1Value == null || m2Value == null)
                    throw new IllegalArgumentException("กรุณาป้อนค่า M₁, V₁, และ M₂");
                if (m2Value <= 0)
                    throw new IllegalArgumentException("M₂ (ความเข้มข้นสุดท้าย) ต้องไม่เป็นศูนย์หรือติดลบ");

                result = (m1Value * v1Value) / m2Value;
                resultUnit = "(หน่วยเดียวกับ V₁)"; // หน่วยปริมาตรเหมือนกับอีกฝั่ง
                resultLabel = "ปริมาตรสุดท้าย (V₂) คือ:";

            } else {
                Toast.makeText(this, "กรุณาเลือกตัวแปรเป้าหมาย", Toast.LENGTH_SHORT).show();
                return;
            }

            // แสดงผลลัพธ์
            tvResultLabel.setText(resultLabel);
            tvResultValue.setText(DF.format(result) + " " + resultUnit);

        } catch (IllegalArgumentException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
            tvResultValue.setText("ERROR");
        } catch (Exception e) {
            Toast.makeText(this, "เกิดข้อผิดพลาด: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            tvResultValue.setText("ERROR");
        }
    }

    /**
     * ฟังก์ชันสำหรับล้างข้อมูลในช่อง Input ทั้งหมด และรีเซ็ตผลลัพธ์
     */
    private void clearAllInputs() {
        etM1.setText("");
        etV1.setText("");
        etM2.setText("");
        etV2.setText("");

        tvResultLabel.setText("ผลลัพธ์จะปรากฏที่นี่");
        tvResultValue.setText("0.00 Unit");
    }

    /**
     * ฟังก์ชันช่วยในการแปลง String เป็น Double (เหมือนในตัวอย่าง)
     */
    private Double parseDouble(String value) {
        if (TextUtils.isEmpty(value) || value.equals(".") || value.equals("-")) {
            return null;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
