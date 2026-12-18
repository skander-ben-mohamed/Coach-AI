// TypeScript mirror of the JPA entities of the 9090 server

export interface Team {
  id?: number;
  name: string;
  city: string;
  stadium: string;
  coach: string | null;
  foundedYear: number | null;
}

export interface Player {
  id?: number;
  fullName: string;
  position: string | null;      // GK, DEF, MID, FWD
  shirtNumber: number | null;
  nationality: string | null;
  age: number | null;
  goals: number;
  assists: number | null;
  yellowCards: number;
  redCards: number;
  marketValue: number | null;   // TND
  contractEndYear: number | null;
  team: { id: number; name?: string } | null;
}

export interface Match {
  id?: number;
  matchday: number;
  matchDate: string;     // yyyy-MM-dd
  homeTeam: Team;
  awayTeam: Team;
  homeScore: number | null;
  awayScore: number | null;
  status: string;        // PLAYED or SCHEDULED
}

export interface StandingRow {
  rank: number;
  team: string;
  played: number;
  won: number;
  drawn: number;
  lost: number;
  goalsFor: number;
  goalsAgainst: number;
  goalDifference: number;
  points: number;
}
