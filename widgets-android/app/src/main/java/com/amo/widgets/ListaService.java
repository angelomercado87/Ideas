package com.amo.widgets;

import android.content.Context;
import android.content.Intent;
import android.os.Binder;
import android.os.Build;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;
import java.util.ArrayList;
import java.util.List;

public class ListaService extends RemoteViewsService {
    @Override public RemoteViewsFactory onGetViewFactory(Intent i) {
        return new Lista(getApplicationContext(), "AgendaWidget".equals(i.getStringExtra("tipo")));
    }

    static class Lista implements RemoteViewsFactory {
        private final Context c;
        private final boolean agenda;
        private List<Datos.Fila> filas = new ArrayList<>();

        Lista(Context c, boolean agenda) { this.c = c; this.agenda = agenda; }

        @Override public void onDataSetChanged() {
            // La llamada viene del launcher; se leen los datos con los permisos de esta app.
            long id = Binder.clearCallingIdentity();
            try { filas = agenda ? Datos.agenda(c) : Datos.pendientes(c); }
            finally { Binder.restoreCallingIdentity(id); }
        }

        @Override public RemoteViews getViewAt(int n) {
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.fila);
            if (n >= filas.size()) return v;
            Datos.Fila f = filas.get(n);
            v.setTextViewText(R.id.principal, f.principal);
            v.setTextViewText(R.id.detalle, f.detalle);
            color(v, R.id.principal, f.hecho ? R.color.secundario : R.color.texto);
            color(v, R.id.detalle, f.alerta ? R.color.alerta : R.color.secundario);
            v.setOnClickFillInIntent(R.id.fila, f.toque == null ? new Intent() : f.toque);
            return v;
        }

        /** Desde Android 12 el color sigue solo al modo claro/oscuro; antes, cambia al actualizar. */
        private void color(RemoteViews v, int vista, int color) {
            if (Build.VERSION.SDK_INT >= 31) v.setColor(vista, "setTextColor", color);
            else v.setTextColor(vista, c.getColor(color));
        }

        @Override public void onCreate() {}
        @Override public void onDestroy() {}
        @Override public int getCount() { return filas.size(); }
        @Override public RemoteViews getLoadingView() { return null; }
        @Override public int getViewTypeCount() { return 1; }
        @Override public long getItemId(int n) { return n; }
        @Override public boolean hasStableIds() { return false; }
    }
}
