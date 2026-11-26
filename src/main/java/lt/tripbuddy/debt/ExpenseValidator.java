package lt.tripbuddy.debt;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ExpenseValidator {
    public void validate(List<ExpenseInput> expenses, List<Long> memberIds) {
        validateMembers(memberIds);
        expenses.forEach(expense -> validateExpense(expense, memberIds));
    }

    private void validateMembers(List<Long> memberIds) {
        if(memberIds == null || memberIds.isEmpty()) {
            throw new InvalidExpenseException("Kelionėje nėra narių");
        }
        if(new HashSet<>(memberIds).size() != memberIds.size()) {
            throw new InvalidExpenseException("Kelionės narių grupėje yra pasikartojančių narių");
        }
    }

    private void validateExpense(ExpenseInput expense, List<Long> memberIds) {
        validateAmount(expense);
        validatePayer(expense, memberIds);
        validateParticipants(expense, memberIds);
        if (expense.hasCustomShares()) {
            validateCustomShares(expense);
        }
    }

    private void validateAmount(ExpenseInput expense) {
        if(expense.amountCents() <= 0) {
            throw new InvalidExpenseException("Išlaidos suma turi būti didesnė už 0");
        }
    }

    private void validatePayer(ExpenseInput expense, List<Long> memberIds) {
        if(!memberIds.contains(expense.payerId())) {
            throw new InvalidExpenseException("Mokėtojas nėra kelionės narių sąraše");
        }
    }

    private void validateParticipants(ExpenseInput expense, List<Long> memberIds) {
        if(expense.participantIds() == null || expense.participantIds().isEmpty()) {
            throw new InvalidExpenseException("Išlaida turi turėti bent vieną dalyvį");
        }
        Set<Long> unknown = new HashSet<>(expense.participantIds());
        memberIds.forEach(unknown::remove);
        if (!unknown.isEmpty()) {
            throw new InvalidExpenseException("Dalyviai nėra kelionės nariai: " + unknown);
        }
    }

    private void validateCustomShares(ExpenseInput expense) {
        if (expense.customShares().values().stream().anyMatch(c -> c < 0)) {
            throw new InvalidExpenseException("Dalis negali būti neigiama");
        }
        long sharesSum = expense.customShares().values().stream().mapToLong(Long::longValue).sum();
        if (sharesSum != expense.amountCents()) {
            throw new InvalidExpenseException(String.format(
                    "Išlaidos dalių suma (%s) neatitinka bendros išlaidos sumos (%s)",
                    Cents.format(sharesSum), Cents.format(expense.amountCents())));
        }
    }
}
