import { AsyncPipe } from '@angular/common';
import { Component, computed, inject, input, linkedSignal, PipeTransform } from '@angular/core';
import { toObservable } from '@angular/core/rxjs-interop';
import { combineLatest, of, shareReplay, switchMap } from 'rxjs';
import { LineChart } from '../../../../components/line-chart/line-chart';
import {
  AggregatedActivityRecords,
  AggregatedActivityRecordValueField,
} from '../../../../models/activity-record';
import { DurationPipe } from '../../../../pipes/duration.pipe';
import { KilometersPipe } from '../../../../pipes/kilometers.pipe';
import { ActivityService } from '../../../../services/activity.service';

type RecordAxis = 'distance' | 'time';

interface ChartRecord {
  altitude?: number;
  x: number;
  value: number;
  value2?: number;
}

@Component({
  imports: [AsyncPipe, LineChart],
  selector: 'app-activity-record-chart',
  styleUrl: './activity-record-chart.scss',
  templateUrl: './activity-record-chart.html',
})
export class ActivityRecordChart {
  private readonly activityService = inject(ActivityService);

  readonly activityId = input.required<number>();
  readonly axis = input.required<RecordAxis>();
  readonly activityDistance = input<number | null>(null);
  readonly activityDuration = input<number | null>(null);
  readonly color = input('primary');
  readonly color2 = input('secondary');
  readonly from = input(0);
  readonly to = input.required<number>();
  readonly maxPoints = input(500);
  readonly title = input.required<string>();
  readonly showAverageInTitle = input(false);
  readonly yField = input.required<AggregatedActivityRecordValueField>();
  readonly yField2 = input<AggregatedActivityRecordValueField | ''>('');
  readonly yAxisPipe = input<PipeTransform | null>(null);
  readonly yAxisPipeArgs = input<readonly unknown[]>([]);
  readonly yAxisPipe2 = input<PipeTransform | null>(null);
  readonly yAxisPipeArgs2 = input<readonly unknown[] | null>(null);

  protected readonly durationPipe = new DurationPipe();
  protected readonly kilometersPipe = new KilometersPipe();
  protected readonly selectedAxis = linkedSignal<RecordAxis>(() => this.axis());
  protected readonly chartTitle = computed(() =>
    this.title().replace(/ by (distance|time)$/i, ` by ${this.selectedAxis()}`),
  );
  private readonly selectedTo = computed(() => {
    if (this.selectedAxis() === 'distance') {
      return this.activityDistance() ?? (this.axis() === 'distance' ? this.to() : 0);
    }
    return this.activityDuration() ?? (this.axis() === 'time' ? this.to() : 0);
  });

  protected readonly records$ = combineLatest([
    toObservable(this.activityId),
    toObservable(this.selectedAxis),
    toObservable(this.from),
    toObservable(this.selectedTo),
    toObservable(this.maxPoints),
  ]).pipe(
    switchMap(([activityId, axis, from, to, maxPoints]) => {
      if (to <= from) {
        return of<AggregatedActivityRecords>({
          axis,
          from,
          to,
          bucketWidth: 0,
          sourceRecordCount: 0,
          points: [],
        });
      }
      return this.activityService.getRecords(activityId, axis, from, to, maxPoints);
    }),
    shareReplay({ bufferSize: 1, refCount: true }),
  );

  protected chartRecords(records: AggregatedActivityRecords): ChartRecord[] {
    const field = this.yField();
    const field2 = this.yField2();
    return records.points.flatMap((record) => {
      const value = record[field].average;
      if (value === null) return [];
      const value2 = field2 ? record[field2].average : null;
      const altitude = record.altitude?.average ?? null;
      return [
        {
          x: record.x,
          value,
          ...(altitude === null ? {} : { altitude }),
          ...(value2 === null ? {} : { value2 }),
        },
      ];
    });
  }

  protected chartMaxValue(
    records: AggregatedActivityRecords,
    field: AggregatedActivityRecordValueField | '',
  ): number {
    if (!field) return 0;
    const maximum = Math.max(0, ...records.points.map((record) => record[field].average ?? 0));
    return maximum * 1.05;
  }

  protected formattedAverages(records: AggregatedActivityRecords): string[] {
    if (!this.showAverageInTitle()) return [];
    const fields = [this.yField(), this.yField2()].filter(
      (field): field is AggregatedActivityRecordValueField => field !== '',
    );
    const averages = fields.flatMap((field) => {
      const values = records.points
        .map((record) => record[field].average)
        .filter((value): value is number => value !== null);
      if (!values.length) return [];
      return [values.reduce((sum, value) => sum + value, 0) / values.length];
    });
    return averages.map((average) => this.durationPipe.transform(average));
  }

  protected xAxisPipe(): DurationPipe | KilometersPipe {
    return this.selectedAxis() === 'distance' ? this.kilometersPipe : this.durationPipe;
  }

  protected xAxisPipeArgs(): readonly unknown[] {
    return this.selectedAxis() === 'distance' ? [1] : [true];
  }

  protected selectAxis(axis: RecordAxis): void {
    this.selectedAxis.set(axis);
  }
}
