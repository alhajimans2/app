import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs'; // Import 'of' for static data
import { delay } from 'rxjs/operators';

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

@Injectable({
  providedIn: 'root'
})
export class MessageService {
  private apiUrl = '/api/messages'; // Adjust based on your backend message endpoint

  // --- TEMPORARY STATIC DATA FOR MESSAGES ---
  private staticMessages: Message[] = [
    {
      id: 1,
      senderId: 101,
      senderName: 'Farmer John',
      receiverId: 1,
      receiverName: 'Test Buyer',
      subject: 'Regarding your order #1',
      content: 'Your organic apples are ready for pickup. Please confirm suitable time.',
      sentAt: new Date('2025-11-29T10:00:00Z'),
      read: false
    },
    {
      id: 2,
      senderId: 1,
      senderName: 'Test Buyer',
      receiverId: 101,
      receiverName: 'Farmer John',
      subject: 'Re: Regarding your order #1',
      content: 'Great! I can pick them up tomorrow morning at 9 AM.',
      sentAt: new Date('2025-11-29T11:00:00Z'),
      read: true
    },
    {
      id: 3,
      senderId: 102,
      senderName: 'Admin User',
      receiverId: 1,
      receiverName: 'Test Buyer',
      subject: 'Welcome to Agri-Connect!',
      content: 'Thank you for joining our platform. We hope you enjoy your experience.',
      sentAt: new Date('2025-11-28T08:00:00Z'),
      read: false
    }
  ];

  constructor(private http: HttpClient) { }

  getMessages(): Observable<Message[]> {
    // return this.http.get<Message[]>(this.apiUrl);
    return of(this.staticMessages).pipe(delay(500));
  }

  sendMessage(messageData: any): Observable<Message> {
    const newId = this.staticMessages.length > 0 ? Math.max(...this.staticMessages.map(m => m.id)) + 1 : 1;
    const newMessage: Message = {
      id: newId,
      sentAt: new Date(),
      read: false,
      ...messageData
    };
    this.staticMessages.push(newMessage);
    return of(newMessage).pipe(delay(500));
  }

  markAsRead(messageId: number): Observable<any> {
    const message = this.staticMessages.find(m => m.id === messageId);
    if (message) {
      message.read = true;
      return of({ message: 'Message marked as read.' }).pipe(delay(200));
    }
    return new Observable(observer => observer.error({ message: 'Message not found.' }));
  }

  // Add more methods as needed, e.g., getMessageById, deleteMessage
}
