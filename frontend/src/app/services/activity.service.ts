import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { Activity } from '../models/activity';
import { ActivityLap } from '../models/activity-lap';
import { AggregatedActivityRecords } from '../models/activity-record';
import { ActivitySummary, ActivitySummaryInterval } from '../models/activity-summary';
import { ActivityPage } from '../models/activity-page';

@Service()
export class ActivityService {
  private readonly http = inject(HttpClient);

  getAll(page = 0, size = 20, sort = 'date,desc'): Observable<ActivityPage> {
    return this.http.get<ActivityPage>('/api/v1/activity', {
      params: { page, size, sort },
    });
  }

  getSummaries(
    from: Date,
    to: Date,
    interval: ActivitySummaryInterval,
  ): Observable<ActivitySummary[]> {
    return this.http.get<ActivitySummary[]>('/api/v1/activity/summaries', {
      params: { from: from.toISOString(), to: to.toISOString(), interval },
    });
  }

  getById(id: number): Observable<Activity> {
    return this.http.get<Activity>(`/api/v1/activity/${id}`);
  }

  getLaps(id: number): Observable<ActivityLap[]> {
    return this.http.get<ActivityLap[]>(`/api/v1/activity/${id}/laps`);
  }

  getRecords(
    id: number,
    axis: 'distance' | 'time',
    from: number,
    to: number,
    maxPoints: number,
  ): Observable<AggregatedActivityRecords> {
    return this.http.get<AggregatedActivityRecords>(
      `/api/v1/activity/${id}/records`,
      { params: { axis, from, to, maxPoints } },
    );
  }

  upload(file: File): Observable<Activity> {
    const body = new FormData();
    body.append('file', file);

    return this.http.post<Activity>('/api/v1/activity', body);
  }
}
