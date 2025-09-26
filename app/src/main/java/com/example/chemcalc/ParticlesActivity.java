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

// import com.example.chemcalc.databinding.ActivityParticlesBinding; // คอมเมนต์ไว้ก่อน เพราะไม่ได้ใช้ View Binding จริง

import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.textfield.TextInputEditText;

import java.text.DecimalFormat;
import java.text.NumberFormat; // เพิ่ม: สำหรับจัดรูปแบบผลลัพธ์เป็นสัญกรณ์วิทยาศาสตร์
import java.util.Locale; // เพิ่ม: สำหรับจัดรูปแบบผลลัพธ์เป็นสัญกรณ์วิทยาศาสตร์

public class ParticlesActivity extends AppCompatActivity {

    // private ActivityParticlesBinding binding; // ถ้าใช้ View Binding

    // ค่าคงที่ของ Avogadro's number
    private static final double AVOGADRO_NUMBER = 6.02e23;

    // ตัวแปรสำหรับ View Elements
    private RadioGroup rgCalculationTarget;
    private TextInputLayout tilN, tiln;
    private TextInputEditText etN, etn;

    // ************************ เพิ่ม: ตัวแปรสำหรับเลขยกกำลังของ N เท่านั้น ************************
    private TextInputLayout tilNExponent;
    private TextInputEditText etNExponent;
    // ***********************************************************************************

    private Button btnCalculate, btnClear;
    private TextView tvResultValue, tvResultLabel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        // ************************ แก้ไข: เปลี่ยนเป็น R.layout.activity_particles_calculator ************************
        setContentView(R.layout.activity_particles);

        // ตั้งค่า Padding สำหรับ System Bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // --- การอ้างอิง View Elements ---
        rgCalculationTarget = findViewById(R.id.rg_calculation_target);

        tiln = findViewById(R.id.til_n);
        tilN = findViewById(R.id.til_N);

        etn = findViewById(R.id.et_n);
        etN = findViewById(R.id.et_N);

        // ************************ เพิ่ม: อ้างอิงช่องเลขยกกำลัง N ************************
        // ต้องมั่นใจว่า ID เหล่านี้มีอยู่ในไฟล์ XML
        tilNExponent = findViewById(R.id.til_N_exponent); // แก้ไข: อ้างอิง ID ของ TextInputLayout เลขยกกำลัง
        etNExponent = findViewById(R.id.et_N_exponent);  // แก้ไข: อ้างอิง ID ของ TextInputEditText เลขยกกำลัง
        // ***********************************************************************************

        btnCalculate = findViewById(R.id.btn_calculate);
        btnClear = findViewById(R.id.btn_clear);
        tvResultValue = findViewById(R.id.tv_result_value);
        tvResultLabel = findViewById(R.id.tv_result_label);

        // ตั้งค่าสถานะเริ่มต้นของ Input Fields
        updateInputStates(R.id.rb_n);

        // --- Listener สำหรับ RadioGroup ---
        rgCalculationTarget.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                updateInputStates(checkedId);
                tvResultValue.setText("0.00 Unit");
                tvResultLabel.setText("ผลลัพธ์จะปรากฏที่นี่");
            }
        });

        // --- Listener สำหรับปุ่ม Calculate ---
        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateParticles();
            }
        });

        // --- Listener สำหรับปุ่ม Clear ---
        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etn.setText("");
                etN.setText("");
                // ************************ เพิ่ม: ล้างช่องเลขยกกำลัง N ************************
                if (etNExponent != null) etNExponent.setText("");
                // ***********************************************************************************
                tvResultValue.setText("0.00 Unit");
                tvResultLabel.setText("ผลลัพธ์จะปรากฏที่นี่");
            }
        });
    }

    // --- ฟังก์ชันควบคุมสถานะของ Input Fields ---
    private void updateInputStates(int checkedId) {
        if (checkedId == R.id.rb_n) { // หา n (โมล) -> ต้องป้อน N
            tiln.setEnabled(false);
            tiln.setHint("n: จำนวนโมล (กำลังคำนวณ)");

            // ************************ แก้ไข: เปิดช่อง N และช่องเลขยกกำลัง ************************
            tilN.setEnabled(true);
            tilN.setHint("N: สัมประสิทธิ์ (ป้อนค่า)"); // แก้ไข Hint
            if (tilNExponent != null) {
                tilNExponent.setEnabled(true);
                tilNExponent.setHint("เลขยกกำลัง (เช่น 23)");
            }
            // ***********************************************************************************

        } else if (checkedId == R.id.rb_N) { // หา N (อนุภาค) -> ต้องป้อน n
            tiln.setEnabled(true);
            tiln.setHint("n: จำนวนโมล (ป้อนค่า)");

            // ************************ แก้ไข: ปิดช่อง N และช่องเลขยกกำลัง ************************
            tilN.setEnabled(false);
            tilN.setHint("N: สัมประสิทธิ์ (กำลังคำนวณ)"); // แก้ไข Hint
            if (tilNExponent != null) {
                tilNExponent.setEnabled(false);
                tilNExponent.setHint("เลขยกกำลัง");
            }
            // ***********************************************************************************
        }
        // ล้างข้อมูลเก่า
        etn.setText("");
        etN.setText("");
        // ************************ เพิ่ม: ล้างช่องเลขยกกำลัง N ************************
        if (etNExponent != null) etNExponent.setText("");
        // ***********************************************************************************
    }

    // --- ฟังก์ชันคำนวณหลัก ---
    private void calculateParticles() {
        int checkedId = rgCalculationTarget.getCheckedRadioButtonId();
        double n, N;
        double result = 0;
        String resultUnit = "";
        String inputNCoeff, inputNExp, inputn; // แก้ไข: เตรียมตัวแปรสำหรับค่าแยกช่อง

        if (checkedId == R.id.rb_n) { // หา n (โมล) -> n = N / N_A

            // ************************ แก้ไข: อ่านค่า N แบบแยกสัมประสิทธิ์/ยกกำลัง ************************
            inputNCoeff = etN.getText().toString();
            inputNExp = (etNExponent != null) ? etNExponent.getText().toString() : ""; // อ่านค่าเลขยกกำลัง

            if (TextUtils.isEmpty(inputNCoeff)) {
                Toast.makeText(this, "กรุณาป้อนสัมประสิทธิ์ของจำนวนอนุภาค (N)", Toast.LENGTH_SHORT).show();
                return;
            }

            // ถ้าช่องเลขยกกำลังว่าง ให้ถือว่าเป็น 10^0 = 1
            int N_exp = 0;
            if (!TextUtils.isEmpty(inputNExp)) {
                try {
                    N_exp = Integer.parseInt(inputNExp);
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "เลขยกกำลังต้องเป็นจำนวนเต็ม", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            try {
                double N_coeff = Double.parseDouble(inputNCoeff);
                // คำนวณ N = สัมประสิทธิ์ * 10^(เลขยกกำลัง)
                N = N_coeff * Math.pow(10, N_exp);
                result = N / AVOGADRO_NUMBER;
                resultUnit = "mol";
                tvResultLabel.setText("จำนวนโมล (n)");
            } catch (NumberFormatException e) {
                Toast.makeText(this, "รูปแบบสัมประสิทธิ์ไม่ถูกต้อง", Toast.LENGTH_SHORT).show();
                return;
            }
            // ***********************************************************************************

        } else if (checkedId == R.id.rb_N) { // หา N (อนุภาค) -> N = n * N_A
            // ************************ แก้ไข: กลับไปใช้ input เดียวสำหรับ n ************************
            inputn = etn.getText().toString();

            if (TextUtils.isEmpty(inputn)) {
                Toast.makeText(this, "กรุณาป้อนจำนวนโมล (n)", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                n = Double.parseDouble(inputn);
                result = n * AVOGADRO_NUMBER;
                resultUnit = "particles";
                tvResultLabel.setText("จำนวนอนุภาค (N)");
            } catch (NumberFormatException e) {
                Toast.makeText(this, "รูปแบบข้อมูลไม่ถูกต้อง", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // --- การแสดงผลลัพธ์ ---
        if (resultUnit.equals("particles")) {
            // ************************ แก้ไข: แสดงผลลัพธ์ N ในรูปแบบ สัมประสิทธิ์ x 10^เลขยกกำลัง ************************
            // ใช้ NumberFormat เพื่อให้ได้สัญกรณ์วิทยาศาสตร์
            NumberFormat formatter = new DecimalFormat("0.00E00", new java.text.DecimalFormatSymbols(Locale.US));
            String formattedResult = formatter.format(result);

            // แยกผลลัพธ์ออกเป็นสัมประสิทธิ์ (Coefficient) และ เลขยกกำลัง (Exponent)
            int indexE = formattedResult.indexOf('E');
            if (indexE != -1) {
                String coeff = formattedResult.substring(0, indexE);
                String exp = formattedResult.substring(indexE + 1);

                // แสดงผลลัพธ์ในรูปแบบที่อ่านง่าย
                tvResultValue.setText(coeff + " x 10^" + exp + " " + resultUnit);
            } else {
                tvResultValue.setText(formattedResult + " " + resultUnit);
            }
            // ***********************************************************************************

        } else {
            // ใช้ทศนิยมปกติสำหรับโมล
            DecimalFormat df = new DecimalFormat("0.00");
            tvResultValue.setText(df.format(result) + " " + resultUnit);
        }
    }
}
