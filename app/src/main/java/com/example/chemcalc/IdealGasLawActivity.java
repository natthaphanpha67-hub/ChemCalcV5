package com.example.chemcalc;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.text.DecimalFormat;

public class IdealGasLawActivity extends AppCompatActivity {

    // --- 1. ประกาศตัวแปรตามสไตล์ของเฮีย ---
    // UI Elements
    private RadioGroup rgCalculationTarget;
    private TextInputLayout tilP, tilV, tiln, tilT;
    private TextInputEditText etP, etV, etn, etT;
    private Button btnCalculate, btnClear;
    private TextView tvResultLabel, tvResultValue;

    // Constants
    private static final double R_CONST = 0.0821; // L·atm/(mol·K)
    private static final DecimalFormat DF = new DecimalFormat("0.####");


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ideal_gas_law);

        // --- 2. เรียก initializeUI และ setupListeners (เหมือนเดิม) ---
        initializeUI();
        setupListeners();

        // 3. ตั้งค่าการทำงานเริ่มต้น (ให้ P เป็นค่าเริ่มต้นตาม XML)
        updateInputFields(rgCalculationTarget.getCheckedRadioButtonId());
    }

    private void initializeUI() {
        btnCalculate = findViewById(R.id.btn_calculate);
        btnClear = findViewById(R.id.btn_clear);
        rgCalculationTarget = findViewById(R.id.rg_calculation_target);

        tilP = findViewById(R.id.til_P);
        tilV = findViewById(R.id.til_V);
        tiln = findViewById(R.id.til_n);
        tilT = findViewById(R.id.til_T);

        etP = findViewById(R.id.et_P);
        etV = findViewById(R.id.et_V);
        etn = findViewById(R.id.et_n);
        etT = findViewById(R.id.et_T);

        tvResultLabel = findViewById(R.id.tv_result_label);
        tvResultValue = findViewById(R.id.tv_result_value);
    }

    private void setupListeners() {
        // ตั้งค่า Listener เมื่อมีการเปลี่ยนตัวเลือกเป้าหมาย
        rgCalculationTarget.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                updateInputFields(checkedId);
                // ไม่ต้อง clearInputs() ที่นี่ เพราะ updateInputFields จะจัดการเคลียร์ช่องที่ disable ให้แล้ว
            }
        });

        // ตั้งค่า Listener สำหรับปุ่ม
        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateIdealGasLaw();
            }
        });

        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearAllInputs();
            }
        });
    }

    // --- 4. สร้างฟังก์ชัน updateInputFields และ setFieldState ให้เหมือนตัวอย่างเป๊ะๆ ---

    /**
     * ฟังก์ชันสำหรับปิด/เปิดช่องกรอกข้อมูลตามตัวแปรที่เลือกเป็นเป้าหมาย (Output)
     */
    private void updateInputFields(int checkedId) {
        // ตรวจสอบว่า RadioButton ไหนถูกเลือก
        boolean isPTarget = checkedId == R.id.rb_P;
        boolean isVTarget = checkedId == R.id.rb_V;
        boolean isnTarget = checkedId == R.id.rb_n;
        boolean isTTarget = checkedId == R.id.rb_T;

        // เรียกใช้ฟังก์ชัน setFieldState เพื่อตั้งค่าแต่ละช่อง
        setFieldState(tilP, "P: ความดัน (atm)", "P (ความดัน) - ผลลัพธ์", isPTarget);
        setFieldState(tilV, "V: ปริมาตร (L)", "V (ปริมาตร) - ผลลัพธ์", isVTarget);
        setFieldState(tiln, "n: จำนวนโมล (mol)", "n (จำนวนโมล) - ผลลัพธ์", isnTarget);
        setFieldState(tilT, "T: อุณหภูมิ (K)", "T (อุณหภูมิ) - ผลลัพธ์", isTTarget);

        // เคลียร์ค่าเก่าและรีเซ็ตผลลัพธ์ทุกครั้งที่เปลี่ยนตัวเลือก
        clearAllInputs();
    }

    /**
     * ฟังก์ชันช่วยในการตั้งค่าสถานะของ TextInputLayout และเคลียร์ค่าในช่องที่ถูก disable
     */
    private void setFieldState(TextInputLayout layout, String inputHint, String outputHint, boolean isTarget) {
        layout.setEnabled(!isTarget); // ถ้าเป็น Target ให้ disable, ถ้าไม่ใช่ ให้ enable
        layout.setHint(isTarget ? outputHint : inputHint); // เปลี่ยน Hint ตามสถานะ

        if (isTarget && layout.getEditText() != null) {
            layout.getEditText().setText(""); // เคลียร์ค่าในช่องที่เป็นเป้าหมาย (Output)
        }
    }

    /**
     * ฟังก์ชันหลักในการคำนวณกฎของก๊าซในอุดมคติ
     */
    private void calculateIdealGasLaw() {
        int targetId = rgCalculationTarget.getCheckedRadioButtonId();
        double result = 0.0;
        String resultUnit = "Unit";
        String resultLabel = "ผลลัพธ์คือ:";

        try {
            // อ่านค่าจากทุกช่อง (จะ trả về null ถ้าช่องนั้นว่าง)
            Double pValue = parseDouble(etP.getText().toString());
            Double vValue = parseDouble(etV.getText().toString());
            Double nValue = parseDouble(etn.getText().toString());
            Double tValue = parseDouble(etT.getText().toString());

            // --- 5. เปลี่ยนมาใช้ if-else if และเช็คค่า null เหมือนในตัวอย่าง ---
            if (targetId == R.id.rb_P) { // คำนวณหา P
                if (nValue == null || tValue == null || vValue == null)
                    throw new IllegalArgumentException("กรุณาป้อนค่า n, T, และ V");
                if (vValue <= 0)
                    throw new IllegalArgumentException("V (ปริมาตร) ต้องไม่เป็นศูนย์หรือติดลบ");

                result = (nValue * R_CONST * tValue) / vValue;
                resultUnit = "atm";
                resultLabel = "ความดัน (P) คือ:";

            } else if (targetId == R.id.rb_V) { // คำนวณหา V
                if (pValue == null || nValue == null || tValue == null)
                    throw new IllegalArgumentException("กรุณาป้อนค่า P, n, และ T");
                if (pValue <= 0)
                    throw new IllegalArgumentException("P (ความดัน) ต้องไม่เป็นศูนย์หรือติดลบ");

                result = (nValue * R_CONST * tValue) / pValue;
                resultUnit = "L";
                resultLabel = "ปริมาตร (V) คือ:";

            } else if (targetId == R.id.rb_n) { // คำนวณหา n
                if (pValue == null || vValue == null || tValue == null)
                    throw new IllegalArgumentException("กรุณาป้อนค่า P, V, และ T");
                if (tValue <= 0)
                    throw new IllegalArgumentException("T (อุณหภูมิ) ต้องไม่เป็นศูนย์หรือติดลบ");

                result = (pValue * vValue) / (R_CONST * tValue);
                resultUnit = "mol";
                resultLabel = "จำนวนโมล (n) คือ:";

            } else if (targetId == R.id.rb_T) { // คำนวณหา T
                if (pValue == null || vValue == null || nValue == null)
                    throw new IllegalArgumentException("กรุณาป้อนค่า P, V, และ n");
                if (nValue <= 0)
                    throw new IllegalArgumentException("n (จำนวนโมล) ต้องไม่เป็นศูนย์หรือติดลบ");

                result = (pValue * vValue) / (nValue * R_CONST);
                resultUnit = "K";
                resultLabel = "อุณหภูมิ (T) คือ:";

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
        etP.setText("");
        etV.setText("");
        etn.setText("");
        etT.setText("");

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

