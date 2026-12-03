import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';

export interface ConnectApiSyncResult {
  activitiesFound: number;
  activitiesImported: number;
  previousSyncAt: string;
  syncedAt: string;
}

@Service()
export class ConnectApiService {
  private readonly http = inject(HttpClient);

  loadNewActivities(): Observable<ConnectApiSyncResult> {
    return this.http.post<ConnectApiSyncResult>(
      'http://localhost:8080/api/v1/connect-api/activities/sync',
      null,
    );
  }
}
