import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { TicketService } from '../../../services/ticket.service';
import { Ticket } from '../../../models/ticket.model';

@Component({
  selector: 'app-support-tickets',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './tickets.component.html',
  styleUrl: './tickets.component.css'
})
export class SupportTicketsComponent implements OnInit {
  tickets: Ticket[] = [];
  filteredTickets: Ticket[] = [];
  loading = false;
  selectedStatus = '';

  constructor(private ticketService: TicketService) {}

  ngOnInit(): void {
    this.loadTickets();
  }

  loadTickets(): void {
    this.loading = true;
    this.ticketService.getAllTickets().subscribe({
      next: (tickets) => {
        this.tickets = tickets;
        this.filteredTickets = tickets;
        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading tickets:', error);
        this.loading = false;
      }
    });
  }

  filterByStatus(): void {
    if (this.selectedStatus) {
      this.ticketService.getTicketsByStatus(this.selectedStatus).subscribe({
        next: (tickets) => {
          this.filteredTickets = tickets;
        },
        error: (error) => console.error('Error filtering tickets:', error)
      });
    } else {
      this.filteredTickets = this.tickets;
    }
  }

  updateTicketStatus(ticketId: number, status: string): void {
    this.ticketService.updateTicketStatus(ticketId, status).subscribe({
      next: () => {
        this.loadTickets();
      },
      error: (error) => {
        console.error('Error updating ticket:', error);
      }
    });
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'OPEN': return 'badge bg-danger';
      case 'IN_PROGRESS': return 'badge bg-warning';
      case 'RESOLVED': return 'badge bg-success';
      case 'CLOSED': return 'badge bg-secondary';
      default: return 'badge bg-secondary';
    }
  }
}