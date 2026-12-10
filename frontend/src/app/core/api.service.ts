import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable, catchError, of, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { MOCK_COMMUNES, MOCK_POLLENS, MOCK_PROFILE, MOCK_RISK } from './mock-data';
import { Allergy, Commune, DayPollens, Profile, Risk } from './models';

/**
 * Accès à l'API. Si l'API ne répond pas, on bascule sur des données factices
 * et `usingMock()` passe à true (bandeau d'avertissement dans l'en-tête).
 */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  readonly usingMock = signal(environment.demo);

  searchCommunes(query: string): Observable<Commune[]> {
    const q = query.trim().toLowerCase();
    return this.get<Commune[]>(`/api/communes?q=${encodeURIComponent(query)}`,
      MOCK_COMMUNES.filter((c) => c.name.toLowerCase().includes(q)));
  }

  commune(insee: string): Observable<Commune> {
    return this.get<Commune>(`/api/communes/${insee}`, MOCK_COMMUNES.find((c) => c.insee === insee) ?? MOCK_COMMUNES[0]);
  }

  pollens(insee: string, days = 4): Observable<DayPollens[]> {
    return this.get<DayPollens[]>(`/api/communes/${insee}/pollens?days=${days}`, MOCK_POLLENS.slice(0, days));
  }

  profile(): Observable<Profile> {
    return this.get<Profile>('/api/me', MOCK_PROFILE);
  }

  risk(days = 4): Observable<Risk[]> {
    return this.get<Risk[]>(`/api/me/risk?days=${days}`, MOCK_RISK.slice(0, days));
  }

  saveAllergies(allergies: Allergy[]): Observable<Profile> {
    if (this.usingMock()) {
      return of({ ...MOCK_PROFILE, allergies });
    }
    return this.http.put<Profile>('/api/me/allergies', allergies);
  }

  private get<T>(url: string, fallback: T): Observable<T> {
    if (environment.demo) {
      return of(fallback);
    }
    return this.http.get<T>(url).pipe(
      tap(() => this.usingMock.set(false)),
      catchError((err) => {
        // Une vraie erreur métier (404, 400) n'est pas une panne : on la laisse remonter.
        if (err.status && err.status < 500) {
          throw err;
        }
        console.warn(`API injoignable (${url}), données de démonstration`, err.message);
        this.usingMock.set(true);
        return of(fallback);
      }),
    );
  }
}
