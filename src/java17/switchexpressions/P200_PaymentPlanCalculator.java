// Problem: Calculate effective totals for a sealed payment-plan hierarchy.
// Approach: Validate records and use an exhaustive switch expression keyed by plan kind.
// Time: O(1) per plan. Space: O(1) auxiliary per plan.
package java17.switchexpressions;

/**
 * Demonstrates sealed hierarchies and Java 17 switch expressions.
 */
public class P200_PaymentPlanCalculator {

    public sealed interface PaymentPlan permits MonthlyPlan, AnnualPlan, PromoPlan {
        PlanKind kind();
    }

    public enum PlanKind {
        MONTHLY,
        ANNUAL,
        PROMO
    }

    public record MonthlyPlan(double monthlyAmount, int months) implements PaymentPlan {
        public MonthlyPlan {
            validateAmount(monthlyAmount);
            if (months < 0) {
                throw new IllegalArgumentException("months must not be negative");
            }
        }

        public PlanKind kind() {
            return PlanKind.MONTHLY;
        }
    }

    public record AnnualPlan(double annualAmount, double discountPercentage) implements PaymentPlan {
        public AnnualPlan {
            validateAmount(annualAmount);
            validatePercentage(discountPercentage);
        }

        public PlanKind kind() {
            return PlanKind.ANNUAL;
        }
    }

    public record PromoPlan(double baseAmount, double discountPercentage) implements PaymentPlan {
        public PromoPlan {
            validateAmount(baseAmount);
            validatePercentage(discountPercentage);
        }

        public PlanKind kind() {
            return PlanKind.PROMO;
        }
    }

    private static void validateAmount(double amount) {
        if (!Double.isFinite(amount) || amount < 0.0) {
            throw new IllegalArgumentException("amount must be finite and non-negative");
        }
    }

    private static void validatePercentage(double percentage) {
        if (!Double.isFinite(percentage) || percentage < 0.0 || percentage > 100.0) {
            throw new IllegalArgumentException("percentage must be from 0 through 100");
        }
    }

    public static double calculate(PaymentPlan plan) {
        if (plan == null) {
            throw new IllegalArgumentException("plan must not be null");
        }
        return switch (plan.kind()) {
            case MONTHLY -> {
                MonthlyPlan monthly = (MonthlyPlan) plan;
                yield monthly.monthlyAmount() * monthly.months();
            }
            case ANNUAL -> {
                AnnualPlan annual = (AnnualPlan) plan;
                yield annual.annualAmount() * (1.0 - annual.discountPercentage() / 100.0);
            }
            case PROMO -> {
                PromoPlan promo = (PromoPlan) plan;
                yield promo.baseAmount() * (1.0 - promo.discountPercentage() / 100.0);
            }
        };
    }

    private static void expectIllegalArgument(Runnable operation) {
        try {
            operation.run();
            throw new AssertionError("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // Validation behavior is covered explicitly.
        }
    }

    public static void main(String[] args) {
        PaymentPlan monthly = new MonthlyPlan(120.0, 12);
        PaymentPlan annual = new AnnualPlan(1000.0, 10);
        PaymentPlan promo = new PromoPlan(250.0, 20);

        System.out.println("MonthlyPlan: " + calculate(monthly));
        System.out.println("AnnualPlan: " + calculate(annual));
        System.out.println("PromoPlan: " + calculate(promo));
        System.out.println("Zero-month monthly: " + calculate(new MonthlyPlan(120.0, 0)));

        expectIllegalArgument(() -> new MonthlyPlan(-1.0, 12));
        expectIllegalArgument(() -> new AnnualPlan(1000.0, 101.0));
        expectIllegalArgument(() -> calculate(null));
    }
}
