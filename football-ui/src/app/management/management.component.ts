import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { FootballApiService } from '../football-api.service';
import { Match, Player, StandingRow, Team } from '../models';

/**
 * Management tab: simple CRUD on the REST API of microservice 2 (port 9090).
 * Demo idea: change a player's cards or a match score here, then ask the assistant about it.
 */
@Component({
  selector: 'app-management',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './management.component.html',
})
export class ManagementComponent implements OnInit {
  view = signal<'players' | 'teams' | 'matches'>('players');

  teams = signal<Team[]>([]);
  players = signal<Player[]>([]);
  matches = signal<Match[]>([]);
  standings = signal<StandingRow[]>([]);
  error = signal('');

  editingId: number | null = null;   // player currently edited in the table
  newPlayer = this.emptyPlayer();
  newTeam = this.emptyTeam();

  constructor(private api: FootballApiService) {}

  ngOnInit(): void {
    this.loadAll();
  }

  loadAll(): void {
    this.error.set('');
    this.api.getTeams().subscribe({ next: t => this.teams.set(t), error: () => this.showError() });
    this.api.getPlayers().subscribe({ next: p => this.players.set(p), error: () => this.showError() });
    this.api.getMatches().subscribe({ next: m => this.matches.set(m), error: () => this.showError() });
    this.api.getStandings().subscribe({ next: s => this.standings.set(s), error: () => this.showError() });
  }

  // ---------- Players ----------
  addPlayer(): void {
    if (!this.newPlayer.fullName.trim()) return;
    this.api.addPlayer(this.newPlayer).subscribe(() => {
      this.newPlayer = this.emptyPlayer();
      this.loadAll();
    });
  }

  savePlayer(p: Player): void {
    this.api.updatePlayer(p).subscribe(() => {
      this.editingId = null;
      this.loadAll();
    });
  }

  deletePlayer(p: Player): void {
    if (p.id && confirm(`Supprimer ${p.fullName} ?`)) {
      this.api.deletePlayer(p.id).subscribe(() => this.loadAll());
    }
  }

  // ---------- Teams ----------
  addTeam(): void {
    if (!this.newTeam.name.trim()) return;
    this.api.addTeam(this.newTeam).subscribe(() => {
      this.newTeam = this.emptyTeam();
      this.loadAll();
    });
  }

  deleteTeam(t: Team): void {
    if (t.id && confirm(`Supprimer ${t.name} ? Ses joueurs deviendront libres et ses matchs seront supprimés.`)) {
      this.api.deleteTeam(t.id).subscribe(() => this.loadAll());
    }
  }

  // ---------- Matches ----------
  saveScore(m: Match): void {
    this.api.updateMatch(m).subscribe(() => this.loadAll());
  }

  /** Compares teams by id so the <select> shows the right team when editing. */
  sameTeam = (a: { id: number } | null, b: { id: number } | null) => a?.id === b?.id;

  private showError(): void {
    this.error.set('Impossible de joindre le serveur 9090. Est-il démarré ?');
  }

  private emptyPlayer(): Player {
    return {
      fullName: '', position: 'FWD', shirtNumber: 9, nationality: 'Tunisia', age: 20,
      goals: 0, assists: 0, yellowCards: 0, redCards: 0, marketValue: 100000, contractEndYear: 2028, team: null,
    };
  }

  private emptyTeam(): Team {
    return { name: '', city: '', stadium: '', coach: '', foundedYear: 2000 };
  }
}
