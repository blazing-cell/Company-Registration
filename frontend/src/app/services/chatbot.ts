
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface ChatCompany {
  id: number;
  name: string;
  legal_name?: string;
  gstin?: string;
  state?: string;
  status?: string;
}

export interface ChatResponse {
  reply: string;
  action: string;
  companies: ChatCompany[];
}

@Injectable({
  providedIn: 'root'
})
export class ChatbotService {
  private readonly apiUrl = 'http://127.0.0.1:8000/api/ai/chat';

  constructor(private http: HttpClient) {}

  sendMessage(message: string): Observable<ChatResponse> {
    return this.http.post<ChatResponse>(this.apiUrl, { message });
  }
}
