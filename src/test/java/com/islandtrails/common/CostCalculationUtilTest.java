package com.islandtrails.common;

import com.islandtrails.common.util.CostCalculationUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CostCalculationUtilTest {

    @Test
    @DisplayName("Profit margin 0% should result in totalCost equal to baseSubtotal")
    void testCalculateCost_ZeroMargin() {
        BigDecimal subtotal = new BigDecimal("100000.00");
        BigDecimal margin = BigDecimal.ZERO;

        BigDecimal total = CostCalculationUtil.calculateTotalCost(subtotal, margin);
        assertEquals(new BigDecimal("100000.00"), total);
    }

    @Test
    @DisplayName("Profit margin 15% on 100,000 should calculate to 115,000.00")
    void testCalculateCost_FifteenPercentMargin() {
        BigDecimal subtotal = new BigDecimal("100000.00");
        BigDecimal margin = new BigDecimal("15.00");

        BigDecimal total = CostCalculationUtil.calculateTotalCost(subtotal, margin);
        assertEquals(new BigDecimal("115000.00"), total);
    }

    @Test
    @DisplayName("Profit margin 100% on 50,000 should calculate to 100,000.00")
    void testCalculateCost_HundredPercentMargin() {
        BigDecimal subtotal = new BigDecimal("50000.00");
        BigDecimal margin = new BigDecimal("100.00");

        BigDecimal total = CostCalculationUtil.calculateTotalCost(subtotal, margin);
        assertEquals(new BigDecimal("100000.00"), total);
    }

    @Test
    @DisplayName("Fractional calculations should round properly to 2 decimal places with HALF_UP")
    void testCalculateCost_RoundingToTwoDecimals() {
        BigDecimal subtotal = new BigDecimal("1234.56");
        BigDecimal margin = new BigDecimal("12.50");

        // 1234.56 * 1.125 = 1388.88
        BigDecimal total = CostCalculationUtil.calculateTotalCost(subtotal, margin);
        assertEquals(new BigDecimal("1388.88"), total);
    }
}
