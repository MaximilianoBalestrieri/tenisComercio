package com.tec.apptenisclub.view;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.tec.apptenisclub.R;
import com.tec.apptenisclub.model.UsuarioConsultas;
import java.io.ByteArrayOutputStream;
import java.util.Calendar;
import java.util.Locale;

public class RegistroCompletoActivity extends AppCompatActivity {

    ImageView imgFoto;
    EditText regNombre, regApellido, regEmail, regTelefono, regDni, regFechaNacimiento, regPassword, regRepetirPassword;
    Spinner spSexo, spTipoUsuario;
    Button btnAceptar;
    UsuarioConsultas consultas = new UsuarioConsultas();
    Uri imagenUri; // Guarda la ruta local de la foto por ahora

    // --- EL LANZADOR MODERNO PARA LA GALERÍA ---
    private final ActivityResultLauncher<Intent> photoPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            imagenUri = result.getData().getData();
                            imgFoto.setImageURI(imagenUri);
                            imgFoto.setScaleType(ImageView.ScaleType.CENTER_CROP); // Ajusta la foto al círculo
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro_completo);

        // Vincular componentes
        imgFoto = findViewById(R.id.imgFotoRegistro);
        regNombre = findViewById(R.id.regNombre);
        regApellido = findViewById(R.id.regApellido);
        regEmail = findViewById(R.id.regEmail);
        regTelefono = findViewById(R.id.regTelefono);
        regDni = findViewById(R.id.regDni);
        regFechaNacimiento = findViewById(R.id.regFechaNacimiento);
        regPassword = findViewById(R.id.regPassword);
        regRepetirPassword = findViewById(R.id.regRepetirPassword);
        spSexo = findViewById(R.id.spSexo);
        spTipoUsuario = findViewById(R.id.spTipoUsuario);
        btnAceptar = findViewById(R.id.btnAceptarRegistro);

        // Recibir email de MainActivity
        String emailRecibido = getIntent().getStringExtra("REG_EMAIL");
        regEmail.setText(emailRecibido);

        // --- CONFIGURACIÓN DE DESPLEGABLES COMPATIBLE CON TODAS LAS VERSIONES ---
        String[] opcionesSexo = {"Hombre", "Mujer", "Otro"};
        ArrayAdapter<String> adapterSexo = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, opcionesSexo);
        adapterSexo.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSexo.setAdapter(adapterSexo);

        String[] opcionesSocio = {"Socio", "No Socio"};
        ArrayAdapter<String> adapterSocio = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, opcionesSocio);
        adapterSocio.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spTipoUsuario.setAdapter(adapterSocio);

        // Evento para abrir la galería y cargar foto
        imgFoto.setOnClickListener(v -> abrirGaleria());

        // Evento Selector de Fecha
        regFechaNacimiento.setOnClickListener(v -> abrirCalendario());

        // Evento Final Procesar Registro
        btnAceptar.setOnClickListener(v -> procesarRegistro());
    }

    private void abrirGaleria() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        photoPickerLauncher.launch(Intent.createChooser(intent, "Selecciona una foto para tu perfil"));
    }

    private void abrirCalendario() {
        final Calendar c = Calendar.getInstance();
        int anio = c.get(Calendar.YEAR) - 20; // Sugiere 20 años atrás por defecto
        int mes = c.get(Calendar.MONTH);
        int dia = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog picker = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String fecha = String.format(Locale.getDefault(), "%02d-%02d-%04d", dayOfMonth, (month + 1), year);
            regFechaNacimiento.setText(fecha);
        }, anio, mes, dia);
        picker.show();
    }

    private void procesarRegistro() {
        String nom = regNombre.getText().toString().trim();
        String ape = regApellido.getText().toString().trim();
        String mail = regEmail.getText().toString().trim();
        String tel = regTelefono.getText().toString().trim();
        String dni = regDni.getText().toString().trim();
        String fecha = regFechaNacimiento.getText().toString().trim();
        String pass = regPassword.getText().toString().trim();
        String passRepetida = regRepetirPassword.getText().toString().trim();
        String sexo = spSexo.getSelectedItem().toString();
        String tipo = spTipoUsuario.getSelectedItem().toString();

        // Validaciones Obligatorias de Interfaz
        if (nom.isEmpty() || ape.isEmpty() || dni.isEmpty() || fecha.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Por favor, completá todos los campos obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!pass.equals(passRepetida)) {
            Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
            return;
        }

        // --- SOLUCIÓN: Generamos la variable fotoString procesando el URI ---
        String fotoString = convertirUriABase64(imagenUri);

        new Thread(() -> {
            // Mandamos los nuevos parámetros extendidos a Somee con la foto en formato texto
            boolean registrado = consultas.registrarUsuarioCompleto(nom, ape, tel, mail, pass, dni, sexo, tipo, fecha, fotoString);

            runOnUiThread(() -> {
                if (registrado) {
                    Toast.makeText(this, "¡Registro Exitoso! Ya podés ingresar.", Toast.LENGTH_LONG).show();
                    finish(); // Cierra esta vista y vuelve al login solo
                } else {
                    Toast.makeText(this, "Fallo en la conexión o datos erróneos.", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    // --- FUNCIÓN AUXILIAR PARA COMPRIMIR Y CONVERTIR LA IMAGEN A BASE64 ---
    private String convertirUriABase64(Uri uri) {
        if (uri == null) return ""; // Si no hay foto, devuelve vacío sin romper nada
        try {
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), uri);

            // Comprimimos la imagen al 70% para que sea liviana en Somee y vuele en tus Cards de ASP.NET Core
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream);
            byte[] bytes = outputStream.toByteArray();

            // Retorna el string Base64 codificado listo para SQL Server
            return Base64.encodeToString(bytes, Base64.DEFAULT);
        } catch (Exception e) {
            Log.e("FOTO_ERROR", "Error al procesar la imagen: " + e.getMessage());
            return "";
        }
    }
}