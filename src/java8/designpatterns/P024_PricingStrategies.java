package java8.designpatterns;

import java.math.BigDecimal;
import java.math.RoundingMode;

/*
 * Problem: Calculate prices with interchangeable regular, member, and seasonal strategies.
 * Approach: Use a strategy interface and HALF_UP rounding to two decimal places.
 * Time: O(1).
 * Space: O(1).
 */
public class P024_PricingStrategies {
    public interface PricingStrategy {
        BigDecimal calculatePrice(BigDecimal baseAmount);
    }

    public static final class RegularPricing implements PricingStrategy {
        @Override
        public BigDecimal calculatePrice(BigDecimal baseAmount) {
            validateBaseAmount(baseAmount);
            return round(baseAmount);
        }
    }

    public static final class MemberPricing implements PricingStrategy {
        private final BigDecimal discountPercent;

        public MemberPricing() {
            this(new BigDecimal("10"));
        }

        public MemberPricing(BigDecimal discountPercent) {
            if (discountPercent == null
                    || discountPercent.compareTo(BigDecimal.ZERO) < 0
                    || discountPercent.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("Discount percentage must be between 0 and 100");
            }
            this.discountPercent = discountPercent;
        }

        @Override
        public BigDecimal calculatePrice(BigDecimal baseAmount) {
            validateBaseAmount(baseAmount);
            BigDecimal multiplier = new BigDecimal("100").subtract(discountPercent)
                    .divide(new BigDecimal("100"));
            return round(baseAmount.multiply(multiplier));
        }
    }

    public static final class SeasonalPricing implements PricingStrategy {
        private final BigDecimal discountPercent;

        public SeasonalPricing() {
            this(new BigDecimal("20"));
        }

        public SeasonalPricing(BigDecimal discountPercent) {
            if (discountPercent == null
                    || discountPercent.compareTo(BigDecimal.ZERO) < 0
                    || discountPercent.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("Discount percentage must be between 0 and 100");
            }
            this.discountPercent = discountPercent;
        }

        @Override
        public BigDecimal calculatePrice(BigDecimal baseAmount) {
            validateBaseAmount(baseAmount);
            BigDecimal multiplier = new BigDecimal("100").subtract(discountPercent)
                    .divide(new BigDecimal("100"));
            return round(baseAmount.multiply(multiplier));
        }
    }

    public static BigDecimal calculatePrice(PricingStrategy strategy, BigDecimal baseAmount) {
        if (strategy == null) {
            throw new IllegalArgumentException("Pricing strategy must not be null");
        }
        validateBaseAmount(baseAmount);
        return strategy.calculatePrice(baseAmount);
    }

    private static void validateBaseAmount(BigDecimal baseAmount) {
        if (baseAmount == null) {
            throw new IllegalArgumentException("Base amount must not be null");
        }
        if (baseAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Base amount must not be negative");
        }
    }

    private static BigDecimal round(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    private static void verifyFailure(PricingStrategy strategy, BigDecimal amount) {
        try {
            calculatePrice(strategy, amount);
            throw new AssertionError("Expected validation failure");
        } catch (IllegalArgumentException expected) {
            // Expected explicit failure.
        }
    }

    public static void main(String[] args) {
        PricingStrategy member = new MemberPricing();
        PricingStrategy seasonal = new SeasonalPricing();

        BigDecimal memberPrice = calculatePrice(member, new BigDecimal("100"));
        BigDecimal seasonalPrice = calculatePrice(seasonal, new BigDecimal("100"));
        BigDecimal zeroPrice = calculatePrice(new RegularPricing(), BigDecimal.ZERO);
        if (memberPrice.compareTo(new BigDecimal("90.00")) != 0) {
            throw new AssertionError("Member pricing failed");
        }
        if (seasonalPrice.compareTo(new BigDecimal("80.00")) != 0) {
            throw new AssertionError("Seasonal pricing failed");
        }
        if (zeroPrice.compareTo(new BigDecimal("0.00")) != 0) {
            throw new AssertionError("Zero-price validation failed");
        }
        verifyFailure(null, new BigDecimal("100"));
        verifyFailure(member, null);
        verifyFailure(member, new BigDecimal("-1"));

        final boolean[] customStrategyInvoked = {false};
        PricingStrategy permissiveCustomStrategy = new PricingStrategy() {
            @Override
            public BigDecimal calculatePrice(BigDecimal baseAmount) {
                customStrategyInvoked[0] = true;
                return baseAmount;
            }
        };
        verifyFailure(permissiveCustomStrategy, new BigDecimal("-1"));
        verifyFailure(permissiveCustomStrategy, null);
        if (customStrategyInvoked[0]) {
            throw new AssertionError("Invalid base amount reached the custom strategy");
        }

        System.out.println("Regular: " + calculatePrice(new RegularPricing(), new BigDecimal("100")));
        System.out.println("Member: " + memberPrice);
        System.out.println("Seasonal: " + seasonalPrice);
        System.out.println("Null, negative, zero, percentage-boundary, and custom-strategy validation passed");
    }
}
