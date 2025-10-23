package com.emart.service;

import com.emart.model.Ticket;
import com.emart.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class AnalyticsService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private BotAnalyticsRepository botAnalyticsRepository;

    public Map<String, Object> getAdminAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        
        analytics.put("totalProducts", productRepository.count());
        analytics.put("totalUsers", userRepository.countByRole(com.emart.model.User.Role.CUSTOMER));
        analytics.put("totalOrders", orderRepository.count());
        analytics.put("totalTickets", ticketRepository.count());
        analytics.put("openTickets", ticketRepository.findByStatus(Ticket.TicketStatus.OPEN).size());
        analytics.put("resolvedTickets", ticketRepository.findByStatus(Ticket.TicketStatus.RESOLVED).size());
        analytics.put("adminBotUsage", botAnalyticsRepository.countByUserRole("ADMIN"));
        analytics.put("customerBotUsage", botAnalyticsRepository.countByUserRole("CUSTOMER"));
        
        return analytics;
    }

    public long getTotalProducts() {
        return productRepository.count();
    }

    public long getTotalOrders() {
        return orderRepository.count();
    }

    public long getTotalTickets() {
        return ticketRepository.count();
    }

    public long getOpenTickets() {
        return ticketRepository.findByStatus(Ticket.TicketStatus.OPEN).size();
    }
}