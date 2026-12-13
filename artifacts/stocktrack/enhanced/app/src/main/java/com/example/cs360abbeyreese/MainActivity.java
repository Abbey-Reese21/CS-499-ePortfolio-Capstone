package com.example.cs360abbeyreese;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Launch LoginActivity as the entry point
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}