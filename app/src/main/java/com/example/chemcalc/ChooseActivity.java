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

public class ChooseActivity extends AppCompatActivity {

    TextView ChooseText, chooseText1, chooseText2, chooseText3;
    Button chooseButton1, chooseButton2, chooseButton3;
    ImageView LogoView2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_choose);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ChooseText = findViewById(R.id.pleaseChooseText);
        chooseText1 = findViewById(R.id.chooseText1);
        chooseText2 = findViewById(R.id.chooseText2);
        chooseText3 = findViewById(R.id.chooseText3);
        chooseButton1 = findViewById(R.id.chooseButton1);
        chooseButton2 = findViewById(R.id.chooseButton2);
        chooseButton3 = findViewById(R.id.chooseButton3);
        LogoView2 = findViewById(R.id.logoView2);

        // ปุ่มสำหรับ การเจือจางสารละลาย (Dilution)
        chooseButton2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                System.out.println("Go To DilutionActivity");
                Intent dilutionAct = new Intent(getApplicationContext(), DilutionActivity.class);
                startActivity(dilutionAct);
            }
        });

        // ปุ่มสำหรับ จำนวนโมล (Moles)
        chooseButton1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                System.out.println("Go To ChooseMolesActivity");
                // *** ส่วนที่ถูกแก้ไขให้เรียก ChooseMolesActivity.class ***
                Intent molesAct = new Intent(getApplicationContext(), ChooseMolesActivity.class);
                startActivity(molesAct);
            }
        });
        // ปุ่มสำหรับ จำนวนโมล (Moles)
        chooseButton3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                System.out.println("Go To ChooseMolarityActivity");
                // *** ส่วนที่ถูกแก้ไขให้เรียก ChooseMolarityActivity.class ***
                Intent molarityAct = new Intent(getApplicationContext(), ChooseMolarityActivity.class);
                startActivity(molarityAct);
            }
        });
    }
}
