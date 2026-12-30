package com.islandtrails.common.util;

import java.time.LocalDate;

public final class ConflictCheckUtil {

    private ConflictCheckUtil() {
    }

    /**
     * Checks if two date ranges [start1, end1] and [start2, end2] overlap.
     * Overlap occurs when start1 <= end2 AND end1 >= start2.
     */
    public static boolean isOverlapping(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
        if (start1 == null || end1 == null || start2 == null || end2 == null) {
            return false;
        }
        return !start1.isAfter(end2) && !end1.isBefore(start2);
    }
}
