package md.ulim.evidentavanzarilor;

/**
 * Logica pura de calcul a unei vanzari (fara Android, deci poate fi testata unitar).
 * subtotal = cantitate * pret unitar
 * discount = subtotal * procent / 100 (rotunjit la banul cel mai apropiat)
 * total    = subtotal - discount
 */
public final class SaleCalculator {

    public static final int DISCOUNT_PERCENT = 10;

    private SaleCalculator() {
    }

    public static long subtotalBani(int quantity, long unitPriceBani) {
        if (quantity < 0 || unitPriceBani < 0) {
            return 0;
        }
        return (long) quantity * unitPriceBani;
    }

    public static long discountBani(long subtotalBani, boolean discountEnabled) {
        if (!discountEnabled || subtotalBani <= 0) {
            return 0;
        }
        return Math.round(subtotalBani * DISCOUNT_PERCENT / 100.0);
    }

    public static long totalBani(int quantity, long unitPriceBani, boolean discountEnabled) {
        long subtotal = subtotalBani(quantity, unitPriceBani);
        return subtotal - discountBani(subtotal, discountEnabled);
    }

    /** Stocul ramas dupa o operatie de vanzare; nu poate fi negativ (se limiteaza la 0). */
    public static int remainingStock(int currentStock, int quantitySold) {
        return Math.max(0, currentStock - quantitySold);
    }
}
