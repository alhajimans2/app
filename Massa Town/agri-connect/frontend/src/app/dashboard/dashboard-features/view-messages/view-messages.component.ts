import { Component, OnInit } from '@angular/core';
import { MessageService } from '../../../services/message.service';

interface Message {
  id: number;
  senderId: number;
  senderName: string;
  receiverId: number;
  receiverName: string;
  subject: string;
  content: string;
  sentAt: Date;
  read: boolean;
}

@Component({
  selector: 'app-view-messages',
  templateUrl: './view-messages.component.html',
  styleUrls: ['./view-messages.component.scss']
})
export class ViewMessagesComponent implements OnInit {
  messages: Message[] = [];
  loading = false;
  errorMessage: string = '';

  constructor(private messageService: MessageService) { }

  ngOnInit(): void {
    this.loadMessages();
  }

  loadMessages(): void {
    this.loading = true;
    this.errorMessage = '';
    this.messageService.getMessages().subscribe(
      messages => {
        this.messages = messages;
        this.loading = false;
      },
      error => {
        this.loading = false;
        this.errorMessage = error.error?.message || 'Failed to load messages.';
      }
    );
  }

  markAsRead(messageId: number): void {
    this.messageService.markAsRead(messageId).subscribe(
      () => {
        const message = this.messages.find(m => m.id === messageId);
        if (message) {
          message.read = true;
        }
      },
      error => {
        // Silently fail - message read status update failed
      }
    );
  }

}