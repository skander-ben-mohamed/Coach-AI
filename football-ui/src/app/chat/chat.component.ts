import { Component, ElementRef, ViewChild, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { retry, timeout } from 'rxjs';
import { marked } from 'marked';

interface Message {
  role: 'user' | 'bot';
  text: string;       // raw text (user question or plain bot message)
  html?: string;      // bot answer converted from Markdown to HTML
  waiting?: boolean;  // true while the agent is thinking
}

/** AI Chat tab: talks to the agent (microservice 1, port 8080) through GET /agent. */
@Component({
  selector: 'app-chat',
  standalone: true,
  templateUrl: './chat.component.html',
})
export class ChatComponent {
  private readonly MAX_RETRIES = 3;
  private readonly RETRY_DELAY_MS = 8000;
  private readonly ATTEMPT_TIMEOUT_MS = 90000;

  // One memory per browser tab: sent to Spring as conversationId
  private conversationId = crypto.randomUUID();

  private readonly welcome: Message = {
    role: 'bot',
    text: "Bonjour ! Je suis Coach AI. Posez-moi vos questions sur les clubs, les joueurs, le classement, " +
          "le calendrier de la Ligue Professionnelle 1 2026-2027 et les règlements officiels de la FTF.",
  };

  messages = signal<Message[]>([this.welcome]);
  busy = signal(false);
  seconds = signal(0);

  // Sample prompts: one per type of behaviour expected by the evaluation
  samples = [
    { label: '👋 Salutation', question: 'Bonjour, que peux-tu faire ?', style: 'btn-outline-secondary' },
    { label: '🗄️ Classement', question: 'Quel est le classement actuel de la Ligue 1 ?', style: 'btn-outline-primary' },
    { label: '🗄️ Buteurs', question: 'Qui sont les 5 meilleurs buteurs du championnat ?', style: 'btn-outline-primary' },
    { label: '📄 Règlement', question: "Combien d'avertissements entraînent une suspension selon le Code disciplinaire ?", style: 'btn-outline-success' },
    { label: '🔀 Mixte cartons', question: "Hazem Mastouri peut-il jouer le prochain match de l'Espérance ?", style: 'btn-outline-warning' },
    { label: '🔀 Mixte relégation', question: 'Combien de clubs sont relégués en Ligue 2 et lesquels seraient relégués si le championnat s\'arrêtait aujourd\'hui ?', style: 'btn-outline-warning' },
    { label: '🚫 Hors sujet', question: 'Qui a gagné la Premier League anglaise en 2024 ?', style: 'btn-outline-danger' },
  ];

  @ViewChild('box') box!: ElementRef<HTMLDivElement>;

  constructor(private http: HttpClient) {}

  ask(question: string): void {
    question = question.trim();
    if (!question || this.busy()) return;

    // 1. Show the question and a "thinking" bubble
    this.messages.update(list => [...list, { role: 'user', text: question }, { role: 'bot', text: '', waiting: true }]);
    this.busy.set(true);
    this.seconds.set(0);
    this.scrollDown();
    const timer = setInterval(() => this.seconds.update(s => s + 1), 1000);

    // 2. GET /agent?message=...&conversationId=...  (plain text answer, not JSON)
    this.http
      .get('/agent', { params: { message: question, conversationId: this.conversationId }, responseType: 'text' })
      .pipe(
        timeout(this.ATTEMPT_TIMEOUT_MS),
        retry({ count: this.MAX_RETRIES, delay: this.RETRY_DELAY_MS }), // silent retry (e.g. Gemini 429)
      )
      .subscribe({
        next: answer => {
          const html = marked.parse(answer, { async: false, breaks: true }) as string;
          this.replaceLast({ role: 'bot', text: answer, html });
        },
        error: () => {
          this.replaceLast({ role: 'bot', text: "Le modèle est très sollicité ou un serveur ne répond pas. Réessayez dans un instant." });
          clearInterval(timer);
          this.busy.set(false);
        },
        complete: () => {
          clearInterval(timer);
          this.busy.set(false);
        },
      });
  }

  /** "New conversation": clears the memory on the server and starts a fresh conversationId. */
  newConversation(): void {
    this.http.delete('/agent/memory', { params: { conversationId: this.conversationId } }).subscribe();
    this.conversationId = crypto.randomUUID();
    this.messages.set([this.welcome]);
  }

  private replaceLast(msg: Message): void {
    this.messages.update(list => [...list.slice(0, -1), msg]);
    this.scrollDown();
  }

  private scrollDown(): void {
    setTimeout(() => (this.box.nativeElement.scrollTop = this.box.nativeElement.scrollHeight));
  }
}
