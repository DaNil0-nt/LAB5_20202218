package com.example.lab4_20202218;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class CalendarioActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvEmptyState;
    private List<Evento> listaEventos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_calendario);

        CalendarView calendarView = findViewById(R.id.calendarView);
        recyclerView = findViewById(R.id.recyclerViewEventosCalendario);
        tvEmptyState = findViewById(R.id.tvEmptyStateCalendario);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        listaEventos = StorageHelper.cargarEventos(this);
        Calendar hoy = Calendar.getInstance();
        hoy.set(Calendar.HOUR_OF_DAY, 0);
        hoy.set(Calendar.MINUTE, 0);
        hoy.set(Calendar.SECOND, 0);
        hoy.set(Calendar.MILLISECOND, 0);

        long hoyMillis = hoy.getTimeInMillis();
        List<Evento> eventosDeHoy = new ArrayList<>();

        for (Evento e : listaEventos) {
            if (e.getFechaMilisegundos() == hoyMillis) {
                eventosDeHoy.add(e);
            }
        }

        actualizarLista(eventosDeHoy);

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            List<Evento> filteredList = new ArrayList<>();

            Calendar fechaSeleccionada = Calendar.getInstance();
            fechaSeleccionada.set(Calendar.YEAR, year);
            fechaSeleccionada.set(Calendar.MONTH, month);
            fechaSeleccionada.set(Calendar.DAY_OF_MONTH, dayOfMonth);

            fechaSeleccionada.set(Calendar.HOUR_OF_DAY, 0);
            fechaSeleccionada.set(Calendar.MINUTE, 0);
            fechaSeleccionada.set(Calendar.SECOND, 0);
            fechaSeleccionada.set(Calendar.MILLISECOND, 0);

            long seleccionMillis = fechaSeleccionada.getTimeInMillis();

            for (Evento e : listaEventos) {
            if (e.getFechaMilisegundos() == seleccionMillis) {
                filteredList.add(e);
            }

            }
            actualizarLista(filteredList);
        });
        Button btnVolver = findViewById(R.id.btnVolver);
        btnVolver.setOnClickListener(v -> finish());
    }

    private void actualizarLista(List<Evento> eventos) {
        if (eventos.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            EventoAdapter adapter = new EventoAdapter(eventos, this);
            recyclerView.setAdapter(adapter);
        }
    }


}