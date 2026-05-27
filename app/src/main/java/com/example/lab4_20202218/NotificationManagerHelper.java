package com.example.lab4_20202218;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class NotificationManagerHelper {

    public static final String CANAL_ANUAL_ID = "canal_anual";
    public static final String CANAL_UNICO_ID = "canal_unico";

    public static void crearCanales(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);

            NotificationChannel canalAnual = new NotificationChannel(
                    CANAL_ANUAL_ID,
                    "Eventos Anuales",
                    NotificationManager.IMPORTANCE_HIGH
            );
            canalAnual.setDescription("Notificaciones para eventos anuales");

            NotificationChannel canalUnico = new NotificationChannel(
                    CANAL_UNICO_ID,
                    "Eventos Únicos",
                    NotificationManager.IMPORTANCE_DEFAULT
            );

            manager.createNotificationChannel(canalAnual);
            manager.createNotificationChannel(canalUnico);
        }
    }

    public static void programarNotificacion(Context context, Evento evento) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, NotificationReceiver.class);

        intent.putExtra("titulo", evento.getNombre());
        intent.putExtra("esAnual", evento.isEsAnual());

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                evento.getId().hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        long tiempoNotificacion = evento.getFechaMilisegundos() - ((long) evento.getDiasAvisoPrevio() * 24 * 60 * 60 * 1000);

        if (alarmManager != null) {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, tiempoNotificacion, pendingIntent);
        }
    }

    public static void cancelarNotificacion(Context context, Evento evento) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, NotificationReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                evento.getId().hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }
    }
}