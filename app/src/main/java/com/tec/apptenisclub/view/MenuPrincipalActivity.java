package com.tec.apptenisclub.view;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.tec.apptenisclub.R;
import com.tec.apptenisclub.model.Reserva;
import com.tec.apptenisclub.model.UsuarioConsultas;


import java.util.List;

public class MenuPrincipalActivity extends AppCompatActivity {
    ListView listViewMisReservas;
    Button btnPerfil, btnIrAReservar;
    UsuarioConsultas consultas = new UsuarioConsultas();
    int idUsuarioRecibido;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_principal);

        // 1. Vincular componentes
        listViewMisReservas = findViewById(R.id.listViewMisReservas);
        btnPerfil = findViewById(R.id.btnPerfil);
        btnIrAReservar = findViewById(R.id.btnIrAReservar);

        // 2. Obtener ID del usuario que viene del Login
        idUsuarioRecibido = getIntent().getIntExtra("USER_ID", 0);

        // 3. Cargar reservas apenas inicia
        actualizarListaReservas();

        // --- EVENTOS DE BOTONES ---

        // Ir a elegir canchas
        btnIrAReservar.setOnClickListener(v -> {
            Intent intent = new Intent(this, SeleccionarCanchaActivity.class);
            intent.putExtra("USER_ID", idUsuarioRecibido);
            startActivity(intent);
        });

        // Ir al Perfil (Corregido y dentro de onCreate)
        btnPerfil.setOnClickListener(v -> {
            Intent intent = new Intent(this, PerfilActivity.class);
            intent.putExtra("USER_ID", idUsuarioRecibido);
            startActivity(intent);
        });
    }


    private void actualizarListaReservas() {
        // Definimos una variable local dentro del método
        int id = idUsuarioRecibido;

        new Thread(new Runnable() {
            @Override
            public void run() {
                // Llamamos a la consulta usando el ID que capturamos arriba
                final List<Reserva> lista = consultas.obtenerMisReservasObjetos(id);

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (lista != null) {
                            // Creamos el adapter
                            ReservaAdapter adapter = new ReservaAdapter(MenuPrincipalActivity.this, lista);
                            listViewMisReservas.setAdapter(adapter);
                        }
                    }
                });
            }
        }).start();
    }

    // Si vuelve de reservar, que se actualice la lista sola
    @Override
    protected void onResume() {
        super.onResume();
        actualizarListaReservas();
    }
}