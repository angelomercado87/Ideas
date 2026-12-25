package com.amo.portal;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.content.Intent;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class AbrirPortalTest {
    @Test public void abreElPortalYSeCierra() {
        AbrirPortal a = Robolectric.buildActivity(AbrirPortal.class).create().get();
        Intent i = shadowOf(a).getNextStartedActivity();
        assertEquals(Intent.ACTION_VIEW, i.getAction());
        assertEquals(AbrirPortal.URL, i.getDataString());
        assertTrue(a.isFinishing());
    }

    @Test public void accesoDirectoAbreSuSeccion() {
        Intent acceso = new Intent(RuntimeEnvironment.getApplication(), AbrirPortal.class).putExtra("seccion", "kpis");
        AbrirPortal a = Robolectric.buildActivity(AbrirPortal.class, acceso).create().get();
        assertEquals(AbrirPortal.URL + "#kpis", shadowOf(a).getNextStartedActivity().getDataString());
    }

    @Test public void seccionInvalidaAbreElInicio() {
        assertEquals(AbrirPortal.URL, AbrirPortal.portal("../otra?x=1").getDataString());
        assertEquals(AbrirPortal.URL, AbrirPortal.portal(null).getDataString());
    }
}
