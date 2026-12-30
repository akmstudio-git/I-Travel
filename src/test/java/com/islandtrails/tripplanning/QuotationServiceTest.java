package com.islandtrails.tripplanning;

import com.islandtrails.auth.service.SystemConfigService;
import com.islandtrails.booking.entity.Booking;
import com.islandtrails.booking.repository.BookingRepository;
import com.islandtrails.catalog.entity.Package;
import com.islandtrails.catalog.repository.PackageRepository;
import com.islandtrails.tripplanning.entity.*;
import com.islandtrails.tripplanning.repository.QuotationLineRepository;
import com.islandtrails.tripplanning.repository.QuotationRepository;
import com.islandtrails.tripplanning.repository.TripRequestRepository;
import com.islandtrails.tripplanning.service.QuotationService;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class QuotationServiceTest {

    @Mock
    private QuotationRepository quotationRepository;
    @Mock
    private QuotationLineRepository quotationLineRepository;
    @Mock
    private TripRequestRepository tripRequestRepository;
    @Mock
    private PackageRepository packageRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private SystemConfigService systemConfigService;

    @InjectMocks
    private QuotationService quotationService;

    private TripRequest tripRequest;

    @BeforeEach
    void setUp() {
        tripRequest = new TripRequest(100L, "Customer Basith", new BigDecimal("200000.00"),
                LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 5), "culture", "None", 2);
        tripRequest.setId(50L);
    }

    @Test
    @DisplayName("Creating a new quotation should initialize version 1 and apply profit margin")
    void testCreateQuotation_InitialVersion() {
        when(tripRequestRepository.findById(50L)).thenReturn(Optional.of(tripRequest));
        when(systemConfigService.getProfitMarginPercentage()).thenReturn(new BigDecimal("15.00"));
        when(quotationRepository.save(any(Quotation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        QuotationLine line1 = new QuotationLine(1L, "Van", "VEHICLE", 4, new BigDecimal("10000.00"), 1, "Transport");
        Quotation quote = quotationService.createQuotation(50L, 20L, "Consultant Ranawake", null, List.of(line1), "Tour notes");

        assertNotNull(quote);
        assertEquals(1, quote.getQuotationVersion());
        assertEquals(new BigDecimal("40000.00"), quote.getBaseSubtotal());
        assertEquals(new BigDecimal("46000.00"), quote.getTotalCost()); // 40,000 * 1.15
        assertEquals(QuotationStatus.SENT, quote.getStatus());
        assertEquals(TripRequestStatus.QUOTED, tripRequest.getStatus());
    }

    @Test
    @DisplayName("Revising a quotation should increment version to v2 and mark old version as SUPERSEDED")
    void testReviseQuotation_IncrementsVersionAndSupersedesOld() {
        Quotation v1 = new Quotation(50L, 20L, "Consultant Ranawake", 1, new BigDecimal("15.00"));
        v1.setId(101L);
        v1.setStatus(QuotationStatus.SENT);
        v1.setBaseSubtotal(new BigDecimal("40000.00"));
        v1.setTotalCost(new BigDecimal("46000.00"));

        when(quotationRepository.findById(101L)).thenReturn(Optional.of(v1));
        when(quotationRepository.save(any(Quotation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        QuotationLine newLine = new QuotationLine(2L, "Guide", "GUIDE", 4, new BigDecimal("15000.00"), 1, "Guide Service");
        Quotation v2 = quotationService.reviseQuotation(101L, 20L, "Consultant Ranawake", new BigDecimal("15.00"), List.of(newLine), "Updated notes");

        assertEquals(QuotationStatus.SUPERSEDED, v1.getStatus(), "Previous quotation must be marked SUPERSEDED");
        assertEquals(2, v2.getQuotationVersion(), "Revised quotation must have version 2");
        assertEquals(new BigDecimal("60000.00"), v2.getBaseSubtotal());
        assertEquals(new BigDecimal("69000.00"), v2.getTotalCost()); // 60,000 * 1.15
        assertEquals(QuotationStatus.SENT, v2.getStatus());
    }

    @Test
    @DisplayName("Converting approved quotation should create package, booking, and set quotation status to CONVERTED")
    void testConvertQuotationToBooking() {
        Quotation approvedQuote = new Quotation(50L, 20L, "Consultant Ranawake", 1, new BigDecimal("15.00"));
        approvedQuote.setId(105L);
        approvedQuote.setStatus(QuotationStatus.APPROVED);
        approvedQuote.setTotalCost(new BigDecimal("115000.00"));

        when(quotationRepository.findById(105L)).thenReturn(Optional.of(approvedQuote));
        when(tripRequestRepository.findById(50L)).thenReturn(Optional.of(tripRequest));
        when(packageRepository.save(any(Package.class))).thenAnswer(invocation -> {
            Package p = invocation.getArgument(0);
            p.setId(200L);
            return p;
        });
        when(bookingRepository.save(any(Booking.class))).thenAnswer(invocation -> {
            Booking b = invocation.getArgument(0);
            b.setId(300L);
            return b;
        });

        Booking result = quotationService.convertQuotationToBooking(105L);

        assertNotNull(result);
        assertEquals(QuotationStatus.CONVERTED, approvedQuote.getStatus());
        assertEquals(TripRequestStatus.CONVERTED_TO_BOOKING, tripRequest.getStatus());
        verify(packageRepository, times(1)).save(any(Package.class));
        verify(bookingRepository, times(1)).save(any(Booking.class));
    }
}
