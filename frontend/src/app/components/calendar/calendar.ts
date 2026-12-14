import { Component, inject, signal } from '@angular/core';
import { InfiniteScroll } from '../infinite-scroll/infinite-scroll';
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
  imports: [InfiniteScroll],
  selector: 'app-calendar',
  styleUrl: './calendar.scss',
  templateUrl: './calendar.html',
})
export class Calendar {
  private readonly activityService = inject(ActivityService);
  private readonly today = this.getToday();
  private readonly pageSizeWeeks = 10;
  private readonly oldestWeekStart = new Date(Date.UTC(2020, 1, 1));
  private nextPageTo = this.getCurrentWeekStart();
  protected readonly visibleYear = signal<number | null>(null);
  protected readonly weeks = signal<CalendarWeek[]>([]);
  protected readonly loading = signal(false);
  protected readonly hasMore = signal(true);

  constructor() {
    this.loadMore();
  }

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

  protected loadMore(): void {
    if (this.loading() || !this.hasMore()) {
      return;
    }

    const to = new Date(this.nextPageTo);
    const from = new Date(to);
    from.setUTCDate(from.getUTCDate() - this.pageSizeWeeks * 7);
    if (from < this.oldestWeekStart) {
      from.setTime(this.oldestWeekStart.getTime());
    }

    this.loading.set(true);
    this.activityService.getSummaries(from, to, 'day').subscribe({
      next: (summaries) => {
        const newWeeks = this.createWeeks(from, to, summaries);
        this.weeks.update((weeks) => [...weeks, ...newWeeks]);
        this.nextPageTo = from;
        this.hasMore.set(from > this.oldestWeekStart);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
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

  private getCurrentWeekStart(): Date {
    const currentWeek = new Date();
    currentWeek.setUTCHours(0, 0, 0, 0);
    const daysSinceMonday = (currentWeek.getUTCDay() + 6) % 7;
    currentWeek.setUTCDate(currentWeek.getUTCDate() - daysSinceMonday + 7);
    return currentWeek;
  }

  private getToday(): Date {
    const today = new Date();
    today.setUTCHours(0, 0, 0, 0);
    return today;
  }

  private createWeeks(
    from: Date,
    to: Date,
    summaries: { from: string; distance: number }[],
  ): CalendarWeek[] {
    const distances = new Map(
      summaries.map((summary) => [this.dateKey(new Date(summary.from)), summary.distance]),
    );
    const weeks: CalendarWeek[] = [];
    const weeksToDisplay = Math.round((to.getTime() - from.getTime()) / (7 * 86_400_000));
    const firstDay = new Date(from);

    for (let weekIndex = 0; weekIndex < weeksToDisplay; weekIndex += 1) {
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
