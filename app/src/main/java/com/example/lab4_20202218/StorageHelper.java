package com.example.lab4_20202218;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class StorageHelper {
    private static final String PREF_NAME = "EventosAppPrefs";
    private static final String KEY_EVENTOS = "lista_eventos";

    public static void guardarEventos(Context context, List<Evento> eventos) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        Gson gson = new Gson();
        String json = gson.toJson(eventos);

        editor.putString(KEY_EVENTOS, json);
        editor.apply();
    }

    public static List<Evento> cargarEventos(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = sharedPreferences.getString(KEY_EVENTOS, null);

        if (json == null) {
            return new ArrayList<>();
        }

        Gson gson = new Gson();
        Type type = new TypeToken<ArrayList<Evento>>() {}.getType();
        return gson.fromJson(json, type);
    }
}