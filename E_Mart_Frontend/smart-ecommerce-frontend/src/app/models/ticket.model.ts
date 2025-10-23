export interface Ticket {
  id?: number;
  user?: any;
  subject: string;
  description: string;
  status: 'OPEN' | 'IN_PROGRESS' | 'RESOLVED' | 'CLOSED';
  createdAt?: string;
}

export interface TicketRequest {
  subject: string;
  description: string;
}