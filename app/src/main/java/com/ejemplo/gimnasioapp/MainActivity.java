package com.ejemplo.gimnasioapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Button btnMisDatos;
    Button btnEscogerRutina;
    Button btnVerRutina;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnMisDatos = findViewById(R.id.btnMisDatos);
        btnEscogerRutina = findViewById(R.id.btnEscogerRutina);
        btnVerRutina = findViewById(R.id.btnVerRutina);

        btnMisDatos.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MisDatosActivity.class);
            startActivity(intent);
        });

        btnEscogerRutina.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, EscogerRutinaActivity.class);
            startActivity(intent);
        });

        btnVerRutina.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, VerRutinaActivity.class);
            startActivity(intent);
        });
    }
}