package com.tec.apptenisclub.view;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.tec.apptenisclub.model.Reserva;

import java.util.List;

public class ReservaAdapter extends ArrayAdapter<Reserva> {
    public ReservaAdapter(Context context, List<Reserva> reservas) {
        super(context, 0, reservas);
    }
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Reserva res = getItem(position);
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(android.R.layout.simple_list_item_1, parent, false);
        }

        TextView tv = convertView.findViewById(android.R.id.text1);

        // USAMOS LOS GETTERS AQUÍ (Esto quita el error en rojo)
        tv.setText("🎾 Cancha: " + res.getNombreCancha() +
                "\n📅 Fecha: " + res.getFecha() +
                " - ⏰ " + res.getHora());

        // --- LÓGICA DE COLORES ---
        if (res.isPasada()) {
            // Reserva que ya pasó (Gris)
            tv.setTextColor(Color.parseColor("#555555"));
            convertView.setBackgroundColor(Color.parseColor("#E0E0E0"));
        } else {
            // Reserva pendiente (Verde)
            tv.setTextColor(Color.parseColor("#1B5E20")); // Verde oscuro profesional
            convertView.setBackgroundColor(Color.parseColor("#CCFFCC"));
        }

        return convertView;
    }
}