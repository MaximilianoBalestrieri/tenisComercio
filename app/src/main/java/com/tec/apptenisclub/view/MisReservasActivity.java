package com.tec.apptenisclub.view;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.tec.apptenisclub.R;
import com.tec.apptenisclub.model.Reserva; // IMPORTANTE
import com.tec.apptenisclub.model.UsuarioConsultas;

import java.util.List;

public class MisReservasActivity extends AppCompatActivity {
    ListView listView;
    UsuarioConsultas consultas = new UsuarioConsultas();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mis_reservas);

        listView = findViewById(R.id.listViewMisReservas);
        int idUsuario = getIntent().getIntExtra("USER_ID", 0);

        cargarReservas(idUsuario);
    }

    private void cargarReservas(int idUsuario) {
        // Hacemos una copia final para el hilo por seguridad
        final int idConsultar = idUsuario;

        new Thread(() -> {
            // 1. Llamamos al método nuevo que devuelve objetos Reserva
            List<Reserva> lista = consultas.obtenerMisReservasObjetos(idConsultar);

            runOnUiThread(() -> {
                if (lista == null || lista.isEmpty()) {
                    Toast.makeText(this, "No tienes reservas aún", Toast.LENGTH_SHORT).show();
                } else {
                    // 2. Usamos el ReservaAdapter para que se vea en Verde/Gris
                    ReservaAdapter adapter = new ReservaAdapter(this, lista);
                    listView.setAdapter(adapter);
                }
            });
        }).start();
    }
}