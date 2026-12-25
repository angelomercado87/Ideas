package com.amo.widgets;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ContentUris;
import android.content.Intent;
import android.os.Bundle;
import android.provider.CalendarContract;

/** Abre el evento tocado en la app de calendario del celular. */
public class AbrirEvento extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Intent o = getIntent();
        try {
            startActivity(new Intent(Intent.ACTION_VIEW)
                    .setData(ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, o.getLongExtra("id", 0)))
                    .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, o.getLongExtra("inicio", 0))
                    .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, o.getLongExtra("fin", 0)));
        } catch (ActivityNotFoundException e) {
            startActivity(new Intent(this, MainActivity.class));
        }
        finish();
    }
}
