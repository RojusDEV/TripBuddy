package lt.tripbuddy.config;

import lt.tripbuddy.debt.DebtCalculator;
import lt.tripbuddy.debt.ExpenseValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DebtModuleConfig {

    @Bean
    public ExpenseValidator expenseValidator() {
        return new ExpenseValidator();
    }

    @Bean
    public DebtCalculator debtCalculator(ExpenseValidator expenseValidator) {
        return new DebtCalculator(expenseValidator);
    }
}
