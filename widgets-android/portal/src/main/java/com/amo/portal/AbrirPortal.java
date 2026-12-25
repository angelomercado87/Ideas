package com.amo.portal;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

/**
 * Abre el portal con la sesión de Claude del celular. El contenido vive en claude.ai:
 * al actualizarlo desde Claude no hace falta reinstalar la app.
 */
public class AbrirPortal extends Activity {
    static final String URL = "https://claude.ai/artifact/NVGZcoSKkHJiUag2oXPsU4";

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        try {
            startActivity(portal(getIntent().getStringExtra("seccion")));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.sin_navegador, Toast.LENGTH_LONG).show();
        }
        finish();
    }

    static Intent portal(String seccion) {
        // Solo nombres de sección; cualquier otra cosa abre el inicio.
        boolean valida = seccion != null && seccion.matches("[a-z]{1,20}");
        Bundle pestana = new Bundle();
        // Pestaña personalizada (Chrome, Edge, Samsung): sin sesión propia, comparte la del navegador.
        pestana.putBinder("android.support.customtabs.extra.SESSION", null);
        pestana.putInt("android.support.customtabs.extra.TOOLBAR_COLOR", 0xFF00499C);
        return new Intent(Intent.ACTION_VIEW, Uri.parse(valida ? URL + "#" + seccion : URL)).putExtras(pestana);
    }
}
