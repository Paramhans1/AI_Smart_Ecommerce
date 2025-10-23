import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface ChatMessage {
  id?: number;
  message: string;
  response: string;
  createdAt?: string;
}

export interface ChatRequest {
  message: string;
  isVoiceInput?: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class ChatService {
  private apiUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  // Admin chat
  adminChat(request: ChatRequest): Observable<{response: string}> {
    return this.http.post<{response: string}>(`${this.apiUrl}/admin/chat`, request);
  }

  getAdminChatHistory(): Observable<ChatMessage[]> {
    return this.http.get<ChatMessage[]>(`${this.apiUrl}/admin/chat/history`);
  }

  // Customer chat
  customerChat(request: ChatRequest): Observable<{response: string}> {
    return this.http.post<{response: string}>(`${this.apiUrl}/customer/chat`, request);
  }

  getCustomerChatHistory(): Observable<ChatMessage[]> {
    return this.http.get<ChatMessage[]>(`${this.apiUrl}/customer/chat/history`);
  }
}