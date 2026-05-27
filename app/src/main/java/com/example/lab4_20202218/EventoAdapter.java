package com.example.lab4_20202218;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity; // <--- Cambio a AppCompatActivity genérico
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EventoAdapter extends RecyclerView.Adapter<EventoAdapter.EventoViewHolder> {

    private List<Evento> listaEventos;
    private AppCompatActivity activity;

    public EventoAdapter(List<Evento> listaEventos, AppCompatActivity activity) {
        this.listaEventos = listaEventos;
        this.activity = activity;
    }

    @NonNull
    @Override
    public EventoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_evento, parent, false);
        return new EventoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventoViewHolder holder, int position) {
        Evento evento = listaEventos.get(position);

        holder.tvNombre.setText(evento.getNombre());

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        holder.tvFecha.setText(sdf.format(new Date(evento.getFechaMilisegundos())) + " " + evento.getHora());

        long diff = evento.getFechaMilisegundos() - System.currentTimeMillis();
        if (diff > 0) {
            long dias = diff / (24 * 60 * 60 * 1000);
            long horas = (diff / (60 * 60 * 1000)) % 24;
            holder.tvTiempoRestante.setText("Faltan: " + dias + " dias y " + horas + " horas");
        } else {
            holder.tvTiempoRestante.setText("Es hoy el evento");
        }

        if (evento.isEsAnual()) {
            holder.cardView.setCardBackgroundColor(Color.parseColor("#E8F5E9"));
        } else {
            holder.cardView.setCardBackgroundColor(Color.parseColor("#E3F2FD"));
        }

        holder.btnEliminar.setOnClickListener(v -> {
            new AlertDialog.Builder(activity)
                    .setTitle("Eliminar")
                    .setMessage("¿quieres eliminar el evento?")
                    .setPositiveButton("Sí", (dialog, which) -> {
                        NotificationManagerHelper.cancelarNotificacion(activity, evento);

                        listaEventos.remove(position);
                        StorageHelper.guardarEventos(activity, listaEventos);
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, listaEventos.size());
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(activity, FormularioActivity.class);
            intent.putExtra("evento_editar", evento);
            activity.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return listaEventos.size();
    }

    public static class EventoViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvFecha, tvTiempoRestante;
        Button btnEliminar;
        CardView cardView;

        public EventoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvItemNombre);
            tvFecha = itemView.findViewById(R.id.tvItemFecha);
            tvTiempoRestante = itemView.findViewById(R.id.tvItemTiempo);
            btnEliminar = itemView.findViewById(R.id.btnItemEliminar);
            cardView = (CardView) itemView;
        }
    }
}