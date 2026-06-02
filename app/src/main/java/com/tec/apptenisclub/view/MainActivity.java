package com.tec.apptenisclub.view;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.tec.apptenisclub.R;
import com.tec.apptenisclub.model.UsuarioConsultas;

public class MainActivity extends AppCompatActivity {

    EditText txtEmail, txtPassword;
    Button btnIngresar, btnRegistrar;
    UsuarioConsultas consultas = new UsuarioConsultas();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Vinculación única y correcta de los componentes con la vista
        txtEmail = findViewById(R.id.txtEmail);
        txtPassword = findViewById(R.id.txtPassword);
        btnIngresar = findViewById(R.id.btnIngresar);
        btnRegistrar = findViewById(R.id.btnRegistrar);

        // 2. --- EL TRUCO DEFINITIVO POR CÓDIGO (Corregido sin duplicar variables) ---
        // Forzamos el color del texto que escribe el usuario a negro puro
        txtEmail.setTextColor(Color.BLACK);
        txtPassword.setTextColor(Color.BLACK);

        // Forzamos el color de la sugerencia (Hint) a un gris oscuro bien visible
        txtEmail.setHintTextColor(Color.parseColor("#444444"));
        txtPassword.setHintTextColor(Color.parseColor("#444444"));

        // BOTÓN INGRESAR ACTUALIZADO
        btnIngresar.setOnClickListener(v -> {
            String mail = txtEmail.getText().toString().trim();
            String pass = txtPassword.getText().toString().trim();

            if (mail.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Completá los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            new Thread(() -> {
                // Ahora recibimos un int (el ID del usuario en Somee)
                int idUsuario = consultas.validarLogin(mail, pass);

                runOnUiThread(() -> {
                    if (idUsuario > 0) {
                        // Si el ID es mayor a 0, el login es correcto
                        Intent i = new Intent(this, MenuPrincipalActivity.class);

                        // IMPORTANTE: Pasamos el ID para usarlo después en la reserva
                        i.putExtra("USER_ID", idUsuario);

                        startActivity(i);
                        finish();
                    } else {
                        // Si devolvió 0, los datos están mal o no hay conexión
                        Toast.makeText(this, "Credenciales inválidas", Toast.LENGTH_SHORT).show();
                    }
                });
            }).start();
        });

        // BOTÓN REGISTRARSE ACTUALIZADO
        btnRegistrar.setOnClickListener(v -> {
            String mail = txtEmail.getText().toString().trim();

            if (mail.isEmpty()) {
                Toast.makeText(this, "Por favor, ingresá un mail para registrarte", Toast.LENGTH_SHORT).show();
                return;
            }

            new Thread(() -> {
                // Primero validamos si el mail ya está registrado en el sistema
                boolean existe = consultas.existeEmail(mail);

                runOnUiThread(() -> {
                    if (existe) {
                        Toast.makeText(this, "Este correo ya está registrado. Iniciá sesión.", Toast.LENGTH_LONG).show();
                    } else {
                        // Si NO existe, saltamos a la pantalla de Registro Completo
                        Intent intent = new Intent(this, RegistroCompletoActivity.class);
                        intent.putExtra("REG_EMAIL", mail); // Le pasamos el mail pre-cargado
                        startActivity(intent);
                    }
                });
            }).start();
        });
    }

    private void irAlMenuPrincipal() {
        Intent i = new Intent(this, MenuPrincipalActivity.class);
        startActivity(i);
        finish();
    }
}