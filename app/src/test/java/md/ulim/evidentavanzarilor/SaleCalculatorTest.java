package md.ulim.evidentavanzarilor;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** Teste pentru logica pura de calcul (fara Android). */
public class SaleCalculatorTest {

    @Test
    public void subtotal_isQuantityTimesUnitPrice() {
        assertEquals(5000, SaleCalculator.subtotalBani(2, 2500));
        assertEquals(0, SaleCalculator.subtotalBani(0, 2500));
    }

    @Test
    public void total_withoutDiscount_equalsSubtotal() {
        assertEquals(7500, SaleCalculator.totalBani(3, 2500, false));
    }

    @Test
    public void total_withDiscount10Percent() {
        // 4 x 18,50 MDL = 74,00 MDL; discount 10% = 7,40 MDL; total 66,60 MDL.
        assertEquals(6660, SaleCalculator.totalBani(4, 1850, true));
    }

    @Test
    public void discount_isRoundedToNearestBan() {
        // 999 bani * 10% = 99,9 -> 100 bani.
        assertEquals(100, SaleCalculator.discountBani(999, true));
        assertEquals(0, SaleCalculator.discountBani(999, false));
    }

    @Test
    public void remainingStock_neverNegative() {
        assertEquals(7, SaleCalculator.remainingStock(10, 3));
        assertEquals(0, SaleCalculator.remainingStock(2, 5));
    }
}
