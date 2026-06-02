package com.tec.apptenisclub.view;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.tec.apptenisclub.R;
import com.tec.apptenisclub.model.UsuarioConsultas;

public class ReservaActivity extends AppCompatActivity {
    TextView lblCancha;
    DatePicker datePicker;
    Spinner spinnerHoras;
    Button btnConfirmar;
    int idCancha;
    UsuarioConsultas consultas = new UsuarioConsultas();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reserva);

        lblCancha = findViewById(R.id.lblCanchaSeleccionada);
        datePicker = findViewById(R.id.datePicker);
        spinnerHoras = findViewById(R.id.spinnerHoras);
        btnConfirmar = findViewById(R.id.btnConfirmarReserva);

        // Recibimos los datos de la pantalla anterior
        idCancha = getIntent().getIntExtra("ID_CANCHA", 0);
        String nombreCancha = getIntent().getStringExtra("NOMBRE_CANCHA");
        lblCancha.setText(" " + nombreCancha);

        // Cargamos horarios fijos (ejemplo: de 08:00 a 22:00)
        String[] horas = {"08:00", "09:00", "10:00", "11:00", "12:00", "16:00", "17:00", "18:00", "19:00", "20:00", "21:00", "22:00"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, horas);
        spinnerHoras.setAdapter(adapter);

        btnConfirmar.setOnClickListener(v -> realizarReserva());
    }

    private void realizarReserva() {
        // 1. Formatear la fecha correctamente (YYYY-MM-DD)
        int dia = datePicker.getDayOfMonth();
        int mes = datePicker.getMonth() + 1;
        int anio = datePicker.getYear();

        // El %02d asegura que el número tenga siempre 2 dígitos (ej: 05 en vez de 5)
        String fechaFormateada = String.format("%04d-%02d-%02d", anio, mes, dia);
        String hora = spinnerHoras.getSelectedItem().toString();

        // 2. Recuperar el ID del usuario real que pasamos desde el Login
        // Si por alguna razón no llega, usamos 1 por defecto para que no explote
        int idUsuarioReal = getIntent().getIntExtra("USER_ID", 1);

        new Thread(() -> {
            // 3. Intentar guardar en Somee
            boolean ok = consultas.guardarReserva(idUsuarioReal, idCancha, fechaFormateada, hora);

            runOnUiThread(() -> {
                if (ok) {
                    Toast.makeText(this, "¡Reserva confirmada!", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    // Si entra acá y la tabla está vacía, es porque hubo un error en el SQL
                    // Revisa el Logcat con la etiqueta SQL_DEBUG
                    Toast.makeText(this, "No se pudo realizar la reserva. Verifique si el horario está disponible.", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }
}