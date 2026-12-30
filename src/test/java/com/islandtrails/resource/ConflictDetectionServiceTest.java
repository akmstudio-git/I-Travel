package com.islandtrails.resource;

import com.islandtrails.resource.entity.ResourceAssignment;
import com.islandtrails.resource.entity.ResourceAssignmentStatus;
import com.islandtrails.resource.repository.ResourceAssignmentRepository;
import com.islandtrails.resource.service.ConflictDetectionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ConflictDetectionServiceTest {

    @Mock
    private ResourceAssignmentRepository resourceAssignmentRepository;

    @InjectMocks
    private ConflictDetectionService conflictDetectionService;

    private Long resourceId;
    private LocalDate start;
    private LocalDate end;

    @BeforeEach
    void setUp() {
        resourceId = 1L;
        start = LocalDate.of(2026, 9, 10);
        end = LocalDate.of(2026, 9, 15);
    }

    @Test
    @DisplayName("Overlapping date ranges should return hasConflict = true")
    void testOverlappingDateRanges_HasConflict() {
        ResourceAssignment existing = new ResourceAssignment(10L, resourceId, LocalDate.of(2026, 9, 12), LocalDate.of(2026, 9, 18), ResourceAssignmentStatus.CONFIRMED);
        when(resourceAssignmentRepository.findOverlapping(eq(resourceId), eq(start), eq(end)))
                .thenReturn(List.of(existing));

        boolean conflict = conflictDetectionService.hasConflict(resourceId, start, end);
        assertTrue(conflict, "Conflict must be detected when existing assignment overlaps requested date window.");
    }

    @Test
    @DisplayName("Non-overlapping date ranges should return hasConflict = false")
    void testNonOverlappingDateRanges_NoConflict() {
        when(resourceAssignmentRepository.findOverlapping(eq(resourceId), eq(start), eq(end)))
                .thenReturn(Collections.emptyList());

        boolean conflict = conflictDetectionService.hasConflict(resourceId, start, end);
        assertFalse(conflict, "No conflict should be reported when repository returns no overlapping assignments.");
    }

    @Test
    @DisplayName("Identical start and end dates should return hasConflict = true")
    void testExactSameDateRange_HasConflict() {
        ResourceAssignment exact = new ResourceAssignment(10L, resourceId, start, end, ResourceAssignmentStatus.RESERVED);
        when(resourceAssignmentRepository.findOverlapping(eq(resourceId), eq(start), eq(end)))
                .thenReturn(List.of(exact));

        boolean conflict = conflictDetectionService.hasConflict(resourceId, start, end);
        assertTrue(conflict, "Exact same date match must report a conflict.");
    }

    @Test
    @DisplayName("Multiple overlapping assignments on same resource should all be detected")
    void testMultipleOverlapsOnSameResource() {
        ResourceAssignment a1 = new ResourceAssignment(10L, resourceId, LocalDate.of(2026, 9, 10), LocalDate.of(2026, 9, 12), ResourceAssignmentStatus.CONFIRMED);
        ResourceAssignment a2 = new ResourceAssignment(11L, resourceId, LocalDate.of(2026, 9, 14), LocalDate.of(2026, 9, 16), ResourceAssignmentStatus.RESERVED);

        when(resourceAssignmentRepository.findOverlapping(eq(resourceId), eq(start), eq(end)))
                .thenReturn(List.of(a1, a2));

        List<ResourceAssignment> conflicts = conflictDetectionService.findConflictingAssignments(resourceId, start, end);
        assertTrue(conflicts.size() == 2, "All overlapping assignments should be returned.");
    }
}
