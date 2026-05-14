package com.ejemplo.gimnasioapp;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MisDatosActivity extends AppCompatActivity {

    EditText etId, etNombre, etEdad, etPeso, etAltura;

    Button btnInsertar, btnListar, btnActualizar, btnEliminar;

    TextView tvResultado;

    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mis_datos);

        etId = findViewById(R.id.etid);
        etNombre = findViewById(R.id.etnombre);
        etEdad = findViewById(R.id.etedad);
        etPeso = findViewById(R.id.etpeso);
        etAltura = findViewById(R.id.etaltura);

        btnInsertar = findViewById(R.id.btnInsertar);
        btnListar = findViewById(R.id.btnListar);
        btnActualizar = findViewById(R.id.btnActualizar);
        btnEliminar = findViewById(R.id.btnEliminar);

        tvResultado = findViewById(R.id.tvResultado);

        dbHelper = new DBHelper(this);

        btnInsertar.setOnClickListener(v -> insertarCliente());

        btnListar.setOnClickListener(v -> listarClientes());

        btnActualizar.setOnClickListener(v -> actualizarCliente());

        btnEliminar.setOnClickListener(v -> eliminarCliente());
    }

    // ======================================================
    // INSERTAR
    // ======================================================

    private void insertarCliente() {

        String nombre = etNombre.getText().toString();
        String edadTexto = etEdad.getText().toString();
        String pesoTexto = etPeso.getText().toString();
        String alturaTexto = etAltura.getText().toString();

        if (nombre.isEmpty() ||
                edadTexto.isEmpty() ||
                pesoTexto.isEmpty() ||
                alturaTexto.isEmpty()) {

            Toast.makeText(this, "Ingrese todos los datos", Toast.LENGTH_SHORT).show();
            return;
        }

        int edad = Integer.parseInt(edadTexto);
        double peso = Double.parseDouble(pesoTexto);
        double altura = Double.parseDouble(alturaTexto);

        long resultado = dbHelper.insertarCliente(
                nombre,
                edad,
                peso,
                altura
        );

        if (resultado > 0) {

            Toast.makeText(this,
                    "Cliente guardado",
                    Toast.LENGTH_SHORT).show();

            limpiarCampos();
            listarClientes();

        } else {

            Toast.makeText(this,
                    "Error al guardar",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // ======================================================
    // LISTAR
    // ======================================================

    private void listarClientes() {

        Cursor cursor = dbHelper.obtenerClientes();

        if (cursor.getCount() == 0) {

            tvResultado.setText("No hay clientes");

            cursor.close();
            return;
        }

        StringBuilder datos = new StringBuilder();

        while (cursor.moveToNext()) {

            datos.append("ID: ")
                    .append(cursor.getInt(0))
                    .append("\n");

            datos.append("Nombre: ")
                    .append(cursor.getString(1))
                    .append("\n");

            datos.append("Edad: ")
                    .append(cursor.getInt(2))
                    .append("\n");

            datos.append("Peso: ")
                    .append(cursor.getDouble(3))
                    .append("\n");

            datos.append("Altura: ")
                    .append(cursor.getDouble(4))
                    .append("\n");

            datos.append("-------------------------\n");
        }

        tvResultado.setText(datos.toString());

        cursor.close();
    }

    // ======================================================
    // ACTUALIZAR
    // ======================================================

    private void actualizarCliente() {

        String idTexto = etId.getText().toString();

        String nombre = etNombre.getText().toString();

        String edadTexto = etEdad.getText().toString();

        String pesoTexto = etPeso.getText().toString();

        String alturaTexto = etAltura.getText().toString();

        if (idTexto.isEmpty()) {

            Toast.makeText(this,
                    "Ingrese ID",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        int id = Integer.parseInt(idTexto);

        int edad = Integer.parseInt(edadTexto);

        double peso = Double.parseDouble(pesoTexto);

        double altura = Double.parseDouble(alturaTexto);

        int resultado = dbHelper.actualizarCliente(
                id,
                nombre,
                edad,
                peso,
                altura
        );

        if (resultado > 0) {

            Toast.makeText(this,
                    "Cliente actualizado",
                    Toast.LENGTH_SHORT).show();

            limpiarCampos();
            listarClientes();

        } else {

            Toast.makeText(this,
                    "Cliente no encontrado",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // ======================================================
    // ELIMINAR
    // ======================================================

    private void eliminarCliente() {

        String idTexto = etId.getText().toString();

        if (idTexto.isEmpty()) {

            Toast.makeText(this,
                    "Ingrese ID",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        int id = Integer.parseInt(idTexto);

        int resultado = dbHelper.borrarCliente(id);

        if (resultado > 0) {

            Toast.makeText(this,
                    "Cliente eliminado",
                    Toast.LENGTH_SHORT).show();

            limpiarCampos();

            listarClientes();

        } else {

            Toast.makeText(this,
                    "Cliente no encontrado",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // ======================================================
    // LIMPIAR
    // ======================================================

    private void limpiarCampos() {

        etId.setText("");

        etNombre.setText("");

        etEdad.setText("");

        etPeso.setText("");

        etAltura.setText("");
    }
}