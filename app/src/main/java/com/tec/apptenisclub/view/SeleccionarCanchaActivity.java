package com.tec.apptenisclub.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.tec.apptenisclub.R;
import com.tec.apptenisclub.model.Cancha;
import com.tec.apptenisclub.model.UsuarioConsultas;

import java.util.List;

public class SeleccionarCanchaActivity extends AppCompatActivity {
    ListView listView;
    UsuarioConsultas consultas = new UsuarioConsultas();
    int idUsuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seleccionar_cancha);

        listView = findViewById(R.id.listViewCanchasDisponibles);
        idUsuario = getIntent().getIntExtra("USER_ID", 0);

        cargarCanchas();

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Cancha seleccionada = (Cancha) parent.getItemAtPosition(position);
            Intent intent = new Intent(this, ReservaActivity.class);

            // Seguimos pasando el ID del usuario como una posta
            intent.putExtra("USER_ID", idUsuario);
            intent.putExtra("ID_CANCHA", seleccionada.getId());
            intent.putExtra("NOMBRE_CANCHA", seleccionada.getNombre());
            startActivity(intent);

            // Opcional: cerramos esta pantalla para que al volver de reservar
            // el usuario caiga directo en el Menú Principal y vea su reserva
            finish();
        });
    }

    private void cargarCanchas() {
        new Thread(() -> {
            List<Cancha> lista = consultas.obtenerCanchas();
            runOnUiThread(() -> {
                ArrayAdapter<Cancha> adapter = new ArrayAdapter<>(this,
                        android.R.layout.simple_list_item_1, lista);
                listView.setAdapter(adapter);
            });
        }).start();
    }
}