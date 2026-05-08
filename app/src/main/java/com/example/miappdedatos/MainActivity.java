package com.example.miappdedatos;

import androidx.appcompat.app.AppCompatActivity;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import java.io.*;

public class MainActivity extends AppCompatActivity {
    private EditText etNotas, etFecha, etContenidoFecha, etCodigo, etDesc, etPrecio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Conectamos los objetos Java con los IDs del XML
        etNotas = findViewById(R.id.etNotas);
        etFecha = findViewById(R.id.etFecha);
        etContenidoFecha = findViewById(R.id.etContenidoFecha);
        etCodigo = findViewById(R.id.etCodigo);
        etDesc = findViewById(R.id.etDesc);
        etPrecio = findViewById(R.id.etPrecio);

        // Al abrir la app, intentamos leer la nota guardada (Memoria Interna)
        try {
            InputStreamReader archivo = new InputStreamReader(openFileInput("notas.txt"));
            BufferedReader br = new BufferedReader(archivo);
            String linea = br.readLine();
            String todo = "";
            while (linea != null) {
                todo += linea + "\n";
                linea = br.readLine();
            }
            br.close(); archivo.close();
            etNotas.setText(todo);
        } catch (IOException e) { }
    }

    // BOTÓN 1: GRABAR EN MEMORIA INTERNA
    public void grabarNotaInterna(View v) {
        try {
            OutputStreamWriter archivo = new OutputStreamWriter(openFileOutput("notas.txt", MODE_PRIVATE));
            archivo.write(etNotas.getText().toString());
            archivo.flush(); archivo.close();
            Toast.makeText(this, "Guardado en Memoria Interna", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
        }
    }

    // BOTÓN 2: GRABAR EN MEMORIA EXTERNA
    public void grabarEnSD(View v) {
        String nombreArchivo = etFecha.getText().toString().replace("/", "-");
        try {
            File rutaSD = getExternalFilesDir(null);
            File archivo = new File(rutaSD.getAbsolutePath(), nombreArchivo + ".txt");
            OutputStreamWriter osw = new OutputStreamWriter(new FileOutputStream(archivo));
            osw.write(etContenidoFecha.getText().toString());
            osw.flush(); osw.close();
            Toast.makeText(this, "Guardado en SD", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, "Error en SD", Toast.LENGTH_SHORT).show();
        }
    }

    // BOTÓN 3: ALTA SQLITE
    public void altaProducto(View v) {
        AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this, "administracion", null, 1);
        SQLiteDatabase bd = admin.getWritableDatabase();
        ContentValues registro = new ContentValues();
        registro.put("codigo", etCodigo.getText().toString());
        registro.put("descripcion", etDesc.getText().toString());
        registro.put("precio", etPrecio.getText().toString());
        bd.insert("articulos", null, registro);
        bd.close();
        Toast.makeText(this, "Producto guardado en Base de Datos", Toast.LENGTH_SHORT).show();
    }

    // BOTÓN 4: BUSCAR SQLITE
    public void consultaProducto(View v) {
        AdminSQLiteOpenHelper admin = new AdminSQLiteOpenHelper(this, "administracion", null, 1);
        SQLiteDatabase bd = admin.getReadableDatabase();
        String cod = etCodigo.getText().toString();
        Cursor fila = bd.rawQuery("select descripcion, precio from articulos where codigo=" + cod, null);
        if (fila.moveToFirst()) {
            etDesc.setText(fila.getString(0));
            etPrecio.setText(fila.getString(1));
        } else {
            Toast.makeText(this, "No existe el producto", Toast.LENGTH_SHORT).show();
        }
        bd.close();
    }
}