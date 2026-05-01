package com.iumsresultbytufail;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    LinearLayout btnResult, btnGuide, btnAbout, btnContact;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnResult = findViewById(R.id.btnResult);
        btnGuide = findViewById(R.id.btnGuide);
        btnAbout = findViewById(R.id.btnAbout);
        btnContact = findViewById(R.id.btnContact);

        btnResult.setOnClickListener(v ->
                startActivity(new Intent(this, ResultActivity.class)));

        btnGuide.setOnClickListener(v ->
                startActivity(new Intent(this, GuideActivity.class)));

        btnAbout.setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));

        btnContact.setOnClickListener(v ->
                startActivity(new Intent(this, ContactActivity.class)));
    }
}