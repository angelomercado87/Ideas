package com.amo.widgets;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

public class AgendaWidget extends Base {
    @Override String titulo() { return "Agenda"; }

    @Override PendingIntent alTocarFila(Context c) {
        return PendingIntent.getActivity(c, 1, new Intent(c, AbrirEvento.class), Datos.MUTABLE);
    }
}
