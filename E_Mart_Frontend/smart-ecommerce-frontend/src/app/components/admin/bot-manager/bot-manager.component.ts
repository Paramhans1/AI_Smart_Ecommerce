import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-bot-manager',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './bot-manager.component.html',
  styleUrl: './bot-manager.component.css'
})
export class BotManagerComponent implements OnInit {
  botStatus = 'Unknown';
  webhookUrl = '';
  testChatId = '1607420270';
  testMessage = '';
  loading = false;

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    this.checkBotStatus();
  }

  checkBotStatus(): void {
    this.loading = true;
    this.http.get('http://localhost:8080/api/admin/bot/status').subscribe({
      next: (response: any) => {
        this.botStatus = response.status;
        this.loading = false;
      },
      error: (error) => {
        console.error('Bot status error:', error);
        this.botStatus = 'Error';
        this.loading = false;
      }
    });
  }

  setWebhook(): void {
    if (!this.webhookUrl) {
      alert('Please enter webhook URL');
      return;
    }

    this.loading = true;
    this.http.post(`http://localhost:8080/api/telegram/set-webhook?url=${encodeURIComponent(this.webhookUrl)}`, {}).subscribe({
      next: () => {
        alert('Webhook set successfully');
        this.checkBotStatus();
      },
      error: () => {
        alert('Error setting webhook');
        this.loading = false;
      }
    });
  }

  sendTestMessage(): void {
    if (!this.testChatId || !this.testMessage) {
      alert('Please enter chat ID and message');
      return;
    }

    this.loading = true;
    this.http.post(`http://localhost:8080/api/telegram/send-message?chatId=${this.testChatId}&message=${encodeURIComponent(this.testMessage)}`, {}).subscribe({
      next: () => {
        alert('Test message sent successfully');
        this.testMessage = '';
        this.loading = false;
      },
      error: () => {
        alert('Error sending test message');
        this.loading = false;
      }
    });
  }
  
  getWebhookInfo(): void {
    this.loading = true;
    this.http.get('http://localhost:8080/api/telegram/webhook-info').subscribe({
      next: (response: any) => {
        console.log('Webhook info:', response);
        alert('Check console for webhook details');
        this.loading = false;
      },
      error: () => {
        alert('Error getting webhook info');
        this.loading = false;
      }
    });
  }
  
  deleteWebhook(): void {
    this.loading = true;
    this.http.delete('http://localhost:8080/api/telegram/webhook').subscribe({
      next: () => {
        alert('Webhook deleted successfully');
        this.checkBotStatus();
      },
      error: () => {
        alert('Error deleting webhook');
        this.loading = false;
      }
    });
  }
}