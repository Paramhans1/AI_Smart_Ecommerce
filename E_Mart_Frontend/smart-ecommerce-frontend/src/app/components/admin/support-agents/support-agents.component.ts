import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { RegisterRequest } from '../../../models/user.model';

@Component({
  selector: 'app-support-agents',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './support-agents.component.html',
  styleUrl: './support-agents.component.css'
})
export class SupportAgentsComponent implements OnInit {
  agents: any[] = [];
  loading = false;
  showForm = false;
  agentForm: RegisterRequest = { username: '', email: '', password: '', role: 'SUPPORT_AGENT' };

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    this.loadAgents();
  }

  loadAgents(): void {
    this.loading = true;
    this.http.get<any[]>('http://localhost:8080/api/admin/support-agents').subscribe({
      next: (agents) => {
        this.agents = agents;
        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading agents:', error);
        this.loading = false;
      }
    });
  }

  registerAgent(): void {
    this.http.post<{message: string, username: string}>('http://localhost:8080/api/admin/register-support-agent', this.agentForm).subscribe({
      next: (response) => {
        alert(response.message);
        this.agentForm = { username: '', email: '', password: '', role: 'SUPPORT_AGENT' };
        this.showForm = false;
        this.loadAgents();
      },
      error: (error) => {
        console.error('Error registering agent:', error);
        const errorMessage = error.error?.error || error.error?.message || 'Error registering agent';
        alert(errorMessage);
      }
    });
  }
}