package com.tec.apptenisclub.view;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView; // Cambiado por el control moderno
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.exifinterface.media.ExifInterface;
import com.tec.apptenisclub.R;
import com.tec.apptenisclub.model.UsuarioConsultas;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Calendar;
import java.util.Locale;

public class PerfilActivity extends AppCompatActivity {

    ImageView imgFotoPerfil;
    EditText editNombre, editApellido, editTelefono, editEmail, editDni, editFechaNacimiento;
    AutoCompleteTextView editSpinnerSexo, editSpinnerTipoUsuario; // Cambiado a AutoCompleteTextView
    Button btnGuardar;
    UsuarioConsultas consultas = new UsuarioConsultas();
    int idUsuario;
    Uri nuevaImagenUri;
    String fotoBase64Actual = "";

    String[] opcionesSexo = {"Hombre", "Mujer", "Otro"};
    String[] opcionesSocio = {"Socio", "No Socio"};

    private final ActivityResultLauncher<Intent> photoPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            nuevaImagenUri = result.getData().getData();
                            Bitmap bitmapCorregido = corregirRotacionImagen(nuevaImagenUri);
                            if (bitmapCorregido != null) {
                                imgFotoPerfil.setImageBitmap(bitmapCorregido);
                            }
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        idUsuario = getIntent().getIntExtra("USER_ID", 0);

        imgFotoPerfil = findViewById(R.id.imgFotoPerfil);
        editNombre = findViewById(R.id.editNombre);
        editApellido = findViewById(R.id.editApellido);
        editEmail = findViewById(R.id.editEmail);
        editTelefono = findViewById(R.id.editTelefono);
        editDni = findViewById(R.id.editDni);
        editFechaNacimiento = findViewById(R.id.editFechaNacimiento);
        editSpinnerSexo = findViewById(R.id.editSpinnerSexo);
        editSpinnerTipoUsuario = findViewById(R.id.editSpinnerTipoUsuario);
        btnGuardar = findViewById(R.id.btnGuardarCambios);

        // --- SOLUCIÓN VISUAL: Adaptadores con contraste perfecto para Material 3 dropdown ---
        ArrayAdapter<String> adapterSexo = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, opcionesSexo);
        editSpinnerSexo.setAdapter(adapterSexo);

        ArrayAdapter<String> adapterSocio = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, opcionesSocio);
        editSpinnerTipoUsuario.setAdapter(adapterSocio);

        if (imgFotoPerfil != null) {
            imgFotoPerfil.setOnClickListener(v -> abrirGaleria());
        }

        editFechaNacimiento.setOnClickListener(v -> abrirCalendario());

        cargarDatos();

        btnGuardar.setOnClickListener(v -> {
            String nom = editNombre.getText().toString().trim();
            String ape = editApellido.getText().toString().trim();
            String tel = editTelefono.getText().toString().trim();
            String dni = editDni.getText().toString().trim();
            String fecha = editFechaNacimiento.getText().toString().trim();
            String sexo = editSpinnerSexo.getText().toString(); // .getText() para AutoCompleteTextView
            String tipo = editSpinnerTipoUsuario.getText().toString(); // .getText() para AutoCompleteTextView

            if (nom.isEmpty() || ape.isEmpty() || dni.isEmpty() || fecha.isEmpty()) {
                Toast.makeText(this, "Por favor, completá los campos obligatorios", Toast.LENGTH_SHORT).show();
                return;
            }

            String fotoAEnviar = fotoBase64Actual;
            if (nuevaImagenUri != null) {
                Bitmap bitmapParaGuardar = corregirRotacionImagen(nuevaImagenUri);
                fotoAEnviar = convertirBitmapABase64(bitmapParaGuardar);
            }

            final String fotoFinal = fotoAEnviar;

            new Thread(() -> {
                boolean ok = consultas.actualizarPerfilCompleto(idUsuario, nom, ape, tel, dni, sexo, tipo, fecha, fotoFinal);
                runOnUiThread(() -> {
                    if (ok) {
                        Toast.makeText(this, "¡Perfil actualizado con éxito!", Toast.LENGTH_LONG).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Error al guardar los cambios en el servidor.", Toast.LENGTH_SHORT).show();
                    }
                });
            }).start();
        });
    }

    private void cargarDatos() {
        new Thread(() -> {
            String[] datos = consultas.obtenerDatosPerfil(idUsuario);
            runOnUiThread(() -> {
                if (datos[0] != null) {
                    editNombre.setText(datos[0]);
                    editApellido.setText(datos[1]);
                    editTelefono.setText(datos[2]);
                    editEmail.setText(datos[3]);
                    editDni.setText(datos[4]);
                    editFechaNacimiento.setText(datos[7]);

                    if (datos[8] != null && !datos[8].isEmpty()) {
                        fotoBase64Actual = datos[8];
                        try {
                            byte[] decodedString = Base64.decode(fotoBase64Actual, Base64.DEFAULT);
                            Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                            if (imgFotoPerfil != null && decodedByte != null) {
                                imgFotoPerfil.setImageBitmap(decodedByte);
                            }
                        } catch (Exception e) {
                            Log.e("PERFIL_FOTO", "Error renderizando foto: " + e.getMessage());
                        }
                    }

                    // Pre-seleccionar en AutoCompleteTextView moderno
                    if (datos[5] != null) editSpinnerSexo.setText(datos[5], false);
                    if (datos[6] != null) editSpinnerTipoUsuario.setText(datos[6], false);
                }
            });
        }).start();
    }

    private void abrirGaleria() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        photoPickerLauncher.launch(Intent.createChooser(intent, "Selecciona una nueva foto de perfil"));
    }

    private void abrirCalendario() {
        final Calendar c = Calendar.getInstance();
        int anio = c.get(Calendar.YEAR) - 25;
        int mes = c.get(Calendar.MONTH);
        int dia = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog picker = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String fecha = String.format(Locale.getDefault(), "%02d-%02d-%04d", dayOfMonth, (month + 1), year);
            editFechaNacimiento.setText(fecha);
        }, anio, mes, dia);
        picker.show();
    }

    private Bitmap corregirRotacionImagen(Uri uri) {
        if (uri == null) return null;
        try {
            InputStream input = getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(input);
            if (input != null) input.close();

            InputStream exifInput = getContentResolver().openInputStream(uri);
            ExifInterface exifInterface = new ExifInterface(exifInput);
            int orientation = exifInterface.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            if (exifInput != null) exifInput.close();

            int rotationDegrees = 0;
            switch (orientation) {
                case ExifInterface.ORIENTATION_ROTATE_90: rotationDegrees = 90; break;
                case ExifInterface.ORIENTATION_ROTATE_180: rotationDegrees = 180; break;
                case ExifInterface.ORIENTATION_ROTATE_270: rotationDegrees = 270; break;
            }

            if (rotationDegrees != 0) {
                Matrix matrix = new Matrix();
                matrix.postRotate(rotationDegrees);
                return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
            }
            return bitmap;
        } catch (Exception e) {
            Log.e("ROTACION_ERROR", "Error al enderezar: " + e.getMessage());
            return null;
        }
    }

    private String convertirBitmapABase64(Bitmap bitmap) {
        if (bitmap == null) return "";
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream);
            byte[] bytes = outputStream.toByteArray();
            return Base64.encodeToString(bytes, Base64.DEFAULT);
        } catch (Exception e) {
            return "";
        }
    }
}