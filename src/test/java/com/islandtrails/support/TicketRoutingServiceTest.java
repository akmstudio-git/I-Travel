package com.islandtrails.support;

import com.islandtrails.support.entity.*;
import com.islandtrails.support.service.TicketRoutingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TicketRoutingServiceTest {

    private TicketRoutingService routingService;

    @BeforeEach
    void setUp() {
        routingService = new TicketRoutingService();
    }

    @Test
    @DisplayName("Category PAYMENT should auto-route to FINANCE department")
    void testAutoRouting_PaymentToFinance() {
        Ticket ticket = new Ticket(1L, "Customer", "customer@example.com", "Invoice query", "Description", TicketCategory.PAYMENT, InquiryType.QUESTION);
        routingService.routeTicket(ticket);

        assertEquals(TicketDepartment.FINANCE, ticket.getDepartment());
        assertEquals(TicketPriority.MEDIUM, ticket.getPriority());
    }

    @Test
    @DisplayName("Category GUIDE_QUALITY should auto-route to TOUR_OPS department")
    void testAutoRouting_GuideQualityToTourOps() {
        Ticket ticket = new Ticket(1L, "Customer", "customer@example.com", "Guide feedback", "Description", TicketCategory.GUIDE_QUALITY, InquiryType.COMPLAINT);
        routingService.routeTicket(ticket);

        assertEquals(TicketDepartment.TOUR_OPS, ticket.getDepartment());
        assertEquals(TicketPriority.HIGH, ticket.getPriority(), "COMPLAINT inquiry type must receive HIGH priority");
    }

    @Test
    @DisplayName("Category ACCOMMODATION should auto-route to TOUR_CONSULTANT department")
    void testAutoRouting_AccommodationToTourConsultant() {
        Ticket ticket = new Ticket(1L, "Customer", "customer@example.com", "Room upgrade query", "Description", TicketCategory.ACCOMMODATION, InquiryType.REVIEW);
        routingService.routeTicket(ticket);

        assertEquals(TicketDepartment.TOUR_CONSULTANT, ticket.getDepartment());
        assertEquals(TicketPriority.LOW, ticket.getPriority(), "REVIEW inquiry type must receive LOW priority");
    }

    @Test
    @DisplayName("Other categories should default to GENERAL department")
    void testAutoRouting_DefaultGeneral() {
        Ticket ticket = new Ticket(1L, "Customer", "customer@example.com", "General question", "Description", TicketCategory.GENERAL, InquiryType.QUESTION);
        routingService.routeTicket(ticket);

        assertEquals(TicketDepartment.GENERAL, ticket.getDepartment());
        assertEquals(TicketPriority.MEDIUM, ticket.getPriority());
    }
}
