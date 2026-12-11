package md.ulim.evidentavanzarilor;

import java.util.Locale;

/**
 * Conversii intre lei (format pentru utilizator, ex. "18,50")
 * si bani (unitatea intreaga pastrata in baza de date, ex. 1850).
 * Lucrul cu intregi evita erorile de rotunjire specifice numerelor reale.
 */
public final class MoneyUtils {

    private MoneyUtils() {
    }

    /** 1850 -> "18,50 MDL" ; 1299900 -> "12999,00 MDL" */
    public static String format(long bani) {
        long semne = bani < 0 ? -1 : 1;
        long abs = Math.abs(bani);
        long lei = abs / 100;
        long rest = abs % 100;
        String valoare = String.format(Locale.US, "%d,%02d MDL", lei, rest);
        return semne < 0 ? "-" + valoare : valoare;
    }

    /** "18,50" / "18.5" / "18" -> 1850. Returneaza -1 daca textul nu este un numar valid. */
    public static long parseLeiToBani(String text) {
        if (text == null) {
            return -1;
        }
        String curat = text.trim().replace(" ", "").replace(',', '.');
        if (curat.isEmpty()) {
            return -1;
        }
        try {
            double lei = Double.parseDouble(curat);
            if (Double.isNaN(lei) || Double.isInfinite(lei)) {
                return -1;
            }
            return Math.round(lei * 100.0);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** 1850 bani -> "18,50" (pentru completarea campului de pret in formular). */
    public static String baniToInputText(long bani) {
        long abs = Math.abs(bani);
        return String.format(Locale.US, "%d,%02d", abs / 100, abs % 100);
    }
}
