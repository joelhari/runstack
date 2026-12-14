export type ActivitySummaryInterval = 'day' | 'week' | 'month';

export interface ActivitySummary {
  from: string;
  to: string;
  distance: number;
  duration: number;
  activityCount: number;
}
