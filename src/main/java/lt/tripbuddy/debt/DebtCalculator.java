package lt.tripbuddy.debt;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DebtCalculator {

    private final ExpenseValidator validator;

    public DebtCalculator() {
        this(new ExpenseValidator());
    }

    public DebtCalculator(ExpenseValidator validator) {
        this.validator = validator;
    }

    public DebtResult calculate(List<Long> memberIds, List<ExpenseInput> expenses) {
        return calculate(memberIds, expenses, RemainderPolicy.FIRST_MEMBERS);
    }

    public DebtResult calculate(List<Long> memberIds, List<ExpenseInput> expenses, RemainderPolicy remainderPolicy) {
        validator.validate(expenses, memberIds);

        Map<Long, Long> paid = zeroMap(memberIds);
        Map<Long, Long> share = zeroMap(memberIds);

        for (ExpenseInput expense : expenses) {
            paid.merge(expense.payerId(), expense.amountCents(), Long::sum);
            splitShares(expense, memberIds, remainderPolicy).forEach((id, cents) -> share.merge(id, cents, Long::sum));
        }

        Map<Long, Long> balances = calculateBalances(paid, share);
        List<Transfer> transfers = planTransfers(balances);
        return new DebtResult(paid, share, balances, transfers);
    }

    Map<Long, Long> splitShares(ExpenseInput expense, List<Long> memberIds, RemainderPolicy remainderPolicy) {
        if (expense.hasCustomShares()) {
            return new LinkedHashMap<>(expense.customShares());
        }

        List<Long> participants = memberIds.stream()
                .filter(expense.participantIds()::contains)
                .toList();

        long base = expense.amountCents() / participants.size();
        long remainder = expense.amountCents() % participants.size();
        Map<Long, Long> extraCents = remainderPolicy.distribute(remainder, expense.payerId(), participants);

        Map<Long, Long> shares = new LinkedHashMap<>();
        for (Long participant : participants) {
            shares.put(participant, base + extraCents.getOrDefault(participant, 0L));
        }
        return shares;
    }
    Map<Long, Long> calculateBalances(Map<Long, Long> paid, Map<Long, Long> share) {
        Map<Long, Long> balances = new LinkedHashMap<>();
        long sum = 0;

        for (Long memberId : paid.keySet()) {
            long paidAmount = paid.get(memberId);
            long shareAmount = share.get(memberId);
            long balance = paidAmount - shareAmount;

            balances.put(memberId, balance);
            sum += balance;
        }

        if (sum != 0) {
            throw new IllegalStateException("Balansų suma turi būti 0, bet yra " + Cents.format(sum));
        }
        return balances;
    }
    List<Transfer> planTransfers(Map<Long, Long> balances) {
        Map<Long, Long> openBalances = new LinkedHashMap<>();
        balances.forEach((id, cents) -> {
            if (cents != 0) {
                openBalances.put(id, cents);
            }
        });

        List<Transfer> transfers = new ArrayList<>();
        while (!openBalances.isEmpty()) {
            long debtor = pickLargest(openBalances, -1);
            long creditor = pickLargest(openBalances, +1);
            long amount = Math.min(-openBalances.get(debtor), openBalances.get(creditor));

            transfers.add(new Transfer(debtor, creditor, amount));
            openBalances.merge(debtor, amount, Long::sum);
            openBalances.merge(creditor, -amount, Long::sum);
            openBalances.values().removeIf(cents -> cents == 0);
        }
        return transfers;
    }
    private long pickLargest(Map<Long, Long> open, int sign) {
        Long best = null;
        for (Map.Entry<Long, Long> e : open.entrySet()) {
            long value = e.getValue() * sign;
            if (value > 0 && (best == null || value > open.get(best) * sign)) {
                best = e.getKey();
            }
        }
        if (best == null) {
            throw new IllegalStateException("Nėra skolininko arba gavėjo, nors balansai nenuliniai");
        }
        return best;
    }
    private static Map<Long, Long> zeroMap(List<Long> memberIds) {
        Map<Long, Long> map = new LinkedHashMap<>();
        memberIds.forEach(id -> map.put(id, 0L));
        return map;
    }
}
