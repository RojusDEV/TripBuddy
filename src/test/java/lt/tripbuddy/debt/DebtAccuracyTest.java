package lt.tripbuddy.debt;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.stream.LongStream;

import static java.util.Map.entry;
import static org.assertj.core.api.Assertions.assertThat;

class DebtAccuracyTest {
    private static final long UGNIUS = 1L;
    private static final long SAULIUS = 2L;
    private static final long KAROLIS = 3L;
    private static final long MANTAS = 4L;

    private static final int TRIPS = 10_000;
    private static final long SEED = 2026L;

    private final DebtCalculator calculator = new DebtCalculator();
    @Test
    @DisplayName("1 etapo pavyzdys: 4 nariai, 700 €, trys pervedimai")
    void testFirstStageExample() {
        List<Long> members = List.of(UGNIUS, SAULIUS, KAROLIS, MANTAS);

        DebtResult result = calculator.calculate(members, List.of(
                ExpenseInput.equalSplit(UGNIUS, 40000, members),
                ExpenseInput.equalSplit(SAULIUS, 10000, List.of(SAULIUS, KAROLIS, MANTAS)),
                ExpenseInput.equalSplit(KAROLIS, 20000, members)));

        assertThat(result.shareCents()).containsExactly(
                entry(UGNIUS, 15000L), entry(SAULIUS, 18334L), entry(KAROLIS, 18333L), entry(MANTAS, 18333L));
        assertThat(result.transfers()).containsExactly(
                new Transfer(MANTAS, UGNIUS, 18333),
                new Transfer(SAULIUS, UGNIUS, 6667),
                new Transfer(SAULIUS, KAROLIS, 1667));
    }

    @Test
    @DisplayName("Nelygios dalys: 100 € padalijama 50.01 / 30.00 / 19.99")
    void testUnevenShares() {
        DebtResult result = calculator.calculate(List.of(UGNIUS, SAULIUS, KAROLIS), List.of(
                ExpenseInput.customSplit(UGNIUS, 10000, Map.of(UGNIUS, 5001L, SAULIUS, 3000L, KAROLIS, 1999L))));

        assertThat(result.transfers()).containsExactly(
                new Transfer(SAULIUS, UGNIUS, 3000),
                new Transfer(KAROLIS, UGNIUS, 1999));
    }

    @Test
    @DisplayName("10 000 atsitiktinių kelionių: nė vienos cento klaidos")
    void testRandomTrips() {
        Random random = new Random(SEED);
        int expenseCount = 0;
        int centErrors = 0;
        int doubleErrors = 0;

        for (int i = 0; i < TRIPS; i++) {
            List<Long> members = LongStream.rangeClosed(1, random.nextInt(2, 11)).boxed().toList();
            List<ExpenseInput> expenses = randomExpenses(random, members);
            expenseCount += expenses.size();

            for (RemainderPolicy policy : RemainderPolicy.values()) {
                DebtResult result = calculator.calculate(members, expenses, policy);
                if (!isAccurate(members, expenses, result)) {
                    centErrors++;
                }
            }
            if (!isDoubleAccurate(members, expenses)) {
                doubleErrors++;
            }
        }

        System.out.printf("Keliones: %d, islaidos: %d%n", TRIPS, expenseCount);
        System.out.printf("Sveiki centai: %d klaidu is %d skaiciavimu%n",
                centErrors, TRIPS * RemainderPolicy.values().length);
        System.out.printf("double: %d klaidu is %d skaiciavimu%n", doubleErrors, TRIPS);

        assertThat(centErrors).isZero();
        assertThat(doubleErrors).isPositive();
    }

    private static List<ExpenseInput> randomExpenses(Random random, List<Long> members) {
        List<ExpenseInput> expenses = new ArrayList<>();
        int count = random.nextInt(1, 21);
        for (int i = 0; i < count; i++) {
            long payer = members.get(random.nextInt(members.size()));
            long amount = random.nextLong(1, 100_001);
            List<Long> shuffled = new ArrayList<>(members);
            Collections.shuffle(shuffled, random);
            List<Long> participants = shuffled.subList(0, random.nextInt(1, members.size() + 1));

            expenses.add(random.nextInt(4) == 0
                    ? ExpenseInput.customSplit(payer, amount, randomShares(random, amount, participants))
                    : ExpenseInput.equalSplit(payer, amount, participants));
        }
        return expenses;
    }

    private static Map<Long, Long> randomShares(Random random, long amount, List<Long> participants) {
        Map<Long, Long> shares = new LinkedHashMap<>();
        long left = amount;
        for (Long participant : participants.subList(1, participants.size())) {
            long share = random.nextLong(left + 1);
            shares.put(participant, share);
            left -= share;
        }
        shares.put(participants.getFirst(), left);
        return shares;
    }

    private static boolean isAccurate(List<Long> members, List<ExpenseInput> expenses, DebtResult result) {
        long total = expenses.stream().mapToLong(ExpenseInput::amountCents).sum();
        long shareTotal = result.shareCents().values().stream().mapToLong(Long::longValue).sum();
        if (shareTotal != total) {
            return false;
        }

        for (Long member : members) {
            long share = result.shareCents().get(member);
            long minimumShare = expenses.stream().mapToLong(e -> minimumShare(e, member)).sum();
            long paid = expenses.stream().filter(e -> e.payerId() == member)
                    .mapToLong(ExpenseInput::amountCents).sum();
            long sent = result.transfers().stream().filter(t -> t.fromId() == member)
                    .mapToLong(Transfer::amountCents).sum();
            long received = result.transfers().stream().filter(t -> t.toId() == member)
                    .mapToLong(Transfer::amountCents).sum();

            if (share < minimumShare || paid + sent - received != share) {
                return false;
            }
        }
        return true;
    }

    private static long minimumShare(ExpenseInput expense, Long member) {
        if (expense.hasCustomShares()) {
            return expense.customShares().getOrDefault(member, 0L);
        }
        return expense.participantIds().contains(member)
                ? expense.amountCents() / expense.participantIds().size()
                : 0;
    }

    private static boolean isDoubleAccurate(List<Long> members, List<ExpenseInput> expenses) {
        long total = expenses.stream().mapToLong(ExpenseInput::amountCents).sum();
        long shareTotal = 0;
        for (Long member : members) {
            double share = 0;
            for (ExpenseInput expense : expenses) {
                if (expense.hasCustomShares()) {
                    share += expense.customShares().getOrDefault(member, 0L) / 100.0;
                } else if (expense.participantIds().contains(member)) {
                    share += expense.amountCents() / 100.0 / expense.participantIds().size();
                }
            }
            shareTotal += Math.round(share * 100);
        }
        return shareTotal == total;
    }
}
