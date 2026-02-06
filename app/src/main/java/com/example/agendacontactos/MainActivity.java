package com.example.agendacontactos;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {

    private EditText etNombre, etTelefono;
    private TextView tvResultados;
    private Button btnGuardar;

    // Referencia a la base de datos
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Ajuste de pantalla (Código del profesor)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 1. Inicializar Vistas
        etNombre = findViewById(R.id.etNombre);
        etTelefono = findViewById(R.id.etTelefono);
        tvResultados = findViewById(R.id.tvResultados);
        btnGuardar = findViewById(R.id.btnGuardar);

        // 2. Inicializar Firebase (Usa tu URL si es necesario, si no, déjalo vacío)
        // REEMPLAZA CON TU URL SI EL ASISTENTE NO LA CONFIGURÓ AUTOMÁTICAMENTE
        mDatabase = FirebaseDatabase.getInstance().getReference("Agenda");

        // 3. Botón para GUARDAR datos
        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                guardarContacto();
            }
        });

        // 4. Leer datos en TIEMPO REAL
        leerContactos();
    }

    private void guardarContacto() {
        String nombre = etNombre.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();

        if (!nombre.isEmpty() && !telefono.isEmpty()) {
            // Generar una clave única (ID) para el contacto
            String id = mDatabase.push().getKey();

            // Crear el objeto
            Contacto nuevoContacto = new Contacto(id, nombre, telefono);

            // Guardar en Firebase bajo el ID único
            mDatabase.child(id).setValue(nuevoContacto);

            Toast.makeText(this, "Contacto Guardado", Toast.LENGTH_SHORT).show();
            etNombre.setText("");
            etTelefono.setText("");
        } else {
            Toast.makeText(this, "Complete los campos", Toast.LENGTH_SHORT).show();
        }
    }

    private void leerContactos() {
        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Limpiamos el texto antes de mostrar la lista nueva
                StringBuilder lista = new StringBuilder();

                if (snapshot.exists()) {
                    // Recorremos cada "hijo" (contacto) en la base de datos
                    for (DataSnapshot obj : snapshot.getChildren()) {
                        Contacto contacto = obj.getValue(Contacto.class);
                        if (contacto != null) {
                            lista.append(contacto.toString()).append("\n");
                        }
                    }
                    tvResultados.setText(lista.toString());
                } else {
                    tvResultados.setText("No hay contactos aún.");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Error al leer", Toast.LENGTH_SHORT).show();
            }
        });
    }
}