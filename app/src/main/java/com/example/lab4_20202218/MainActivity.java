package com.example.lab4_20202218;

import android.content.Intent;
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

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvEmptyState;
    private CalendarView calendarView;
    private List<Evento> listaEventos;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        NotificationManagerHelper.crearCanales(this);

        recyclerView = findViewById(R.id.recyclerViewEventos);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        Button btnAdd = findViewById(R.id.btnAddEvent);
        Button btnVerCalendario = findViewById(R.id.btnVerCalendario);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        listaEventos = StorageHelper.cargarEventos(this);
        actualizarUI(listaEventos);

        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, FormularioActivity.class);
            startActivity(intent);
        });


        btnVerCalendario.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CalendarioActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        listaEventos = StorageHelper.cargarEventos(this);
        actualizarUI(listaEventos);
    }

    private void actualizarUI(List<Evento> eventos) {
        if (eventos.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            tvEmptyState.setText("No hay eventos programados");
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            EventoAdapter adapter = new EventoAdapter(eventos, this);
            recyclerView.setAdapter(adapter);

        }
    }
}