package com.islandtrails.common.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.function.Function;

public final class CostCalculationUtil {

    private CostCalculationUtil() {
    }

    /**
     * Calculates total cost using formula:
     * totalCost = SUM(lineCosts) * (1 + profitMarginPercent / 100)
     * Result is rounded to 2 decimal places with HALF_UP.
     */
    public static BigDecimal calculateTotalCost(BigDecimal baseSubtotal, BigDecimal profitMarginPercent) {
        if (baseSubtotal == null) {
            baseSubtotal = BigDecimal.ZERO;
        }
        if (profitMarginPercent == null) {
            profitMarginPercent = BigDecimal.ZERO;
        }

        BigDecimal marginFactor = BigDecimal.ONE.add(
                profitMarginPercent.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP)
        );

        return baseSubtotal.multiply(marginFactor).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculates sum of line item costs.
     */
    public static <T> BigDecimal calculateSubtotal(Collection<T> items, Function<T, BigDecimal> costExtractor) {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return items.stream()
                .map(costExtractor)
                .filter(cost -> cost != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
