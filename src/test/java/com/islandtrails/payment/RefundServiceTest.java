package com.islandtrails.payment;

import com.islandtrails.booking.entity.Booking;
import com.islandtrails.booking.entity.BookingStatus;
import com.islandtrails.booking.service.BookingService;
import com.islandtrails.payment.entity.*;
import com.islandtrails.payment.repository.PaymentRepository;
import com.islandtrails.payment.repository.RefundRepository;
import com.islandtrails.payment.service.RefundService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RefundServiceTest {

    @Mock
    private RefundRepository refundRepository;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private BookingService bookingService;

    @InjectMocks
    private RefundService refundService;

    private Refund refund;
    private Booking booking;

    @BeforeEach
    void setUp() {
        refund = new Refund(1L, 10L, 5L, "Basith", "Illness", new BigDecimal("150000.00"));
        refund.setId(100L);
        booking = new Booking();
        booking.setId(10L);
        booking.setStatus(BookingStatus.CONFIRMED);
    }

    @Test
    @DisplayName("Approved refund must always be 100% of requested amount and cancel booking")
    void testApproveRefund_AlwaysHundredPercent() {
        when(refundRepository.findById(100L)).thenReturn(Optional.of(refund));
        when(refundRepository.save(any(Refund.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Refund approved = refundService.approveRefund(100L, 50L, "Finance Officer Herath", "Approved full refund");

        assertEquals(RefundStatus.APPROVED, approved.getStatus());
        assertEquals(new BigDecimal("150000.00"), approved.getApprovedAmount(), "Approved refund amount must match 100% of requested amount");
        assertNotNull(approved.getRefundConfirmationCode());
        assertNotNull(approved.getRefundedAt());
        verify(bookingService, times(1)).cancelBooking(10L);
    }
}
