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

public class MolarityDefinitionActivity extends AppCompatActivity {

    // --- 1. ประกาศตัวแปรตามสไตล์ของเฮีย ---
    private RadioGroup rgCalculationTarget;
    private TextView tvResultLabel, tvResultValue;
    private Button btnCalculate, btnClear;
    private TextInputEditText etM, etN, etV;
    private TextInputLayout tilM, tilN, tilV;

    private static final DecimalFormat DF = new DecimalFormat("0.######");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_molarity_definition);

        // --- 2. เรียก initializeUI และ setupListeners ---
        initializeUI();
        setupListeners();

        // 3. ตั้งค่าการทำงานเริ่มต้น (ให้ M เป็นค่าเริ่มต้นตาม XML)
        updateInputFields(rgCalculationTarget.getCheckedRadioButtonId());
    }

    private void initializeUI() {
        rgCalculationTarget = findViewById(R.id.rg_calculation_target);
        tvResultLabel = findViewById(R.id.tv_result_label);
        tvResultValue = findViewById(R.id.tv_result_value);
        btnCalculate = findViewById(R.id.btn_calculate);
        btnClear = findViewById(R.id.btn_clear);

        etM = findViewById(R.id.et_M);
        etN = findViewById(R.id.et_n);
        etV = findViewById(R.id.et_V);

        tilM = findViewById(R.id.til_M);
        tilN = findViewById(R.id.til_n);
        tilV = findViewById(R.id.til_V);
    }

    private void setupListeners() {
        // ตั้งค่า Listener เมื่อมีการเปลี่ยนตัวเลือกเป้าหมาย
        rgCalculationTarget.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                updateInputFields(checkedId);
            }
        });

        // ตั้งค่า Listener สำหรับปุ่ม
        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateResult();
            }
        });

        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearAll();
            }
        });
    }

    // --- 4. สร้างฟังก์ชัน updateInputFields และ setFieldState ให้เหมือนตัวอย่าง ---

    /**
     * ฟังก์ชันสำหรับปิด/เปิดช่องกรอกข้อมูลตามตัวแปรที่เลือกเป็นเป้าหมาย (Output)
     */
    private void updateInputFields(int checkedId) {
        boolean isMTarget = checkedId == R.id.rb_M;
        boolean isNTarget = checkedId == R.id.rb_n;
        boolean isVTarget = checkedId == R.id.rb_V;

        setFieldState(tilM, "M (ความเข้มข้น, mol/L)", "M (ความเข้มข้น) - ผลลัพธ์", isMTarget);
        setFieldState(tilN, "n (จำนวนโมล, mol)", "n (จำนวนโมล) - ผลลัพธ์", isNTarget);
        setFieldState(tilV, "V (ปริมาตร, L)", "V (ปริมาตร) - ผลลัพธ์", isVTarget);

        // เคลียร์ค่าเก่าและรีเซ็ตผลลัพธ์ทุกครั้งที่เปลี่ยนตัวเลือก
        clearAll();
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


    private void calculateResult() {
        int checkedId = rgCalculationTarget.getCheckedRadioButtonId();
        double result = 0;
        String resultUnit = "Unit";
        String resultLabel = "ผลลัพธ์คือ:";

        try {
            // อ่านค่าจากทุกช่อง
            Double mValue = parseDouble(etM.getText().toString());
            Double nValue = parseDouble(etN.getText().toString());
            Double vValue = parseDouble(etV.getText().toString());

            // --- 5. เปลี่ยนมาใช้ if-else if และเช็คค่า null เหมือนในตัวอย่าง ---
            if (checkedId == R.id.rb_M) { // คำนวณหา M
                if (nValue == null || vValue == null)
                    throw new IllegalArgumentException("กรุณาป้อนค่า n และ V");
                if (vValue <= 0)
                    throw new IllegalArgumentException("V (ปริมาตร) ต้องไม่เป็นศูนย์หรือติดลบ");

                result = nValue / vValue;
                resultUnit = "mol/L";
                resultLabel = "ความเข้มข้น (M) คือ:";

            } else if (checkedId == R.id.rb_n) { // คำนวณหา n
                if (mValue == null || vValue == null)
                    throw new IllegalArgumentException("กรุณาป้อนค่า M และ V");

                result = mValue * vValue;
                resultUnit = "mol";
                resultLabel = "จำนวนโมล (n) คือ:";

            } else if (checkedId == R.id.rb_V) { // คำนวณหา V
                if (mValue == null || nValue == null)
                    throw new IllegalArgumentException("กรุณาป้อนค่า M และ n");
                if (mValue <= 0)
                    throw new IllegalArgumentException("M (ความเข้มข้น) ต้องไม่เป็นศูนย์หรือติดลบ");

                result = nValue / mValue;
                resultUnit = "L";
                resultLabel = "ปริมาตร (V) คือ:";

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
    private void clearAll() {
        etM.setText("");
        etN.setText("");
        etV.setText("");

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
