package com.example.chemcalc;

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

public class ChooseMolesActivity extends AppCompatActivity {

    TextView pleaseChooseText, chooseText1, chooseText2, chooseText3;
    Button chooseButton1, chooseButton2, chooseButton3;
    ImageView logoView2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_choose_moles);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Views
        pleaseChooseText = findViewById(R.id.pleaseChooseText);
        chooseText1 = findViewById(R.id.chooseText1);
        chooseText2 = findViewById(R.id.chooseText2);
        chooseText3 = findViewById(R.id.chooseText3);
        chooseButton1 = findViewById(R.id.chooseButton1);
        chooseButton2 = findViewById(R.id.chooseButton2);
        chooseButton3 = findViewById(R.id.chooseButton3);
        logoView2 = findViewById(R.id.logoView2);

        // --- ปุ่มที่ 1: มวลของสาร (n = g / M) ---
        chooseButton1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                System.out.println("Go to MolesActivity (Formula 1: n = g/M)");
                // สร้าง Intent เพื่อไปยัง MolesActivity โดยตรง
                Intent intent = new Intent(ChooseMolesActivity.this, MolesActivity.class);
                // อาจส่งข้อมูลเพิ่มเติมไปบอก MolesActivity ว่าใช้สูตรไหนก็ได้ เช่น
                // intent.putExtra("FORMULA_TYPE", "MOLAR_MASS");
                startActivity(intent);
            }
        });

        // --- ปุ่มที่ 2: จำนวนอนุภาค (n = N / NA) ---
        chooseButton2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                System.out.println("Go to ParticlesActivity (Formula 2: n = N/NA)");
                // ในอนาคตคุณอาจเปลี่ยนปลายทางไป Activity อื่นสำหรับสูตรนี้
                Intent intent = new Intent(ChooseMolesActivity.this, ParticlesActivity.class);
                intent.putExtra("FORMULA_TYPE", "PARTICLES");
                startActivity(intent);
            }
        });

        // --- ปุ่มที่ 3: ปริมาตรก๊าซที่ STP (n = V / 22.4) ---
        chooseButton3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                System.out.println("Go to MolesActivity (Formula 3: n = V/22.4)");
                // ในอนาคตคุณอาจเปลี่ยนปลายทางไป Activity อื่นสำหรับสูตรนี้
                Intent intent = new Intent(ChooseMolesActivity.this, ChooseSTPActivity.class);
                intent.putExtra("FORMULA_TYPE", "STP_VOLUME");
                startActivity(intent);
            }
        });
    }
}
