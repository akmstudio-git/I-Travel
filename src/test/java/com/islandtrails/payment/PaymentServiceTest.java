package com.islandtrails.payment;

import com.islandtrails.booking.entity.Booking;
import com.islandtrails.booking.entity.BookingStatus;
import com.islandtrails.booking.service.BookingService;
import com.islandtrails.common.exception.DuplicatePaymentException;
import com.islandtrails.payment.entity.Payment;
import com.islandtrails.payment.entity.PaymentMethod;
import com.islandtrails.payment.entity.PaymentStatus;
import com.islandtrails.payment.repository.PaymentRepository;
import com.islandtrails.payment.service.InvoiceService;
import com.islandtrails.payment.service.PaymentGatewayService;
import com.islandtrails.payment.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private BookingService bookingService;
    @Mock
    private InvoiceService invoiceService;
    @Mock
    private PaymentGatewayService paymentGatewayService;

    @InjectMocks
    private PaymentService paymentService;

    private Payment payment;
    private Booking booking;

    @BeforeEach
    void setUp() {
        payment = new Payment(10L, 5L, new BigDecimal("150000.00"), PaymentMethod.CREDIT_CARD, "TXN-TEST-123");
        booking = new Booking();
        booking.setId(10L);
        booking.setStatus(BookingStatus.PENDING_PAYMENT);
    }

    @Test
    @DisplayName("Duplicate transaction detection should flag DUPLICATE_FLAGGED and throw DuplicatePaymentException")
    void testDuplicatePaymentDetection_FlagsAndThrows() {
        Payment existingVerified = new Payment(10L, 5L, new BigDecimal("150000.00"), PaymentMethod.CREDIT_CARD, "TXN-TEST-123");
        existingVerified.setStatus(PaymentStatus.VERIFIED);

        when(paymentRepository.findByTransactionId("TXN-TEST-123")).thenReturn(Optional.of(existingVerified));

        assertThrows(DuplicatePaymentException.class, () -> {
            paymentService.processPayment(payment);
        });

        assertEquals(PaymentStatus.DUPLICATE_FLAGGED, payment.getStatus());
        verify(paymentRepository, times(1)).save(payment);
        verify(bookingService, never()).confirmBooking(any());
    }

    @Test
    @DisplayName("Valid non-duplicate payment should set status VERIFIED, confirm booking, and trigger invoice generation")
    void testValidPayment_VerifiesAndConfirmsBooking() throws DuplicatePaymentException {
        when(paymentRepository.findByTransactionId("TXN-TEST-123")).thenReturn(Optional.empty());
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Payment processed = paymentService.processPayment(payment);

        assertNotNull(processed);
        assertEquals(PaymentStatus.VERIFIED, processed.getStatus());
        assertNotNull(processed.getProcessedAt());
        verify(bookingService, times(1)).confirmBooking(10L);
        verify(invoiceService, times(1)).generateInvoice(10L);
    }
}
