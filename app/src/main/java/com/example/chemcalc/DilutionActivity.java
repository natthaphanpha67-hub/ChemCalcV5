package com.example.chemcalc;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class DilutionActivity extends AppCompatActivity {

    Button btnCalculate, btnClear;
    RadioGroup rgCalculationTarget;
    TextInputLayout tilC1, tilV1, tilC2, tilV2;
    TextInputEditText etC1, etV1, etC2, etV2;
    TextView tvResultLabel, tvResultValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dilution);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnCalculate = findViewById(R.id.btn_calculate);
        btnClear = findViewById(R.id.btn_clear);
        rgCalculationTarget = findViewById(R.id.rg_calculation_target);
        tilC1 = findViewById(R.id.til_c1);
        tilV1 = findViewById(R.id.til_v1);
        tilC2 = findViewById(R.id.til_c2);
        tilV2 = findViewById(R.id.til_v2);
        etC1 = findViewById(R.id.et_c1);
        etV1 = findViewById(R.id.et_v1);
        etC2 = findViewById(R.id.et_c2);
        etV2 = findViewById(R.id.et_v2);
        tvResultLabel = findViewById(R.id.tv_result_label);
        tvResultValue = findViewById(R.id.tv_result_value);

        // 2. ตั้งค่า Listener เมื่อมีการเปลี่ยนตัวเลือกเป้าหมาย
       rgCalculationTarget.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                updateInputFields(checkedId);
                clearInputs(); // ล้างข้อมูลเมื่อเปลี่ยนตัวเลือก
            }
        });

        // 3. ตั้งค่าการทำงานเริ่มต้น (คำนวณหา V1 เป็นค่าเริ่มต้น)
        updateInputFields(rgCalculationTarget.getCheckedRadioButtonId());

        // 4. ตั้งค่า Listener สำหรับปุ่ม
        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateDilution();
            }
        });

        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearInputs();
            }
        });
    }
    /**
     * ฟังก์ชันสำหรับปิด/เปิดช่องกรอกข้อมูลตามตัวแปรที่เลือกเป็นเป้าหมาย (Output)
     */
    private void updateInputFields(int checkedId) {
        // ตั้งค่า Hint และ Enable/Disable ให้ถูกต้อง
        boolean isV1Target = checkedId == R.id.rb_v1;
        boolean isC1Target = checkedId == R.id.rb_c1;
        boolean isV2Target = checkedId == R.id.rb_v2;
        boolean isC2Target = checkedId == R.id.rb_c2;

        setFieldState(tilC1, "C₁ ความเข้มข้นเริ่มต้น (M)", "C₁ (ความเข้มข้นเริ่มต้น) - ผลลัพธ์", isC1Target);
        setFieldState(tilV1, "V₁ ปริมาตรเริ่มต้น (mL)", "V₁ (ปริมาตรเริ่มต้น) - ผลลัพธ์", isV1Target);
        setFieldState(tilC2, "C₂ ความเข้มข้นสุดท้าย (M)", "C₂ (ความเข้มข้นสุดท้าย) - ผลลัพธ์", isC2Target);
        setFieldState(tilV2, "V₂ ปริมาตรสุดท้าย (mL)", "V₂ (ปริมาตรสุดท้าย) - ผลลัพธ์", isV2Target);
    }

    // ฟังก์ชันช่วยในการตั้งค่าสถานะของ TextInputLayout
    private void setFieldState(TextInputLayout layout, String inputHint, String outputHint, boolean isTarget) {
        layout.setEnabled(!isTarget);
        layout.setHint(isTarget ? outputHint : inputHint);
    }

    /**
     * ฟังก์ชันหลักในการคำนวณการเจือจาง
     */
    private void calculateDilution() {
        int targetId = rgCalculationTarget.getCheckedRadioButtonId();
        double result = 0.0;
        String resultUnit = "Unit";
        String resultLabel = "ผลลัพธ์คือ:";


        try {
            // อ่านค่าจากช่องกรอกทั้งหมด
            String c1Str = (etC1 != null && etC1.getText() != null) ? etC1.getText().toString() : "";
            String v1Str = (etV1 != null && etV1.getText() != null) ? etV1.getText().toString() : "";
            String c2Str = (etC2 != null && etC2.getText() != null) ? etC2.getText().toString() : "";
            String v2Str = (etV2 != null && etV2.getText() != null) ? etV2.getText().toString() : "";

            Double c1 = null;
            Double v1 = null;
            Double c2 = null;
            Double v2 = null;

            // แปลงค่าเฉพาะเมื่อช่องนั้นไม่ได้ถูก disable (ไม่ได้เป็น target)
            if (tilC1 != null && tilC1.isEnabled()) c1 = parseDouble(c1Str);
            if (tilV1 != null && tilV1.isEnabled()) v1 = parseDouble(v1Str);
            if (tilC2 != null && tilC2.isEnabled()) c2 = parseDouble(c2Str);
            if (tilV2 != null && tilV2.isEnabled()) v2 = parseDouble(v2Str);


            // --- จุดที่แก้ไข: เปลี่ยนจาก switch เป็น if-else if ---
            if (targetId == R.id.rb_v1) { // หา V1: V1 = (C2 * V2) / C1
                if (c1 == null || c2 == null || v2 == null)
                    throw new IllegalArgumentException("กรุณาป้อน C₁, C₂, และ V₂");
                if (c1 <= 0 || v2 <= 0) throw new IllegalArgumentException("ค่าต้องเป็นบวก");
                if (c1 <= c2 && c2 != 0) // เพิ่มเงื่อนไข c2 != 0 เพื่อหลีกเลี่ยงการหารด้วยศูนย์ถ้า c1 และ c2 เป็น 0
                    throw new IllegalArgumentException("C₁ (เริ่มต้น) ต้องมากกว่า C₂ (สุดท้าย) หรือ C₂ ต้องไม่ใช่ 0 ถ้า C₁ เท่ากับ C₂");


                if (c1 == 0) { // กรณีพิเศษถ้า C1 เป็น 0
                    if (c2 == 0 && v2 > 0) { // ถ้า C2 ก็เป็น 0 และ V2 มีค่า
                        result = 0; // V1 จะเป็นเท่าไหร่ก็ได้ (หรืออาจจะแจ้งว่าไม่สามารถคำนวณได้)
                        // ในที่นี้สมมติว่าถ้าเจือจางจาก 0M ไป 0M ก็ใช้สารเริ่มต้น 0mL
                    } else if (c2 > 0) {
                        throw new IllegalArgumentException("ไม่สามารถเจือจางจากความเข้มข้น 0 M ให้มีความเข้มข้นได้");
                    }
                    // ถ้า c1=0, c2=0, v2=0 ก็จะเข้าเงื่อนไข c1<=0 ข้างบนแล้ว
                } else {
                    result = (c2 * v2) / c1;
                }
                resultUnit = "mL";
                resultLabel = "ปริมาตรสารเริ่มต้น (V₁) ที่ต้องใช้คือ:";

            } else if (targetId == R.id.rb_c1) { // หา C1: C1 = (C2 * V2) / V1
                if (v1 == null || c2 == null || v2 == null)
                    throw new IllegalArgumentException("กรุณาป้อน V₁, C₂, และ V₂");
                if (v1 <= 0 || v2 <= 0) throw new IllegalArgumentException("ค่าต้องเป็นบวก");
                if (v1 == 0) { // ป้องกันการหารด้วยศูนย์
                    throw new IllegalArgumentException("V₁ (ปริมาตรเริ่มต้น) ต้องไม่เป็นศูนย์");
                }
                result = (c2 * v2) / v1;
                resultUnit = "M";
                resultLabel = "ความเข้มข้นเริ่มต้น (C₁) คือ:";

            } else if (targetId == R.id.rb_v2) { // หา V2: V2 = (C1 * V1) / C2
                if (c1 == null || v1 == null || c2 == null)
                    throw new IllegalArgumentException("กรุณาป้อน C₁, V₁, และ C₂");
                if (c1 <= 0 || v1 <= 0 || c2 < 0) // อนุญาตให้ c2 เป็น 0 ได้
                    throw new IllegalArgumentException("C₁, V₁ ต้องเป็นบวก และ C₂ ต้องไม่ติดลบ");
                if (c2 == 0) { // ป้องกันการหารด้วยศูนย์
                    if (c1 == 0 && v1 >= 0) { // ถ้า C1 เป็น 0 ด้วย V2 จะเป็นเท่าไหร่ก็ได้
                        result = 0; // หรืออาจจะแจ้งว่าไม่สามารถคำนวณได้ ในที่นี้ให้เป็น 0
                    } else if (c1 > 0) {
                        throw new IllegalArgumentException("C₂ (ความเข้มข้นสุดท้าย) ต้องไม่เป็นศูนย์ ถ้า C₁ ไม่ใช่ศูนย์");
                    }
                } else {
                    result = (c1 * v1) / c2;
                }
                resultUnit = "mL";
                resultLabel = "ปริมาตรรวมสุดท้าย (V₂) ที่เตรียมได้คือ:";

            } else if (targetId == R.id.rb_c2) { // หา C2: C2 = (C1 * V1) / V2
                if (c1 == null || v1 == null || v2 == null)
                    throw new IllegalArgumentException("กรุณาป้อน C₁, V₁, และ V₂");
                if (v2 <= 0) throw new IllegalArgumentException("V₂ (ปริมาตรสุดท้าย) ต้องเป็นบวก");
                if (v2 == 0) { // ป้องกันการหารด้วยศูนย์
                    throw new IllegalArgumentException("V₂ (ปริมาตรสุดท้าย) ต้องไม่เป็นศูนย์");
                }
                result = (c1 * v1) / v2;
                resultUnit = "M";
                resultLabel = "ความเข้มข้นสุดท้าย (C₂) คือ:";

            } else {
                // กรณีที่ไม่มี RadioButton ใดถูกเลือก (ไม่ควรเกิดขึ้นถ้ามีการตั้งค่าเริ่มต้น)
                Toast.makeText(this, "กรุณาเลือกตัวแปรเป้าหมาย", Toast.LENGTH_SHORT).show();
                return; // ออกจากฟังก์ชันถ้าไม่มีเป้าหมาย
            }
            // --- สิ้นสุดส่วนที่แก้ไข ---

            // แสดงผลลัพธ์
            tvResultLabel.setText(resultLabel);
            String resultText = String.format("%.2f %s", result, resultUnit); // ใช้ %.2f เพื่อแสดงทศนิยม 2 ตำแหน่ง
            tvResultValue.setText(resultText);

        } catch (IllegalArgumentException e) {
            // ดักจับ Error ที่กำหนดเอง เช่น การป้อนค่าไม่ครบ/เงื่อนไขเคมีไม่ตรง
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
            if (tvResultValue != null) tvResultValue.setText("ERROR");
        } catch (Exception e) {
            // ดักจับ Error ทั่วไป เช่น การป้อนข้อมูลที่ไม่ใช่ตัวเลข, การหารด้วยศูนย์ที่ไม่ได้ดักจับเฉพาะ
            Toast.makeText(this, "เกิดข้อผิดพลาด: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            if (tvResultValue != null) tvResultValue.setText("ERROR");
            e.printStackTrace(); // พิมพ์ stack trace เพื่อช่วยในการ debug
        }
    }

    // ฟังก์ชันช่วยในการแปลง String เป็น Double
    private Double parseDouble(String value) {
        if (TextUtils.isEmpty(value) || value.equals(".") || value.equals("-")) { // เพิ่มการตรวจสอบค่าที่ไม่สมบูรณ์
            return null;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            // Toast.makeText(this, "ค่า '" + value + "' ไม่ใช่ตัวเลขที่ถูกต้อง", Toast.LENGTH_SHORT).show();
            return null; // คืนค่า null แทนที่จะโยน exception โดยตรงจากที่นี่
        }
    }

    /**
     * ฟังก์ชันสำหรับล้างข้อมูล
     */
    private void clearInputs() {
        if (etC1 != null) etC1.setText("");
        if (etV1 != null) etV1.setText("");
        if (etC2 != null) etC2.setText("");
        if (etV2 != null) etV2.setText("");

        if (tvResultValue != null) tvResultValue.setText("0.00 Unit");
        if (tvResultLabel != null) tvResultLabel.setText("ผลลัพธ์จะปรากฏที่นี่");

        // ให้แน่ใจว่า updateInputFields ถูกเรียกหลังจาก RadioButton ถูกเลือกแล้ว
        if (rgCalculationTarget != null && rgCalculationTarget.getCheckedRadioButtonId() != -1) {
            updateInputFields(rgCalculationTarget.getCheckedRadioButtonId());
        }
    }
}