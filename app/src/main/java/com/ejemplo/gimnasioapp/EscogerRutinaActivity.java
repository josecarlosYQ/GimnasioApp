package com.ejemplo.gimnasioapp;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class EscogerRutinaActivity extends AppCompatActivity {

    EditText etIdCliente, etIdRutina, etIdInstructor;

    TextView tvRutinas, tvInstructores;

    Button btnAsignar, btnCargarAPI;

    DBHelper dbHelper;

    String urlApi = "https://fakestoreapi.com/products";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_escoger_rutina);

        etIdCliente = findViewById(R.id.etIdCliente);
        etIdRutina = findViewById(R.id.etIdRutina);
        etIdInstructor = findViewById(R.id.etIdInstructor);

        tvRutinas = findViewById(R.id.tvRutinas);
        tvInstructores = findViewById(R.id.tvInstructores);

        btnAsignar = findViewById(R.id.btnAsignar);

        // NUEVO BOTON
        btnCargarAPI = findViewById(R.id.btnCargarAPI);

        dbHelper = new DBHelper(this);

        mostrarRutinas();

        mostrarInstructores();

        btnAsignar.setOnClickListener(v -> asignarRutinaInstructor());

        // CARGAR DESDE API
        btnCargarAPI.setOnClickListener(v -> cargarInstructoresDesdeAPI());
    }

    // ======================================================
    // MOSTRAR RUTINAS
    // ======================================================

    private void mostrarRutinas() {

        Cursor cursor = dbHelper.obtenerRutinas();

        StringBuilder datos = new StringBuilder();

        while (cursor.moveToNext()) {

            datos.append("ID: ")
                    .append(cursor.getInt(0))
                    .append("\n");

            datos.append("Nombre: ")
                    .append(cursor.getString(1))
                    .append("\n");

            datos.append("Objetivo: ")
                    .append(cursor.getString(2))
                    .append("\n");

            datos.append("Nivel: ")
                    .append(cursor.getString(3))
                    .append("\n");

            datos.append("Duración: ")
                    .append(cursor.getInt(4))
                    .append(" semanas\n");

            datos.append("-------------------------\n");
        }

        tvRutinas.setText(datos.toString());

        cursor.close();
    }

    // ======================================================
    // MOSTRAR INSTRUCTORES
    // ======================================================

    private void mostrarInstructores() {

        Cursor cursor = dbHelper.obtenerInstructores();

        StringBuilder datos = new StringBuilder();

        while (cursor.moveToNext()) {

            datos.append("ID: ")
                    .append(cursor.getInt(0))
                    .append("\n");

            datos.append("Nombre: ")
                    .append(cursor.getString(1))
                    .append("\n");

            datos.append("Calificación: ")
                    .append(cursor.getDouble(2))
                    .append("\n");

            datos.append("Especialidad: ")
                    .append(cursor.getString(3))
                    .append("\n");

            datos.append("Experiencia: ")
                    .append(cursor.getInt(4))
                    .append(" años\n");

            datos.append("-------------------------\n");
        }

        tvInstructores.setText(datos.toString());

        cursor.close();
    }

    // ======================================================
    // ASIGNAR
    // ======================================================

    private void asignarRutinaInstructor() {

        String clienteTexto = etIdCliente.getText().toString();

        String rutinaTexto = etIdRutina.getText().toString();

        String instructorTexto = etIdInstructor.getText().toString();

        if (clienteTexto.isEmpty() ||
                rutinaTexto.isEmpty() ||
                instructorTexto.isEmpty()) {

            Toast.makeText(this,
                    "Complete todos los datos",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        int idCliente = Integer.parseInt(clienteTexto);

        int idRutina = Integer.parseInt(rutinaTexto);

        int idInstructor = Integer.parseInt(instructorTexto);

        long resultado = dbHelper.asignarRutinaInstructor(
                idCliente,
                idRutina,
                idInstructor,
                "2026-05-14",
                "2026-08-14",
                "Activa"
        );

        if (resultado > 0) {

            Toast.makeText(this,
                    "Rutina asignada correctamente",
                    Toast.LENGTH_SHORT).show();

            limpiarCampos();

        } else {

            Toast.makeText(this,
                    "Error al asignar",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // ======================================================
    // CARGAR INSTRUCTORES DESDE API
    // ======================================================

    private void cargarInstructoresDesdeAPI() {

        tvInstructores.setText("Conectando con WebService...");

        new Thread(() -> {

            try {

                URL url = new URL(urlApi);

                HttpURLConnection conexion =
                        (HttpURLConnection) url.openConnection();

                conexion.setRequestMethod("GET");

                conexion.setConnectTimeout(10000);

                conexion.setReadTimeout(10000);

                BufferedReader lector = new BufferedReader(
                        new InputStreamReader(
                                conexion.getInputStream()
                        )
                );

                StringBuilder respuesta = new StringBuilder();

                String linea;

                while ((linea = lector.readLine()) != null) {

                    respuesta.append(linea);
                }

                lector.close();

                JSONArray arreglo =
                        new JSONArray(respuesta.toString());

                // RECORRER JSON

                for (int i = 0; i < arreglo.length(); i++) {

                    JSONObject producto =
                            arreglo.getJSONObject(i);

                    // TITLE -> NOMBRE
                    String nombre =
                            producto.getString("title");

                    // PRICE -> CALIFICACION
                    double calificacion =
                            producto.getDouble("price");

                    // INSERTAR INSTRUCTOR
                    dbHelper.insertarInstructor(
                            nombre,
                            calificacion,
                            "",
                            0
                    );
                }

                runOnUiThread(() -> {

                    Toast.makeText(
                            this,
                            "Instructores cargados desde API",
                            Toast.LENGTH_SHORT
                    ).show();

                    mostrarInstructores();
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    tvInstructores.setText(
                            "Error: " + e.getMessage()
                    );

                    Toast.makeText(
                            this,
                            "No se pudo conectar",
                            Toast.LENGTH_SHORT
                    ).show();
                });
            }

        }).start();
    }

    // ======================================================
    // LIMPIAR
    // ======================================================

    private void limpiarCampos() {

        etIdCliente.setText("");

        etIdRutina.setText("");

        etIdInstructor.setText("");
    }
}