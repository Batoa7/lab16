package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * Нэмэлт даалгавар (б): finalPrice-ийн шинж чанаруудыг (property) жижиг
 * random-search-ээр шалгана. Seed тогтмол тул үр дүн давтагдана.
 *
 * <p>P1: үр дүн хэзээ ч сөрөг биш.
 * P2: бүлгийн хөнгөлөлттэй үнэ хөнгөлөлтгүйгээс их биш.
 * P3: амралтын өдрийн үнэ ажлын өдрийнхөөс бага биш.
 * P4: weekend = false, groupSize = 1 үед finalPrice == basePrice.
 * P5: амралтын өдрийн нэмэгдэл яг 20% (base + base / 5).
 * P6: хөнгөлөлт зөвхөн groupSize-аас хамаарна: 10 ба 50 хүний бүлгийн үнэ ижил.</p>
 */
class TicketPricingPropertyTest {

    private static final long SEED = 16L;
    private static final int TRIALS = 10_000;

    private final TicketPricing tp = new TicketPricing();

    @Test
    void finalPricePropertiesHoldForRandomInputs() {
        Random rnd = new Random(SEED);
        int[] violations = new int[6];
        for (int i = 0; i < TRIALS; i++) {
            int age = rnd.nextInt(121);
            boolean weekend = rnd.nextBoolean();
            int group = 1 + rnd.nextInt(30);
            int base = tp.basePrice(age);
            int price = tp.finalPrice(age, weekend, group);

            if (price < 0) {
                violations[0]++;
            }
            if (tp.finalPrice(age, weekend, 10) > tp.finalPrice(age, weekend, 1)) {
                violations[1]++;
            }
            if (tp.finalPrice(age, true, group) < tp.finalPrice(age, false, group)) {
                violations[2]++;
            }
            if (tp.finalPrice(age, false, 1) != base) {
                violations[3]++;
            }
            if (tp.finalPrice(age, true, 1) != base + base / 5) {
                violations[4]++;
            }
            if (tp.finalPrice(age, weekend, 10) != tp.finalPrice(age, weekend, 50)) {
                violations[5]++;
            }
        }
        for (int p = 0; p < violations.length; p++) {
            System.out.printf("P%d: %d / %d зөрчил%n", p + 1, violations[p], TRIALS);
        }
        for (int v : violations) {
            assertEquals(0, v);
        }
        assertTrue(TRIALS > 0);
    }
}
