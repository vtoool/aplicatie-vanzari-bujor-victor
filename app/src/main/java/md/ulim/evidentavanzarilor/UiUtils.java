package md.ulim.evidentavanzarilor;

import android.app.AlertDialog;
import android.content.Context;

import java.util.Calendar;
import java.util.Locale;

/** Functii mici, comune mai multor ecrane: dialoguri si formate de data. */
public final class UiUtils {

    private UiUtils() {
    }

    /** Dialog de confirmare pentru actiunile distructive (stergere). */
    public static void showConfirmDialog(Context context, String title, String message,
                                         Runnable onConfirm) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Șterge", (dialog, which) -> onConfirm.run())
                .setNegativeButton("Anulează", (dialog, which) -> dialog.cancel())
                .setCancelable(true)
                .show();
    }

    public static void showInfoDialog(Context context, String title, String message) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Am înțeles", null)
                .show();
    }

    /** "2026-11-02" -> "02.11.2026" */
    public static String formatDateRo(String isoDate) {
        if (isoDate == null || isoDate.length() != 10) {
            return isoDate == null ? "" : isoDate;
        }
        return isoDate.substring(8, 10) + "." + isoDate.substring(5, 7) + "." + isoDate.substring(0, 4);
    }

    /** Calendar -> "yyyy-MM-dd" (formatul pastrat in baza de date). */
    public static String toIsoDate(Calendar cal) {
        return String.format(Locale.US, "%04d-%02d-%02d",
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH));
    }

    /** "yyyy-MM-dd" -> Calendar (pentru DatePicker). */
    public static Calendar parseIsoDate(String isoDate) {
        Calendar cal = Calendar.getInstance();
        if (isoDate != null && isoDate.length() == 10) {
            try {
                int year = Integer.parseInt(isoDate.substring(0, 4));
                int month = Integer.parseInt(isoDate.substring(5, 7)) - 1;
                int day = Integer.parseInt(isoDate.substring(8, 10));
                cal.set(year, month, day);
            } catch (NumberFormatException ignored) {
                // ramane data curenta
            }
        }
        return cal;
    }

    /** Validare simpla de e-mail optional: trebuie sa contina "@" si "." dupa "@". */
    public static boolean isValidOptionalEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return true;
        }
        String e = email.trim();
        int at = e.indexOf('@');
        return at > 0 && e.indexOf('.', at) > at + 1 && !e.contains(" ");
    }
}
