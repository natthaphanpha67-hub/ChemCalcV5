package com.example.chemcalc; // อย่าลืมเปลี่ยนชื่อแพ็กเกจให้ตรงกับโปรเจกต์ของคุณ

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Toast;
import com.google.android.material.textfield.TextInputLayout;
import com.example.chemcalc.databinding.ActivityMolesBinding; // แก้ไขที่นี่

import java.util.Locale;

public class MolesActivity extends AppCompatActivity {

    // ตัวแปรสำหรับ View Binding เพื่อเข้าถึง UI elements
    private ActivityMolesBinding binding;

    // ตัวแปรสำหรับเก็บ ID ของ RadioButton ที่ถูกเลือกในปัจจุบัน
    private int calculationTargetId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // ตั้งค่า View Binding
        binding = ActivityMolesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // กำหนดสถานะเริ่มต้น: ให้หา n (จำนวนโมล) เป็นค่าเริ่มต้น
        calculationTargetId = R.id.rb_n;
        updateInputStates(calculationTargetId);

        // ตั้งค่า Listener สำหรับ RadioGroup และ Buttons
        setupListeners();
    }

    /**
     * ตั้งค่า Listener สำหรับการโต้ตอบของผู้ใช้ (RadioGroup, Calculate, Clear)
     */
    private void setupListeners() {
        // 1. RadioGroup Listener: จัดการการเลือกตัวแปรที่จะคำนวณหา
        binding.rgCalculationTarget.setOnCheckedChangeListener((group, checkedId) -> {
            calculationTargetId = checkedId;
            updateInputStates(checkedId);
        });

        // 2. Calculate Button Listener
        binding.btnCalculate.setOnClickListener(v -> calculateMoles());

        // 3. Clear Button Listener
        binding.btnClear.setOnClickListener(v -> clearInputs());
    }

    /**
     * อัพเดตสถานะ (เปิด/ปิด) ของช่องป้อนข้อมูลตามตัวแปรที่เลือก
     * ช่องที่ถูกเลือกจะถูกปิดการใช้งาน (Disable) เพราะเป็นช่อง Output
     *
     * @param checkedId ID ของ RadioButton ที่ถูกเลือก
     */
    private void updateInputStates(int checkedId) {
        // สร้างรายการของ TextInputLayouts ทั้งหมด
        TextInputLayout[] inputLayouts = new TextInputLayout[]{
                binding.tilN, binding.tilG, binding.tilMolarMass
        };
        int[] radioIds = new int[]{
                R.id.rb_n, R.id.rb_g, R.id.rb_molar_mass
        };

        for (int i = 0; i < inputLayouts.length; i++) {
            boolean isEnabled = (radioIds[i] != checkedId);
            inputLayouts[i].setEnabled(isEnabled);

            if (!isEnabled) {
                // ถ้าถูกปิดการใช้งาน (เป็นช่อง Output) ให้ล้างค่าออกและตั้ง Hint ผลลัพธ์
                inputLayouts[i].getEditText().setText("");
                inputLayouts[i].setHint(getOutputHint(radioIds[i]));
            } else {
                // ถ้าเปิดใช้งาน (เป็นช่อง Input) ให้ตั้งค่า Hint ปกติ
                inputLayouts[i].setHint(getInputHint(radioIds[i]));
            }
        }

        // ล้างผลลัพธ์เก่า
        binding.tvResultValue.setText("0.00 Unit");
        binding.tvResultLabel.setText("ผลลัพธ์จะปรากฏที่นี่");
    }

    /**
     * กำหนดข้อความ Hint สำหรับช่องที่เป็น Output (ตัวแปรที่กำลังจะหา)
     */
    private String getOutputHint(int radioId) {
        if (radioId == R.id.rb_n) return "n: จำนวนโมล (ผลลัพธ์)";
        if (radioId == R.id.rb_g) return "g: มวลของสาร (ผลลัพธ์)";
        if (radioId == R.id.rb_molar_mass) return "M: มวลโมเลกุล (ผลลัพธ์)";
        return "";
    }

    /**
     * กำหนดข้อความ Hint สำหรับช่องที่เป็น Input
     */
    private String getInputHint(int radioId) {
        if (radioId == R.id.rb_n) return "n: จำนวนโมล (mol)";
        if (radioId == R.id.rb_g) return "g: มวลของสาร (กรัม)";
        if (radioId == R.id.rb_molar_mass) return "M: มวลโมเลกุล (g/mol)";
        return "";
    }

    /**
     * ดึงค่าจาก EditText ที่ไม่ได้ถูกปิดการใช้งานและทำการ Validation
     * @return ค่า Double หรือ null หากมีข้อผิดพลาด
     */
    private Double getInputValue(TextInputLayout inputLayout, String variableName) {
        if (!inputLayout.isEnabled()) return null; // ข้ามช่อง Output

        String text = inputLayout.getEditText().getText().toString();
        if (text.isEmpty()) {
            Toast.makeText(this, "กรุณาใส่ค่าสำหรับ " + variableName, Toast.LENGTH_SHORT).show();
            return null;
        }
        try {
            double value = Double.parseDouble(text);
            if (value < 0) {
                Toast.makeText(this, variableName + " ต้องมีค่าเป็นบวก", Toast.LENGTH_SHORT).show();
                return null;
            }
            return value;
        } catch (NumberFormatException e) {
            Toast.makeText(this, "รูปแบบตัวเลข " + variableName + " ไม่ถูกต้อง", Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    /**
     * ดำเนินการคำนวณตามตัวแปรที่เลือก (n, g, หรือ M)
     */
    private void calculateMoles() {
        Double result = null;
        String unit = "Unit";
        String formulaUsed = "";

        if (calculationTargetId == R.id.rb_n) {
            // Calculate n = g / M
            Double massG = getInputValue(binding.tilG, "มวล (g)");
            Double molarMassM = getInputValue(binding.tilMolarMass, "มวลโมเลกุล (M)");
            if (massG != null && molarMassM != null) {
                if (molarMassM == 0.0) {
                    Toast.makeText(this, "มวลโมเลกุล (M) ต้องไม่เป็นศูนย์", Toast.LENGTH_LONG).show();
                    return;
                }
                result = massG / molarMassM;
                unit = "mol";
                formulaUsed = "n = g / M";
            }
        } else if (calculationTargetId == R.id.rb_g) {
            // Calculate g = n * M
            Double molesN = getInputValue(binding.tilN, "จำนวนโมล (n)");
            Double molarMassM = getInputValue(binding.tilMolarMass, "มวลโมเลกุล (M)");
            if (molesN != null && molarMassM != null) {
                result = molesN * molarMassM;
                unit = "กรัม (g)";
                formulaUsed = "g = n × M";
            }
        } else if (calculationTargetId == R.id.rb_molar_mass) {
            // Calculate M = g / n
            Double massG = getInputValue(binding.tilG, "มวล (g)");
            Double molesN = getInputValue(binding.tilN, "จำนวนโมล (n)");
            if (massG != null && molesN != null) {
                if (molesN == 0.0) {
                    Toast.makeText(this, "จำนวนโมล (n) ต้องไม่เป็นศูนย์", Toast.LENGTH_LONG).show();
                    return;
                }
                result = massG / molesN;
                unit = "g/mol";
                formulaUsed = "M = g / n";
            }
        }

        // แสดงผลลัพธ์
        if (result != null) {
            binding.tvResultLabel.setText("ผลลัพธ์ (" + formulaUsed + "):");
            String formattedResult = String.format(Locale.US, "%.2f %s", result, unit);
            binding.tvResultValue.setText(formattedResult);
        }
    }

    /**
     * ล้างข้อมูลทั้งหมดและรีเซ็ตการแสดงผล
     */
    private void clearInputs() {
        binding.etN.setText("");
        binding.etG.setText("");
        binding.etMolarMass.setText("");

        // รีเซ็ต RadioButton เป็นค่าเริ่มต้น (rb_n)
        binding.rgCalculationTarget.check(R.id.rb_n);
        // การเรียก check() จะทำให้ Listener ทำงานและเรียก updateInputStates ให้อัตโนมัติ

        // รีเซ็ตผลลัพธ์
        binding.tvResultLabel.setText("ผลลัพธ์จะปรากฏที่นี่");
        binding.tvResultValue.setText("0.00 Unit");
    }
}
