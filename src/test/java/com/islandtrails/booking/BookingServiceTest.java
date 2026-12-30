package com.islandtrails.booking;

import com.islandtrails.booking.entity.Booking;
import com.islandtrails.booking.entity.BookingStatus;
import com.islandtrails.booking.repository.BookingRepository;
import com.islandtrails.booking.service.BookingService;
import com.islandtrails.catalog.entity.Package;
import com.islandtrails.catalog.entity.PackageOrigin;
import com.islandtrails.catalog.entity.PackageStatus;
import com.islandtrails.catalog.repository.PackageRepository;
import com.islandtrails.common.exception.ResourceConflictException;
import com.islandtrails.resource.entity.ResourceAssignment;
import com.islandtrails.resource.entity.ResourceAssignmentStatus;
import com.islandtrails.resource.repository.ResourceAssignmentRepository;
import com.islandtrails.resource.service.AvailabilityService;
import com.islandtrails.resource.service.ConflictDetectionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private PackageRepository packageRepository;
    @Mock
    private ResourceAssignmentRepository resourceAssignmentRepository;
    @Mock
    private ConflictDetectionService conflictDetectionService;
    @Mock
    private AvailabilityService availabilityService;

    @InjectMocks
    private BookingService bookingService;

    private Package pkg;
    private LocalDate startDate;
    private LocalDate endDate;

    @BeforeEach
    void setUp() {
        pkg = new Package("Sigiriya Tour", "Sigiriya", "Description", new BigDecimal("75000.00"), 4, PackageStatus.PUBLISHED, PackageOrigin.BROWSABLE, 1L);
        pkg.setId(10L);
        startDate = LocalDate.of(2026, 9, 10);
        endDate = LocalDate.of(2026, 9, 14);
    }

    @Test
    @DisplayName("Valid booking creation should initialize status PENDING_PAYMENT and reserve resources")
    void testCreateBooking_Success() {
        when(packageRepository.findById(10L)).thenReturn(Optional.of(pkg));
        when(resourceAssignmentRepository.findByPackageId(10L)).thenReturn(List.of());
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking b = invocation.getArgument(0);
            b.setId(100L);
            return b;
        });

        Booking booking = bookingService.createBooking(5L, "Basith", 10L, startDate, endDate, 2, "Vegetarian");

        assertNotNull(booking);
        assertEquals(BookingStatus.PENDING_PAYMENT, booking.getStatus());
        assertEquals(new BigDecimal("150000.00"), booking.getTotalPrice()); // 75,000 * 2
    }

    @Test
    @DisplayName("Booking creation should abort with ResourceConflictException when assigned resource has conflict")
    void testCreateBooking_ConflictDetected() {
        ResourceAssignment pkgAssignment = new ResourceAssignment(10L, 1L, startDate, endDate, ResourceAssignmentStatus.AVAILABLE);
        when(packageRepository.findById(10L)).thenReturn(Optional.of(pkg));
        when(resourceAssignmentRepository.findByPackageId(10L)).thenReturn(List.of(pkgAssignment));
        when(conflictDetectionService.hasConflict(1L, startDate, endDate)).thenReturn(true);

        assertThrows(ResourceConflictException.class, () -> {
            bookingService.createBooking(5L, "Basith", 10L, startDate, endDate, 2, "Vegetarian");
        });

        verify(bookingRepository, never()).save(any());
    }

    @Test
    @DisplayName("Confirming booking should update status to CONFIRMED and confirm resource assignments")
    void testConfirmBooking() {
        Booking booking = new Booking(5L, "Basith", 10L, "Sigiriya Tour", startDate, endDate, new BigDecimal("150000.00"), 2, null);
        booking.setId(100L);
        booking.setStatus(BookingStatus.PENDING_PAYMENT);

        when(bookingRepository.findById(100L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Booking confirmed = bookingService.confirmBooking(100L);

        assertEquals(BookingStatus.CONFIRMED, confirmed.getStatus());
        assertNotNull(confirmed.getConfirmedAt());
        verify(availabilityService, times(1)).confirmAssignmentsForBooking(100L);
    }
}
