package com.example.lab4_20202218;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;
import java.util.List;
import java.util.UUID;

public class FormularioActivity extends AppCompatActivity {

    private EditText etNombre, etFecha, etHora;
    private Spinner spPeriodicidad, spAviso;
    private long fechaSeleccionadaMillis = 0;
    private String horaSeleccionada = "00:00";

    private Evento eventoAEditar = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulario);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etNombre = findViewById(R.id.etNombreEvento);
        etFecha = findViewById(R.id.etFechaEvento);
        etHora = findViewById(R.id.etHoraEvento);
        spPeriodicidad = findViewById(R.id.spPeriodicidad);
        spAviso = findViewById(R.id.spAviso);
        Button btnGuardar = findViewById(R.id.btnGuardarEvento);

        String[] opcionesPeriodicidad = {"Única vez", "Anual"};
        spPeriodicidad.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, opcionesPeriodicidad));

        String[] opcionesAviso = {"El mismo día", "1 día antes", "3 días antes", "1 semana antes"};
        spAviso.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, opcionesAviso));

        etFecha.setOnClickListener(v -> mostrarDatePicker());
        etHora.setOnClickListener(v -> mostrarTimePicker());

        if (getIntent().hasExtra("evento_editar")) {
            eventoAEditar = (Evento) getIntent().getSerializableExtra("evento_editar");
            cargarDatosParaEdicion();
        }

        btnGuardar.setOnClickListener(v -> guardarOEditarEvento());
        Button btnVolver = findViewById(R.id.btnVolver);
        btnVolver.setOnClickListener(v -> finish());
    }

    private void mostrarDatePicker() {
        Calendar calendario = Calendar.getInstance();
        DatePickerDialog dpd = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            etFecha.setText(dayOfMonth + "/" + (month + 1) + "/" + year);

            Calendar c = Calendar.getInstance();
            c.set(Calendar.YEAR, year);
            c.set(Calendar.MONTH, month);
            c.set(Calendar.DAY_OF_MONTH, dayOfMonth);

            c.set(Calendar.HOUR_OF_DAY, 0);
            c.set(Calendar.MINUTE, 0);
            c.set(Calendar.SECOND, 0);
            c.set(Calendar.MILLISECOND, 0);

            fechaSeleccionadaMillis = c.getTimeInMillis();
        }, calendario.get(Calendar.YEAR), calendario.get(Calendar.MONTH), calendario.get(Calendar.DAY_OF_MONTH));
        dpd.show();
    }

    private void mostrarTimePicker() {
        Calendar calendario = Calendar.getInstance();
        TimePickerDialog tpd = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            horaSeleccionada = String.format("%02d:%02d", hourOfDay, minute);
            etHora.setText(horaSeleccionada);
        }, calendario.get(Calendar.HOUR_OF_DAY), calendario.get(Calendar.MINUTE), true);
        tpd.show();
    }

    private void cargarDatosParaEdicion() {
        etNombre.setText(eventoAEditar.getNombre());
        etHora.setText(eventoAEditar.getHora());
        horaSeleccionada = eventoAEditar.getHora();
        fechaSeleccionadaMillis = eventoAEditar.getFechaMilisegundos();

        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(fechaSeleccionadaMillis);
        etFecha.setText(c.get(Calendar.DAY_OF_MONTH) + "/" + (c.get(Calendar.MONTH) + 1) + "/" + c.get(Calendar.YEAR));

        spPeriodicidad.setSelection(eventoAEditar.isEsAnual() ? 1 : 0);

        int dias = eventoAEditar.getDiasAvisoPrevio();
        if (dias == 0) spAviso.setSelection(0);
        else if (dias == 1) spAviso.setSelection(1);
        else if (dias == 3) spAviso.setSelection(2);
        else if (dias == 7) spAviso.setSelection(3);
    }

    private void guardarOEditarEvento() {
        String nombre = etNombre.getText().toString();
        if (nombre.isEmpty() || fechaSeleccionadaMillis == 0) {
            Toast.makeText(this, "Completa los datos", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean esAnual = spPeriodicidad.getSelectedItemPosition() == 1;

        int diasAviso = 0;
        int avisoPos = spAviso.getSelectedItemPosition();
        if (avisoPos == 1) diasAviso = 1;
        else if (avisoPos == 2) diasAviso = 3;
        else if (avisoPos == 3) diasAviso = 7;

        List<Evento> lista = StorageHelper.cargarEventos(this);

        if (eventoAEditar != null) {
            NotificationManagerHelper.cancelarNotificacion(this, eventoAEditar);

            for (int i = 0; i < lista.size(); i++) {
                if (lista.get(i).getId().equals(eventoAEditar.getId())) {
                    Evento actualizado = new Evento(eventoAEditar.getId(), nombre, fechaSeleccionadaMillis, horaSeleccionada, esAnual, diasAviso);
                    lista.set(i, actualizado);
                    NotificationManagerHelper.programarNotificacion(this, actualizado);
                    break;
                }
            }
            Toast.makeText(this, "Evento actualizado", Toast.LENGTH_SHORT).show();
        } else {
            Evento nuevoEvento = new Evento(UUID.randomUUID().toString(), nombre, fechaSeleccionadaMillis, horaSeleccionada, esAnual, diasAviso);
            lista.add(nuevoEvento);
            NotificationManagerHelper.programarNotificacion(this, nuevoEvento);
            Toast.makeText(this, "Evento guardado", Toast.LENGTH_SHORT).show();
        }

        StorageHelper.guardarEventos(this, lista);
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}