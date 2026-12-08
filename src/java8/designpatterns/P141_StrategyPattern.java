package java8.designpatterns;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/*
 * Problem: Calculate employee salary bonuses with interchangeable strategies.
 * Approach: Strategy interface is held by a context; an enum registry selects regular or premium behavior.
 * Time: O(1) lookup and calculation.
 * Space: O(1) strategy context and registry.
 */
public final class P141_StrategyPattern {
    private P141_StrategyPattern() {
    }

    public interface BonusStrategy {
        double calculate(double baseSalary);
    }

    private static final class RegularBonusStrategy implements BonusStrategy {
        @Override
        public double calculate(double baseSalary) {
            validateBaseSalary(baseSalary);
            return baseSalary * 0.10;
        }
    }

    private static final class PremiumBonusStrategy implements BonusStrategy {
        @Override
        public double calculate(double baseSalary) {
            validateBaseSalary(baseSalary);
            return baseSalary * 0.20;
        }
    }

    public enum StrategyName {
        REGULAR,
        PREMIUM
    }

    public static final class BonusContext {
        private BonusStrategy strategy;

        public BonusContext(BonusStrategy strategy) {
            if (strategy == null) {
                throw new IllegalArgumentException("strategy must not be null");
            }
            this.strategy = strategy;
        }

        public void setStrategy(BonusStrategy strategy) {
            if (strategy == null) {
                throw new IllegalArgumentException("strategy must not be null");
            }
            this.strategy = strategy;
        }

        public double calculate(double baseSalary) {
            return strategy.calculate(baseSalary);
        }
    }

    public static final class StrategyRegistry {
        private final Map<StrategyName, BonusStrategy> strategies =
                new EnumMap<StrategyName, BonusStrategy>(StrategyName.class);

        public StrategyRegistry() {
            strategies.put(StrategyName.REGULAR, new RegularBonusStrategy());
            strategies.put(StrategyName.PREMIUM, new PremiumBonusStrategy());
        }

        public BonusStrategy get(String name) {
            if (name == null) {
                throw new IllegalArgumentException("strategy name must not be null");
            }
            StrategyName strategyName;
            try {
                strategyName = StrategyName.valueOf(name.trim().toUpperCase(Locale.ENGLISH));
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException("unknown strategy: " + name);
            }
            BonusStrategy strategy = strategies.get(strategyName);
            if (strategy == null) {
                throw new IllegalArgumentException("unknown strategy: " + name);
            }
            return strategy;
        }
    }

    private static void validateBaseSalary(double baseSalary) {
        if (!Double.isFinite(baseSalary) || baseSalary < 0.0) {
            throw new IllegalArgumentException("baseSalary must be finite and non-negative");
        }
    }

    private static void printUnknown(StrategyRegistry registry, String name) {
        try {
            registry.get(name);
            System.out.println("Unknown selection unexpectedly accepted: " + name);
        } catch (IllegalArgumentException exception) {
            System.out.println("Rejected selection: " + exception.getMessage());
        }
    }

    public static void main(String[] args) {
        StrategyRegistry registry = new StrategyRegistry();

        BonusContext regularContext = new BonusContext(registry.get("REGULAR"));
        System.out.printf(Locale.ENGLISH, "REGULAR bonus=%.1f%n",
                regularContext.calculate(50000.0));

        regularContext.setStrategy(registry.get("PREMIUM"));
        System.out.printf(Locale.ENGLISH, "PREMIUM bonus=%.1f%n",
                regularContext.calculate(50000.0));

        printUnknown(registry, "UNKNOWN");
        printUnknown(registry, null);

        try {
            regularContext.calculate(-1.0);
            System.out.println("Negative salary unexpectedly accepted");
        } catch (IllegalArgumentException exception) {
            System.out.println("Rejected base: " + exception.getMessage());
        }
    }
}
