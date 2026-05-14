package com.ejemplo.gimnasioapp;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class VerRutinaActivity extends AppCompatActivity {

    EditText etIdClienteBuscar;

    Button btnBuscarRutina;

    TextView tvResultadoRutina;

    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ver_rutina);

        etIdClienteBuscar = findViewById(R.id.etIdClienteBuscar);

        btnBuscarRutina = findViewById(R.id.btnBuscarRutina);

        tvResultadoRutina = findViewById(R.id.tvResultadoRutina);

        dbHelper = new DBHelper(this);

        btnBuscarRutina.setOnClickListener(v -> mostrarRutina());
    }

    // ======================================================
    // MOSTRAR RUTINA
    // ======================================================

    private void mostrarRutina() {

        String idTexto = etIdClienteBuscar.getText().toString();

        if (idTexto.isEmpty()) {

            Toast.makeText(this,
                    "Ingrese ID Cliente",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        int idCliente = Integer.parseInt(idTexto);

        Cursor cursor =
                dbHelper.obtenerRutinaInstructorCliente(idCliente);

        if (cursor.getCount() == 0) {

            tvResultadoRutina.setText(
                    "No existe rutina asignada"
            );

            cursor.close();

            return;
        }

        StringBuilder datos = new StringBuilder();

        while (cursor.moveToNext()) {

            datos.append("CLIENTE\n");
            datos.append(cursor.getString(0)).append("\n\n");

            datos.append("RUTINA\n");
            datos.append("Nombre: ")
                    .append(cursor.getString(1))
                    .append("\n");

            datos.append("Objetivo: ")
                    .append(cursor.getString(2))
                    .append("\n");

            datos.append("Nivel: ")
                    .append(cursor.getString(3))
                    .append("\n");

            datos.append("Descripción: ")
                    .append(cursor.getString(4))
                    .append("\n\n");

            datos.append("INSTRUCTOR\n");

            datos.append("Nombre: ")
                    .append(cursor.getString(5))
                    .append("\n");

            datos.append("Especialidad: ")
                    .append(cursor.getString(6))
                    .append("\n\n");

            datos.append("ASIGNACIÓN\n");

            datos.append("Inicio: ")
                    .append(cursor.getString(7))
                    .append("\n");

            datos.append("Fin: ")
                    .append(cursor.getString(8))
                    .append("\n");

            datos.append("Estado: ")
                    .append(cursor.getString(9))
                    .append("\n");

            datos.append("\n-------------------------\n\n");
        }

        tvResultadoRutina.setText(datos.toString());

        cursor.close();
    }
}