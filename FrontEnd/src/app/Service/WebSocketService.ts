// src/app/websocket.service.ts
import { Injectable } from '@angular/core';
import { Client, Message } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { Subject } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class WebSocketService {
  private client: Client;
  public messageReceived$: Subject<string> = new Subject<string>();

  constructor() {
    this.client = new Client();
    this.client.webSocketFactory = () => {
        return new SockJS('http://localhost:8080/ws');
    };
    this.client.onConnect = () => {
      console.log('Connected to WebSocket');
      this.client.subscribe('/topic/messages', (message: Message) => {
        this.messageReceived$.next(message.body); // 推送消息
      });
    };
    this.client.activate();
  }

  sendMessage(message: string): void {
    this.client.publish({ destination: '/app/sendMessage', body: message });
  }
}
