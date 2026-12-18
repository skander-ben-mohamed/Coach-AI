import { Component, signal } from '@angular/core';
import { ChatComponent } from './chat/chat.component';
import { ManagementComponent } from './management/management.component';

/** Shell of the app: a header and two tabs (AI Chat on 8080, Management on 9090). */
@Component({
  selector: 'app-root',
  standalone: true,
  imports: [ChatComponent, ManagementComponent],
  templateUrl: './app.component.html',
})
export class AppComponent {
  tab = signal<'chat' | 'management'>('chat');
}
