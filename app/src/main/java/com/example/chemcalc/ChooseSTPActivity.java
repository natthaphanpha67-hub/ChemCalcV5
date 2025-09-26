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

public class ChooseSTPActivity extends AppCompatActivity {

    // ตัวแปรสำหรับ View Elements
    private TextView tvChooseHeader, tvChooseSTP, tvChooseIdeal;
    private Button btnChooseSTP, btnChooseIdeal;
    private ImageView logoViewSTP;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        // กำหนด Layout ที่เราแก้ไขล่าสุดใน Canvas
        setContentView(R.layout.activity_choose_stpactivity);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // --- Initialize Views ---
        tvChooseHeader = findViewById(R.id.tv_choose_header);
        tvChooseSTP = findViewById(R.id.tv_choose_STP);
        tvChooseIdeal = findViewById(R.id.tv_choose_Ideal);
        btnChooseSTP = findViewById(R.id.btn_choose_STP);
        btnChooseIdeal = findViewById(R.id.btn_choose_Ideal);
        logoViewSTP = findViewById(R.id.logoViewSTP);


        // --- ปุ่มที่ 1: ปริมาตรก๊าซที่ STP (n = V / 22.4) ---
        btnChooseSTP.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // ไปยังหน้าคำนวณ STP Volume Activity
                Intent intent = new Intent(ChooseSTPActivity.this, STPVolumeActivity.class);
                intent.putExtra("GAS_LAW_TYPE", "STP_VOLUME");
                startActivity(intent);
            }
        });
        // --- ปุ่มที่ 2: กฎของแก๊สในอุดมคติ (PV = nRT) ---
        btnChooseIdeal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // ไปยังหน้าคำนวณ Ideal Gas Law Activity (ต้องสร้างคลาส IdealGasLawActivity เอง)
                // ผมจะสมมติว่ามีคลาสชื่อ IdealGasLawActivity
                Intent intent = new Intent(ChooseSTPActivity.this, IdealGasLawActivity.class);
                intent.putExtra("GAS_LAW_TYPE", "IDEAL_GAS");
                startActivity(intent);
            }
        });
    }
}