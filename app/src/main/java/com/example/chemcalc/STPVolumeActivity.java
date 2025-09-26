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

import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.textfield.TextInputEditText;

import java.text.DecimalFormat;

public class STPVolumeActivity extends AppCompatActivity {

    // ค่าคงที่ของปริมาตรต่อโมลที่ STP
    private static final double STP_CONSTANT = 22.4; // L/mol หรือ dm³/mol

    // ตัวแปรสำหรับ View Elements (ใช้ชื่อให้สอดคล้องกับตัวแปรทางเคมี)
    private RadioGroup rgCalculationTarget;

    // Input fields: n (โมล) และ V (ปริมาตร)
    private TextInputLayout tilMoles, tilVolume;
    private TextInputEditText etMoles, etVolume;

    private Button btnCalculate, btnClear;
    private TextView tvResultValue, tvResultLabel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        // กำหนด Layout จากไฟล์ XML: activity_stp_volume.xml
        setContentView(R.layout.activity_stpvolume);

        // ตั้งค่า Padding สำหรับ System Bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // --- การอ้างอิง View Elements ---
        rgCalculationTarget = findViewById(R.id.rg_calculation_target);

        // อ้างอิง n (โมล) จาก ID ใน XML: til_n, et_n
        tilMoles = findViewById(R.id.til_n);
        etMoles = findViewById(R.id.et_n);

        // อ้างอิง V (ปริมาตร) จาก ID ใน XML: til_V, et_V
        tilVolume = findViewById(R.id.til_V);
        etVolume = findViewById(R.id.et_V);

        btnCalculate = findViewById(R.id.btn_calculate);
        btnClear = findViewById(R.id.btn_clear);
        tvResultValue = findViewById(R.id.tv_result_value);
        tvResultLabel = findViewById(R.id.tv_result_label);

        // ตั้งค่าสถานะเริ่มต้นของ Input Fields
        updateInputStates(R.id.rb_n);

        // --- Listener สำหรับ RadioGroup ---
        rgCalculationTarget.setOnCheckedChangeListener((group, checkedId) -> {
            updateInputStates(checkedId);
            tvResultValue.setText("0.00 Unit");
            tvResultLabel.setText("ผลลัพธ์จะปรากฏที่นี่");
        });

        // --- Listener สำหรับปุ่ม Calculate ---
        btnCalculate.setOnClickListener(v -> calculateSTPVolume());

        // --- Listener สำหรับปุ่ม Clear ---
        btnClear.setOnClickListener(v -> {
            etMoles.setText("");
            etVolume.setText("");
            tvResultValue.setText("0.00 Unit");
            tvResultLabel.setText("ผลลัพธ์จะปรากฏที่นี่");
        });
    }

    // --- ฟังก์ชันควบคุมสถานะของ Input Fields ---
    private void updateInputStates(int checkedId) {
        // ล้างข้อมูลเก่า
        etMoles.setText("");
        etVolume.setText("");

        // **ปรับแก้ Hint ให้แสดงหน่วย (L หรือ dm³) ทั้งในโหมดป้อนค่าและคำนวณ**
        String volumeUnitHint = " (L หรือ dm³)";

        if (checkedId == R.id.rb_n) { // หา n (โมล) -> ต้องป้อน V (ปริมาตร)
            tilMoles.setEnabled(false);
            tilMoles.setHint("n: จำนวนโมล (กำลังคำนวณ)");

            tilVolume.setEnabled(true);
            // แสดง (L หรือ dm³) + (ป้อนค่า)
            tilVolume.setHint("V: ปริมาตรก๊าซ" + volumeUnitHint + " (ป้อนค่า)");

        } else if (checkedId == R.id.rb_V) { // หา V (ปริมาตร) -> ต้องป้อน n (โมล)
            tilMoles.setEnabled(true);
            tilMoles.setHint("n: จำนวนโมล (mol) (ป้อนค่า)");

            tilVolume.setEnabled(false);
            // แสดง (L หรือ dm³) + (กำลังคำนวณ)
            tilVolume.setHint("V: ปริมาตรก๊าซ" + volumeUnitHint + " (กำลังคำนวณ)");
        }
    }

    // --- ฟังก์ชันคำนวณหลัก ---
    private void calculateSTPVolume() {
        int checkedId = rgCalculationTarget.getCheckedRadioButtonId();
        double result = 0;
        String resultUnit = "";

        if (checkedId == R.id.rb_n) { // หา n (โมล) -> n = V / 22.4
            String inputV = etVolume.getText().toString();

            if (TextUtils.isEmpty(inputV)) {
                Toast.makeText(this, "กรุณาป้อนปริมาตรก๊าซ (V)", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double V = Double.parseDouble(inputV);
                result = V / STP_CONSTANT;
                resultUnit = "mol";
                tvResultLabel.setText("จำนวนโมล (n)");
            } catch (NumberFormatException e) {
                Toast.makeText(this, "รูปแบบปริมาตรไม่ถูกต้อง", Toast.LENGTH_SHORT).show();
                return;
            }

        } else if (checkedId == R.id.rb_V) { // หา V (ปริมาตร) -> V = n x 22.4
            String inputn = etMoles.getText().toString();

            if (TextUtils.isEmpty(inputn)) {
                Toast.makeText(this, "กรุณาป้อนจำนวนโมล (n)", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double n = Double.parseDouble(inputn);
                result = n * STP_CONSTANT;
                // เนื่องจากโจทย์กำหนดให้หน่วยเป็น L หรือ dm³ ซึ่งเท่ากัน จึงใช้ L/dm³
                resultUnit = "L หรือ dm³";
                tvResultLabel.setText("ปริมาตรก๊าซ (V)");
            } catch (NumberFormatException e) {
                Toast.makeText(this, "รูปแบบจำนวนโมลไม่ถูกต้อง", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // --- การแสดงผลลัพธ์: ใช้ทศนิยม 3 ตำแหน่งเพื่อให้ผลลัพธ์แม่นยำขึ้น ---
        DecimalFormat df = new DecimalFormat("0.00");
        tvResultValue.setText(df.format(result) + " " + resultUnit);
    }
}
