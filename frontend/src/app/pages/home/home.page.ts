import { AsyncPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { map } from 'rxjs';
import { Header } from '../../components/header/header';
import { LineChart } from '../../components/line-chart/line-chart';
import { Calendar } from '../../components/calendar/calendar';
import { ActivityService } from '../../services/activity.service';

interface WeeklyDistanceChartRecord {
  distance: number;
  index: number;
  label: string;
}

@Component({
  imports: [AsyncPipe, Header, LineChart, Calendar],
  selector: 'app-home',
  styleUrl: './home.page.scss',
  templateUrl: './home.page.html',
})
export class HomePage {
  private readonly activityService = inject(ActivityService);

  private readonly range = this.weekRange(12);
  protected readonly weeklyDistance$ = this.activityService
    .getSummaries(this.range.from, this.range.to, 'week')
    .pipe(
      map((summaries) => {
        const records: WeeklyDistanceChartRecord[] = summaries.map((summary, index) => ({
          distance: summary.distance,
          index,
          label: this.isoWeekLabel(summary.from),
        }));
        const greatestDistance = Math.max(0, ...records.map((record) => record.distance));
        return {
          records,
          minX: 0,
          maxX: Math.max(records.length - 1, 1),
          maxDistance: greatestDistance > 0 ? greatestDistance * 1.1 : 1,
        };
      }),
    );

  private weekRange(numberOfWeeks: number): { from: Date; to: Date } {
    const to = new Date();
    to.setUTCHours(0, 0, 0, 0);
    to.setUTCDate(to.getUTCDate() + (8 - (to.getUTCDay() || 7)));
    const from = new Date(to);
    from.setUTCDate(from.getUTCDate() - numberOfWeeks * 7);
    return { from, to };
  }

  private isoWeekLabel(value: string): string {
    const date = new Date(value);
    const day = date.getUTCDay() || 7;
    date.setUTCDate(date.getUTCDate() + 4 - day);
    const year = date.getUTCFullYear();
    const yearStart = new Date(Date.UTC(year, 0, 1));
    const week = Math.ceil(((date.getTime() - yearStart.getTime()) / 86_400_000 + 1) / 7);
    return `${String(week).padStart(2, '0')}/${year}`;
  }
}
