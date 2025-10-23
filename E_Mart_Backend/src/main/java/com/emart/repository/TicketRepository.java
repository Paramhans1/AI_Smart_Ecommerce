package com.emart.repository;

import com.emart.model.Ticket;
import com.emart.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByCustomer(User customer);
    List<Ticket> findByStatus(Ticket.TicketStatus status);
    List<Ticket> findByCustomerOrderByCreatedAtDesc(User customer);
}