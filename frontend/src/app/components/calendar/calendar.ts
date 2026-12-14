import { AsyncPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { map } from 'rxjs';
import { ActivityService } from '../../services/activity.service';

interface CalendarDay {
  date: Date;
  distance: number;
}

interface CalendarWeek {
  days: CalendarDay[];
  year: number;
  label: string;
}

@Component({
  imports: [AsyncPipe],
  selector: 'app-calendar',
  styleUrl: './calendar.scss',
  templateUrl: './calendar.html',
})
export class Calendar {
  private readonly activityService = inject(ActivityService);
  private readonly today = this.getToday();
  private readonly calendarRange = this.getCalendarRange();
  private readonly weeksToDisplay = Math.round(
    (this.calendarRange.to.getTime() - this.calendarRange.from.getTime()) / (7 * 86_400_000),
  );
  protected readonly visibleYear = signal<number | null>(null);

  protected readonly weeks$ = this.activityService
    .getSummaries(this.calendarRange.from, this.calendarRange.to, 'day')
    .pipe(map((summaries) => this.createWeeks(summaries)));

  protected distanceLabel(distance: number): string {
    return distance.toLocaleString('en-US', {
      maximumFractionDigits: 1,
      minimumFractionDigits: distance > 0 && distance < 10 ? 1 : 0,
    });
  }

  protected distanceSize(distance: number): string {
    const minimumSize = 2.75;
    const maximumSize = 7;
    const distanceAtMaximumSize = 50;
    const normalizedDistance = Math.min(Math.max(distance, 0), distanceAtMaximumSize);
    const size =
      minimumSize +
      (normalizedDistance / distanceAtMaximumSize) * (maximumSize - minimumSize);

    return `${size}rem`;
  }

  protected isFuture(date: Date): boolean {
    return date.getTime() > this.today.getTime();
  }

  protected updateVisibleYear(event: Event): void {
    const calendar = event.currentTarget as HTMLElement;
    const header = calendar.querySelector<HTMLElement>('.calendar-header');
    if (!header) {
      return;
    }

    const headerBottom = header.getBoundingClientRect().bottom;
    const visibleWeek = Array.from(calendar.querySelectorAll<HTMLElement>('.calendar-week')).find(
      (week) => week.getBoundingClientRect().bottom > headerBottom,
    );
    const year = visibleWeek?.dataset['year'];

    if (year) {
      this.visibleYear.set(Number(year));
    }
  }

  private getCalendarRange(): { from: Date; to: Date } {
    // ISO week 40 of 2025 starts on Monday, 29 September 2025.
    const from = new Date(Date.UTC(2025, 8, 29));
    const to = new Date();
    to.setUTCHours(0, 0, 0, 0);
    const daysSinceMonday = (to.getUTCDay() + 6) % 7;
    to.setUTCDate(to.getUTCDate() - daysSinceMonday + 7);

    return { from, to };
  }

  private getToday(): Date {
    const today = new Date();
    today.setUTCHours(0, 0, 0, 0);
    return today;
  }

  private createWeeks(summaries: { from: string; distance: number }[]): CalendarWeek[] {
    const distances = new Map(
      summaries.map((summary) => [this.dateKey(new Date(summary.from)), summary.distance]),
    );
    const weeks: CalendarWeek[] = [];
    const firstDay = new Date(this.calendarRange.from);

    for (let weekIndex = 0; weekIndex < this.weeksToDisplay; weekIndex += 1) {
      const weekStart = new Date(firstDay);
      weekStart.setUTCDate(firstDay.getUTCDate() + weekIndex * 7);
      const days = Array.from({ length: 7 }, (_, dayIndex) => {
        const date = new Date(weekStart);
        date.setUTCDate(weekStart.getUTCDate() + dayIndex);
        return { date, distance: distances.get(this.dateKey(date)) ?? 0 };
      });

      weeks.unshift({
        days,
        year: weekStart.getUTCFullYear(),
        label: this.weekLabel(weekStart, days[6].date),
      });
    }

    this.visibleYear.set(weeks[0]?.year ?? null);

    return weeks;
  }

  private dateKey(date: Date): string {
    return date.toISOString().slice(0, 10);
  }

  private weekLabel(from: Date, to: Date): string {
    const fromMonth = from.toLocaleString('en-US', { month: 'long', timeZone: 'UTC' });
    const toMonth = to.toLocaleString('en-US', { month: 'long', timeZone: 'UTC' });
    return fromMonth === toMonth
      ? `${from.getUTCDate()}. – ${to.getUTCDate()}. ${toMonth}`
      : `${from.getUTCDate()}. ${fromMonth} – ${to.getUTCDate()}. ${toMonth}`;
  }
}
