import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Match, Player, StandingRow, Team } from './models';

/**
 * Calls the REST CRUD API of microservice 2 (port 9090).
 * The URLs start with /api: proxy.conf.json forwards them to http://localhost:9090.
 */
@Injectable({ providedIn: 'root' })
export class FootballApiService {
  constructor(private http: HttpClient) {}

  // ----- Teams -----
  getTeams(): Observable<Team[]> { return this.http.get<Team[]>('/api/teams'); }
  addTeam(t: Team): Observable<Team> { return this.http.post<Team>('/api/teams', t); }
  deleteTeam(id: number): Observable<void> { return this.http.delete<void>(`/api/teams/${id}`); }

  // ----- Players -----
  getPlayers(): Observable<Player[]> { return this.http.get<Player[]>('/api/players'); }
  addPlayer(p: Player): Observable<Player> { return this.http.post<Player>('/api/players', p); }
  updatePlayer(p: Player): Observable<Player> { return this.http.put<Player>(`/api/players/${p.id}`, p); }
  deletePlayer(id: number): Observable<void> { return this.http.delete<void>(`/api/players/${id}`); }

  // ----- Matches -----
  getMatches(): Observable<Match[]> { return this.http.get<Match[]>('/api/matches'); }
  updateMatch(m: Match): Observable<Match> { return this.http.put<Match>(`/api/matches/${m.id}`, m); }

  getStandings(): Observable<StandingRow[]> { return this.http.get<StandingRow[]>('/api/standings'); }
}
