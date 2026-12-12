package lt.tripbuddy.debt;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;

class DebtCalculatorTest {

    private static final long UGNIUS = 1L;
    private static final long SAULIUS = 2L;
    private static final long KAROLIS = 3L;

    private static final List<Long> NARIAI = List.of(UGNIUS, SAULIUS, KAROLIS);

    private final DebtCalculator calculator = new DebtCalculator();


    @Test
    @DisplayName("Įprastas: Ugnius sumoka 200 €, Saulius 100 €, Karolis 0. Karolis grąžina Ugniui 100 €")
    void testTypicalCase() {
        List<ExpenseInput> expenses = List.of(
                ExpenseInput.equalSplit(UGNIUS, 20000L, List.of(UGNIUS, KAROLIS)),
                ExpenseInput.equalSplit(SAULIUS, 10000L, List.of(SAULIUS))
        );

        DebtResult result = calculator.calculate(NARIAI, expenses);

        assertThat(result.paidCents()).containsExactly(
                entry(UGNIUS, 20000L), entry(SAULIUS, 10000L), entry(KAROLIS, 0L));
        assertThat(result.shareCents()).containsExactly(
                entry(UGNIUS, 10000L), entry(SAULIUS, 10000L), entry(KAROLIS, 10000L));
        assertThat(result.balanceCents()).containsExactly(
                entry(UGNIUS, 10000L), entry(SAULIUS, 0L), entry(KAROLIS, -10000L));
        assertThat(result.transfers()).containsExactly(
                new Transfer(KAROLIS, UGNIUS, 10000L));
    }

    @Test
    @DisplayName("Ribinis: 100 € dalijama trims → 33.34 / 33.33 / 33.33, Saulius ir Karolis po 33.33 € Ugniui")
    void testEdgeCaseRounding() {
        DebtResult result = calculator.calculate(NARIAI, List.of(
                ExpenseInput.equalSplit(UGNIUS, 10000, NARIAI)));

        assertThat(result.shareCents()).containsExactly(
                entry(UGNIUS, 3334L), entry(SAULIUS, 3333L), entry(KAROLIS, 3333L));
        assertThat(result.shareCents().values().stream().mapToLong(Long::longValue).sum())
                .isEqualTo(10000L);
        assertThat(result.transfers()).containsExactly(
                new Transfer(SAULIUS, UGNIUS, 3333),
                new Transfer(KAROLIS, UGNIUS, 3333));
    }

    @Test
    @DisplayName("Taisyklė PAYER: 100 € sumoka Saulius, dalijama trims → likęs centas tenka Sauliui")
    void testRemainderGoesToPayer() {
        DebtResult result = calculator.calculate(NARIAI, List.of(
                ExpenseInput.equalSplit(SAULIUS, 10000, NARIAI)), RemainderPolicy.PAYER);

        assertThat(result.shareCents()).containsExactly(
                entry(UGNIUS, 3333L), entry(SAULIUS, 3334L), entry(KAROLIS, 3333L));
        assertThat(result.transfers()).containsExactly(
                new Transfer(UGNIUS, SAULIUS, 3333),
                new Transfer(KAROLIS, SAULIUS, 3333));
    }

    @Test
    @DisplayName("Klaida: rankinių dalių suma 350 € ≠ išlaidos suma 300 € → išlaida atmetama")
    void testErrorCaseAmountMismatch() {
        Map<Long, Long> shares = new LinkedHashMap<>();
        shares.put(UGNIUS, 10000L);
        shares.put(SAULIUS, 10000L);
        shares.put(KAROLIS, 15000L);

        assertThatThrownBy(() -> calculator.calculate(NARIAI, List.of(
                ExpenseInput.customSplit(UGNIUS, 30000, shares))))
                .isInstanceOf(InvalidExpenseException.class)
                .hasMessage("Išlaidos dalių suma (350.00 €) neatitinka bendros išlaidos sumos (300.00 €)");
    }
}
