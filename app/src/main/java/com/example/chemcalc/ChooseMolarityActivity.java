package com.example.chemcalc; // อย่าลืมเปลี่ยนชื่อ package ให้ตรงกับโปรเจกต์ของคุณ

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ChooseMolarityActivity extends AppCompatActivity {

    // ตัวแปรสำหรับ View ต่างๆ (ใช้ ID และ Type ตาม XML ล่าสุด)
    TextView pleaseChooseText, chooseText1, chooseText2, chooseText3;
    Button chooseButton1, chooseButton2, chooseButton3;
    ImageView logoView2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        // ต้องตรวจสอบชื่อ XML ไฟล์ให้ตรงกับที่ตั้งไว้
        setContentView(R.layout.activity_choose_molarity); // สมมติว่าไฟล์ XML ชื่อ activity_choose_molarity.xml

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Views (ใช้ ID เดิมจาก XML ล่าสุด)
        pleaseChooseText = findViewById(R.id.pleaseChooseText);
        chooseText1 = findViewById(R.id.chooseText1); // 1. สูตร M = n/V
        chooseText2 = findViewById(R.id.chooseText2); // 3. สูตร M1V1 = M2V2
        chooseText3 = findViewById(R.id.chooseText3); // 2. สูตรคำนวณจากมวล

        chooseButton1 = findViewById(R.id.chooseButton1);
        chooseButton2 = findViewById(R.id.chooseButton2);
        chooseButton3 = findViewById(R.id.chooseButton3);
        logoView2 = findViewById(R.id.logoView2);


        // --- 1. ปุ่มสำหรับ สูตรนิยาม M = n/V (คู่กับ chooseButton1) ---
        chooseButton1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // ไปยัง Activity สำหรับคำนวณ Molarity จากโมลและปริมาตร
                Intent intent = new Intent(ChooseMolarityActivity.this, MolarityDefinitionActivity.class);
                intent.putExtra("FORMULA_TYPE", "N_V");
                startActivity(intent);
            }
        });

        // --- 2. ปุ่มสำหรับ สูตรคำนวณจากมวล (M = g*1000/(MW*V(mL))) (คู่กับ chooseButton2/chooseText3) ---
        // *หมายเหตุ: ใน XML ล่าสุดนี้ chooseText3 คือสูตรมวล แต่ไปคู่กับ chooseButton2
        chooseButton2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // ไปยัง Activity สำหรับคำนวณ Molarity จากมวล
                Intent intent = new Intent(ChooseMolarityActivity.this, MolarityMassActivity.class);
                intent.putExtra("FORMULA_TYPE", "MASS_CALC");
                startActivity(intent);
            }
        });

        // --- 3. ปุ่มสำหรับ สูตรการเจือจาง (M1V1 = M2V2) (คู่กับ chooseButton3/chooseText2) ---
        // *หมายเหตุ: ใน XML ล่าสุดนี้ chooseText2 คือสูตรเจือจาง แต่ไปคู่กับ chooseButton3
        chooseButton3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // สร้าง Intent เพื่อบอกว่าเราจะไปที่หน้า DilutionFormulaActivity
                Intent intent = new Intent(ChooseMolarityActivity.this, DilutionFormulaActivity.class);
                startActivity(intent);
            }
        });
    }
}