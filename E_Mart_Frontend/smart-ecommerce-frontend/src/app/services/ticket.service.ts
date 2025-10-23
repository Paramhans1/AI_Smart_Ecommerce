import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Ticket, TicketRequest } from '../models/ticket.model';

@Injectable({
  providedIn: 'root'
})
export class TicketService {
  private apiUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  // Customer endpoints
  getCustomerTickets(): Observable<Ticket[]> {
    return this.http.get<Ticket[]>(`${this.apiUrl}/customer/tickets`);
  }

  createTicket(ticket: TicketRequest): Observable<Ticket> {
    return this.http.post<Ticket>(`${this.apiUrl}/customer/tickets`, ticket);
  }

  // Support endpoints
  getAllTickets(): Observable<Ticket[]> {
    return this.http.get<Ticket[]>(`${this.apiUrl}/support/tickets`);
  }

  getTicketsByStatus(status: string): Observable<Ticket[]> {
    return this.http.get<Ticket[]>(`${this.apiUrl}/support/tickets/status/${status}`);
  }

  updateTicketStatus(id: number, status: string): Observable<Ticket> {
    return this.http.put<Ticket>(`${this.apiUrl}/support/tickets/${id}/status?status=${status}`, {});
  }
}