package md.ulim.evidentavanzarilor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Teste pentru conversiile leu <-> ban. */
public class MoneyUtilsTest {

    @Test
    public void parse_commaAndDotSeparators() {
        assertEquals(1850, MoneyUtils.parseLeiToBani("18,50"));
        assertEquals(1850, MoneyUtils.parseLeiToBani("18.50"));
        assertEquals(1299900, MoneyUtils.parseLeiToBani("12999"));
    }

    @Test
    public void parse_invalidText_returnsMinusOne() {
        assertEquals(-1, MoneyUtils.parseLeiToBani("abc"));
        assertEquals(-1, MoneyUtils.parseLeiToBani(""));
        assertEquals(-1, MoneyUtils.parseLeiToBani(null));
    }

    @Test
    public void format_showsRonWithComma() {
        assertEquals("18,50 MDL", MoneyUtils.format(1850));
        assertEquals("0,00 MDL", MoneyUtils.format(0));
        assertEquals("12999,00 MDL", MoneyUtils.format(1299900));
    }

    @Test
    public void roundTrip_parseThenFormat() {
        long bani = MoneyUtils.parseLeiToBani("249,99");
        assertTrue(bani == 24999 && "249,99 MDL".equals(MoneyUtils.format(bani)));
    }
}
