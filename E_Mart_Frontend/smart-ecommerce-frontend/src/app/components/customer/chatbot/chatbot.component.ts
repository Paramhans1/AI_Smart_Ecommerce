import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { ChatService, ChatMessage } from '../../../services/chat.service';
import { VoiceService } from '../../../services/voice.service';

@Component({
  selector: 'app-customer-chatbot',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './chatbot.component.html',
  styleUrl: './chatbot.component.css'
})
export class CustomerChatbotComponent implements OnInit {
  messages: ChatMessage[] = [];
  currentMessage = '';
  loading = false;
  isRecording = false;

  constructor(
    private chatService: ChatService,
    private voiceService: VoiceService
  ) {}

  ngOnInit(): void {
    this.loadChatHistory();
    this.voiceService.isRecording$.subscribe(recording => {
      this.isRecording = recording;
    });
  }

  loadChatHistory(): void {
    this.chatService.getCustomerChatHistory().subscribe({
      next: (messages) => {
        this.messages = messages;
      },
      error: (error) => console.error('Error loading chat history:', error)
    });
  }

  sendMessage(): void {
    if (!this.currentMessage.trim()) return;

    const userMessage = this.currentMessage;
    this.messages.push({
      message: userMessage,
      response: '',
      createdAt: new Date().toISOString()
    });

    this.loading = true;
    this.chatService.customerChat({ message: userMessage }).subscribe({
      next: (response) => {
        this.messages[this.messages.length - 1].response = response.response;
        this.currentMessage = '';
        this.loading = false;
      },
      error: (error) => {
        console.error('Error sending message:', error);
        this.messages[this.messages.length - 1].response = 'Error: Unable to get response. Please try again.';
        this.loading = false;
      }
    });
  }

  startVoiceInput(): void {
    if (this.isRecording) {
      this.voiceService.stopRecording();
      return;
    }

    this.voiceService.startRecording().then(text => {
      this.currentMessage = text;
      console.log('Voice input received:', text);
    }).catch(error => {
      console.error('Voice recognition error:', error);
      alert('Voice recognition failed. Please check microphone permissions.');
    });
  }

  sendVoiceMessage(): void {
    if (!this.currentMessage.trim()) return;

    const userMessage = this.currentMessage;
    this.messages.push({
      message: userMessage + ' 🎤',
      response: '',
      createdAt: new Date().toISOString()
    });

    this.loading = true;
    this.chatService.customerChat({ message: userMessage, isVoiceInput: true }).subscribe({
      next: (response) => {
        this.messages[this.messages.length - 1].response = response.response;
        this.currentMessage = '';
        this.loading = false;
      },
      error: (error) => {
        console.error('Error sending voice message:', error);
        this.messages[this.messages.length - 1].response = 'Error: Unable to process voice input.';
        this.loading = false;
      }
    });
  }

  fillTicketTemplate(): void {
    this.currentMessage = `Subject: [Enter your issue title here]
Issue: [Describe your problem in detail here]`;
  }
}