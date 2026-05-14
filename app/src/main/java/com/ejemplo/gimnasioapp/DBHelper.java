package com.ejemplo.gimnasioapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "gimnasio.db";
    private static final int DB_VERSION = 2;

    // =========================
    // TABLAS
    // =========================
    private static final String TABLE_CLIENTE = "Cliente";
    private static final String TABLE_INSTRUCTOR = "Instructor";
    private static final String TABLE_RUTINA = "Rutina";
    private static final String TABLE_ASIGNACION = "Cliente_Rutina_Instructor";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // =========================
        // TABLA CLIENTE
        // =========================
        String createCliente = "CREATE TABLE " + TABLE_CLIENTE + " (" +
                "id_cliente INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL, " +
                "edad INTEGER, " +
                "peso REAL, " +
                "altura REAL" +
                ")";

        // =========================
        // TABLA INSTRUCTOR
        // =========================
        String createInstructor = "CREATE TABLE " + TABLE_INSTRUCTOR + " (" +
                "id_instructor INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL, " +
                "calificacion REAL, " +
                "especialidad TEXT, " +
                "experiencia_anios INTEGER" +
                ")";

        // =========================
        // TABLA RUTINA
        // =========================
        String createRutina = "CREATE TABLE " + TABLE_RUTINA + " (" +
                "id_rutina INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL, " +
                "objetivo TEXT, " +
                "nivel TEXT, " +
                "duracion_semanas INTEGER, " +
                "descripcion TEXT" +
                ")";

        // =========================
        // TABLA RELACIONAL
        // =========================
        String createAsignacion = "CREATE TABLE " + TABLE_ASIGNACION + " (" +
                "id_asignacion INTEGER PRIMARY KEY AUTOINCREMENT, " +

                "id_cliente INTEGER NOT NULL, " +
                "id_rutina INTEGER NOT NULL, " +
                "id_instructor INTEGER NOT NULL, " +

                "fecha_inicio TEXT, " +
                "fecha_fin TEXT, " +
                "estado TEXT, " +

                "FOREIGN KEY(id_cliente) REFERENCES " + TABLE_CLIENTE + "(id_cliente), " +
                "FOREIGN KEY(id_rutina) REFERENCES " + TABLE_RUTINA + "(id_rutina), " +
                "FOREIGN KEY(id_instructor) REFERENCES " + TABLE_INSTRUCTOR + "(id_instructor)" +
                ")";

        db.execSQL(createCliente);
        db.execSQL(createInstructor);
        db.execSQL(createRutina);
        db.execSQL(createAsignacion);

        insertarDatosIniciales(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ASIGNACION);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RUTINA);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INSTRUCTOR);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CLIENTE);

        onCreate(db);
    }

    // =========================================================
    // CLIENTE CRUD
    // =========================================================

    public long insertarCliente(String nombre, int edad, double peso, double altura) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("nombre", nombre);
        values.put("edad", edad);
        values.put("peso", peso);
        values.put("altura", altura);

        return db.insert(TABLE_CLIENTE, null, values);
    }

    public Cursor obtenerClientes() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_CLIENTE, null);
    }

    public int actualizarCliente(int id, String nombre, int edad, double peso, double altura) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("nombre", nombre);
        values.put("edad", edad);
        values.put("peso", peso);
        values.put("altura", altura);

        return db.update(
                TABLE_CLIENTE,
                values,
                "id_cliente=?",
                new String[]{String.valueOf(id)}
        );
    }

    public int borrarCliente(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        return db.delete(
                TABLE_CLIENTE,
                "id_cliente=?",
                new String[]{String.valueOf(id)}
        );
    }

    // =========================================================
    // INSTRUCTOR
    // =========================================================

    public long insertarInstructor(String nombre,
                                   double calificacion,
                                   String especialidad,
                                   int experiencia) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("nombre", nombre);
        values.put("calificacion", calificacion);
        values.put("especialidad", especialidad);
        values.put("experiencia_anios", experiencia);

        return db.insert(TABLE_INSTRUCTOR, null, values);
    }

    public Cursor obtenerInstructores() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_INSTRUCTOR,
                null
        );
    }

    // =========================================================
    // RUTINA
    // =========================================================

    public long insertarRutina(String nombre,
                               String objetivo,
                               String nivel,
                               int duracion,
                               String descripcion) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("nombre", nombre);
        values.put("objetivo", objetivo);
        values.put("nivel", nivel);
        values.put("duracion_semanas", duracion);
        values.put("descripcion", descripcion);

        return db.insert(TABLE_RUTINA, null, values);
    }

    public Cursor obtenerRutinas() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_RUTINA,
                null
        );
    }

    // =========================================================
    // ASIGNAR RUTINA E INSTRUCTOR A CLIENTE
    // =========================================================

    public long asignarRutinaInstructor(int idCliente,
                                        int idRutina,
                                        int idInstructor,
                                        String fechaInicio,
                                        String fechaFin,
                                        String estado) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("id_cliente", idCliente);
        values.put("id_rutina", idRutina);
        values.put("id_instructor", idInstructor);
        values.put("fecha_inicio", fechaInicio);
        values.put("fecha_fin", fechaFin);
        values.put("estado", estado);

        return db.insert(TABLE_ASIGNACION, null, values);
    }

    // =========================================================
    // VER RUTINA E INSTRUCTOR DEL CLIENTE
    // =========================================================

    public Cursor obtenerRutinaInstructorCliente(int idCliente) {

        SQLiteDatabase db = this.getReadableDatabase();

        String query =
                "SELECT " +
                        "c.nombre AS cliente, " +
                        "r.nombre AS rutina, " +
                        "r.objetivo, " +
                        "r.nivel, " +
                        "r.descripcion, " +
                        "i.nombre AS instructor, " +
                        "i.especialidad, " +
                        "a.fecha_inicio, " +
                        "a.fecha_fin, " +
                        "a.estado " +
                        "FROM " + TABLE_ASIGNACION + " a " +
                        "INNER JOIN " + TABLE_CLIENTE + " c " +
                        "ON a.id_cliente = c.id_cliente " +

                        "INNER JOIN " + TABLE_RUTINA + " r " +
                        "ON a.id_rutina = r.id_rutina " +

                        "INNER JOIN " + TABLE_INSTRUCTOR + " i " +
                        "ON a.id_instructor = i.id_instructor " +

                        "WHERE c.id_cliente = ?";

        return db.rawQuery(
                query,
                new String[]{String.valueOf(idCliente)}
        );
    }

    // =========================================================
    // BORRAR TODO
    // =========================================================

    public void borrarTodo() {

        SQLiteDatabase db = this.getWritableDatabase();

        db.delete(TABLE_ASIGNACION, null, null);
        db.delete(TABLE_RUTINA, null, null);
        db.delete(TABLE_INSTRUCTOR, null, null);
        db.delete(TABLE_CLIENTE, null, null);
    }

    // =========================================================
    // DATOS DE PRUEBA
    // =========================================================

    private void insertarDatosIniciales(SQLiteDatabase db) {

        // ===== INSTRUCTORES =====

        ContentValues instructor1 = new ContentValues();
        instructor1.put("nombre", "Carlos Ramirez");
        instructor1.put("calificacion", 4.8);
        instructor1.put("especialidad", "Hipertrofia");
        instructor1.put("experiencia_anios", 5);

        db.insert(TABLE_INSTRUCTOR, null, instructor1);

        ContentValues instructor2 = new ContentValues();
        instructor2.put("nombre", "Ana Torres");
        instructor2.put("calificacion", 4.9);
        instructor2.put("especialidad", "Bajar peso");
        instructor2.put("experiencia_anios", 7);

        db.insert(TABLE_INSTRUCTOR, null, instructor2);

        // ===== RUTINAS =====

        ContentValues rutina1 = new ContentValues();
        rutina1.put("nombre", "Volumen Muscular");
        rutina1.put("objetivo", "Hipertrofia");
        rutina1.put("nivel", "Intermedio");
        rutina1.put("duracion_semanas", 12);
        rutina1.put("descripcion", "Rutina enfocada en aumento muscular");

        db.insert(TABLE_RUTINA, null, rutina1);

        ContentValues rutina2 = new ContentValues();
        rutina2.put("nombre", "Cardio Extreme");
        rutina2.put("objetivo", "Bajar peso");
        rutina2.put("nivel", "Principiante");
        rutina2.put("duracion_semanas", 8);
        rutina2.put("descripcion", "Rutina cardio para quemar grasa");

        db.insert(TABLE_RUTINA, null, rutina2);
    }
}