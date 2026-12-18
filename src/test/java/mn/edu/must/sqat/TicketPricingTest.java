package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Эхлэлийн 8 тест (регресс) + test-design.md-ийн төлөвлөгөөгөөр
 * спецификациас гаргасан EP/BVA тестүүд.
 */
class TicketPricingTest {

    private final TicketPricing tp = new TicketPricing();

    // ---------- Эхлэлийн 8 тест (регресс болгон хадгалав) ----------

    @Test
    @DisplayName("basePrice: багачууд (3 нас) үнэгүй")
    void toddlerFree() {
        assertEquals(0, tp.basePrice(3));
    }

    @Test
    @DisplayName("basePrice: хүүхэд (12 нас) 5000")
    void childPrice() {
        assertEquals(5000, tp.basePrice(12));
    }

    @Test
    @DisplayName("basePrice: том хүн (30 нас) 10000")
    void adultPrice() {
        assertEquals(10000, tp.basePrice(30));
    }

    @Test
    @DisplayName("basePrice: ахмад (70 нас) 4000")
    void seniorPrice() {
        assertEquals(4000, tp.basePrice(70));
    }

    @Test
    @DisplayName("basePrice: сөрөг нас exception")
    void negativeAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(-1));
    }

    @Test
    @DisplayName("finalPrice: groupSize 0 exception")
    void zeroGroupThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, 0));
    }

    @Test
    @DisplayName("finalPrice: амралтын өдөр үнэ нэмэгддэг (СУЛ тест!)")
    void weekendCostsMore() {
        assertTrue(tp.finalPrice(30, true, 1) > tp.finalPrice(30, false, 1));
    }

    @Test
    @DisplayName("finalPrice: 10 хүний бүлэг, энгийн өдөр 8500")
    void groupDiscountWeekday() {
        assertEquals(8500, tp.finalPrice(30, false, 10));
    }

    // ---------- basePrice: EP ангиуд ба BVA зааг (T2-T9) ----------

    @ParameterizedTest(name = "basePrice({0}) = {1}")
    @CsvSource({
        "0, 0",
        "5, 0",
        "6, 5000",
        "17, 5000",
        "18, 10000",
        "64, 10000",
        "65, 4000",
        "120, 4000"
    })
    void basePriceAtBoundaries(int age, int expected) {
        assertEquals(expected, tp.basePrice(age));
    }

    // ---------- basePrice: хүчингүй муж (T1, T10) ----------

    @ParameterizedTest(name = "basePrice({0}) -> IllegalArgumentException")
    @ValueSource(ints = {-1, 121})
    void basePriceOutOfRangeThrows(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age));
    }

    // ---------- finalPrice: weekend × groupSize (T12-T19) ----------

    @ParameterizedTest(name = "finalPrice({0}, {1}, {2}) = {3}")
    @CsvSource({
        "30, false, 1, 10000",
        "30, false, 9, 10000",
        "30, false, 10, 8500",
        "30, true, 1, 12000",
        "12, true, 1, 6000",
        "30, true, 10, 10200",
        "70, true, 10, 4080",
        "3, true, 10, 0"
    })
    void finalPriceCombinations(int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, groupSize));
    }

    // ---------- finalPrice: хүчингүй оролт (T11, T20, T21) ----------

    @ParameterizedTest(name = "finalPrice(30, false, {0}) -> IllegalArgumentException")
    @ValueSource(ints = {0, -1})
    void finalPriceGroupBelowOneThrows(int groupSize) {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, groupSize));
    }

    @Test
    @DisplayName("finalPrice: хүчингүй нас basePrice-аас exception")
    void finalPriceInvalidAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(121, false, 1));
    }

    // ---------- PR #2: амралтын өдрийн нэмэгдлийн ЯГ хэмжээ ----------

    @ParameterizedTest(name = "finalPrice({0}, true, 1) = {1}")
    @CsvSource({
        "12, 6000",
        "30, 12000",
        "70, 4800"
    })
    void weekendSurchargeIsExactlyTwentyPercent(int age, int expected) {
        assertEquals(expected, tp.finalPrice(age, true, 1));
    }
}
