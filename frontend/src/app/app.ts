
import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

import { Toast } from './shared/toast/toast';
import { Chatbot } from './shared/chatbot/chatbot';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, Toast, Chatbot],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App {
}
