import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs'; // Import 'of' for static data
import { delay } from 'rxjs/operators';

interface SupportRequest {
  subject: string;
  description: string;
  contactEmail?: string;
  contactPhoneNumber?: string;
}

interface SupportResponse {
  message: string;
  ticketId?: string;
}

@Injectable({
  providedIn: 'root'
})
export class SupportService {
  private apiUrl = '/api/support'; // Adjust based on your backend support endpoint

  // --- TEMPORARY STATIC DATA FOR SUPPORT ---
  private staticSupportTickets: SupportRequest[] = [];
  private nextTicketId = 100;

  constructor(private http: HttpClient) { }

  submitSupportRequest(request: SupportRequest): Observable<SupportResponse> {
    const newTicket: SupportRequest = { ...request };
    this.staticSupportTickets.push(newTicket);
    const response: SupportResponse = {
      message: 'Support request submitted successfully!',
      ticketId: `TICKET-${this.nextTicketId++}`
    };
    return of(response).pipe(delay(500));
  }

  // Potentially add methods to get status of support requests etc.
}
