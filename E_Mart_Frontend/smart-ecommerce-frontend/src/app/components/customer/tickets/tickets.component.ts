import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { TicketService } from '../../../services/ticket.service';
import { Ticket, TicketRequest } from '../../../models/ticket.model';

@Component({
  selector: 'app-tickets',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './tickets.component.html',
  styleUrl: './tickets.component.css'
})
export class TicketsComponent implements OnInit {
  tickets: Ticket[] = [];
  loading = false;
  showCreateForm = false;
  newTicket: TicketRequest = { subject: '', description: '' };

  constructor(private ticketService: TicketService) {}

  ngOnInit(): void {
    this.loadTickets();
  }

  loadTickets(): void {
    this.loading = true;
    this.ticketService.getCustomerTickets().subscribe({
      next: (tickets) => {
        this.tickets = tickets;
        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading tickets:', error);
        this.loading = false;
      }
    });
  }

  createTicket(): void {
    if (!this.newTicket.subject || !this.newTicket.description) {
      alert('Please fill in all fields');
      return;
    }

    this.ticketService.createTicket(this.newTicket).subscribe({
      next: () => {
        alert('Ticket created successfully!');
        this.newTicket = { subject: '', description: '' };
        this.showCreateForm = false;
        this.loadTickets();
      },
      error: (error) => {
        console.error('Error creating ticket:', error);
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