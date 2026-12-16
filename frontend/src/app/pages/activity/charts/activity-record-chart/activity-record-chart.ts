import { AsyncPipe, DecimalPipe } from '@angular/common';
import {
  Component,
  computed,
  inject,
  input,
  linkedSignal,
  PipeTransform,
  signal,
} from '@angular/core';
import { toObservable } from '@angular/core/rxjs-interop';
import { combineLatest, of, shareReplay, switchMap } from 'rxjs';
import { LineChart } from '../../../../components/line-chart/line-chart';
import {
  AggregatedActivityRecords,
  AggregatedActivityRecordValueField,
} from '../../../../models/activity-record';
import { DurationPipe } from '../../../../pipes/duration.pipe';
import { KilometersPipe } from '../../../../pipes/kilometers.pipe';
import { PacePipe } from '../../../../pipes/pace.pipe';
import { ActivityService } from '../../../../services/activity.service';

type RecordAxis = 'distance' | 'time';

interface ChartRecord {
  altitude?: number;
  x: number;
  value: number;
  value2?: number;
}

interface YAxisOption {
  color: string;
  field: AggregatedActivityRecordValueField;
  label: string;
  minY: 'zero' | 'minimum';
  pipe: PipeTransform;
  pipeArgs: readonly unknown[];
  reversed: boolean;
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
  readonly maxPoints = input(500);
  readonly yField = input.required<AggregatedActivityRecordValueField>();
  readonly yField2 = input<AggregatedActivityRecordValueField | ''>('');

  protected readonly decimalPipe = new DecimalPipe('en-US');
  protected readonly durationPipe = new DurationPipe();
  protected readonly kilometersPipe = new KilometersPipe();
  protected readonly pacePipe = new PacePipe();
  
  private readonly rangeFrom = signal(0);
  protected readonly selectedAxis = linkedSignal<RecordAxis>(() => this.axis());
  protected readonly selectedYField = linkedSignal<AggregatedActivityRecordValueField>(() =>
    this.yField(),
  );
  protected readonly selectedYField2 = linkedSignal<AggregatedActivityRecordValueField | ''>(() =>
    this.yField2(),
  );
  protected readonly yAxisOptions: readonly YAxisOption[] = [
    {
      field: 'altitude',
      label: 'Altitude',
      color: 'success',
      minY: 'minimum',
      pipe: this.decimalPipe,
      pipeArgs: ['1.0-0'],
      reversed: false,
    },
    {
      field: 'cadence',
      label: 'Cadence',
      color: 'info',
      minY: 'minimum',
      pipe: this.decimalPipe,
      pipeArgs: ['1.0-0'],
      reversed: false,
    },
    {
      field: 'groundContactTimeMs',
      label: 'Ground contact time',
      color: 'secondary',
      minY: 'minimum',
      pipe: this.decimalPipe,
      pipeArgs: ['1.0-0'],
      reversed: false,
    },
    {
      field: 'heartRate',
      label: 'Heart rate',
      color: 'danger',
      minY: 'zero',
      pipe: this.decimalPipe,
      pipeArgs: ['1.0-0'],
      reversed: false,
    },
    {
      field: 'paceT',
      label: 'Pace',
      color: 'primary',
      minY: 'minimum',
      pipe: this.durationPipe,
      pipeArgs: [],
      reversed: true,
    },
    {
      field: 'power',
      label: 'Power',
      color: 'warning',
      minY: 'zero',
      pipe: this.decimalPipe,
      pipeArgs: ['1.0-0'],
      reversed: false,
    },
    {
      field: 'speed',
      label: 'Speed (pace)',
      color: 'primary',
      minY: 'minimum',
      pipe: this.pacePipe,
      pipeArgs: [],
      reversed: false,
    },
    {
      field: 'temperature',
      label: 'Temperature',
      color: 'warning',
      minY: 'zero',
      pipe: this.decimalPipe,
      pipeArgs: ['1.0-1'],
      reversed: false,
    },
    {
      field: 'verticalOscillation',
      label: 'Vertical oscillation',
      color: 'secondary',
      minY: 'minimum',
      pipe: this.decimalPipe,
      pipeArgs: ['1.0-1'],
      reversed: false,
    },
    {
      field: 'verticalRatio',
      label: 'Vertical ratio',
      color: 'secondary',
      minY: 'minimum',
      pipe: this.decimalPipe,
      pipeArgs: ['1.0-1'],
      reversed: false,
    },
    {
      field: 'stepLength',
      label: 'Step length',
      color: 'secondary',
      minY: 'minimum',
      pipe: this.decimalPipe,
      pipeArgs: ['1.0-2'],
      reversed: false,
    },
  ];
  protected readonly selectedYColor = computed(
    () =>
      this.yAxisOptions.find((option) => option.field === this.selectedYField())?.color ??
      'primary',
  );
  protected readonly selectedYColor2 = computed(
    () =>
      this.yAxisOptions.find((option) => option.field === this.selectedYField2())?.color ??
      'secondary',
  );
  protected readonly selectedYLabel = computed(
    () =>
      this.yAxisOptions.find((option) => option.field === this.selectedYField())?.label ??
      this.selectedYField(),
  );
  protected readonly selectedYLabel2 = computed(() => {
    if (!this.selectedYField2()) return 'None';
    return (
      this.yAxisOptions.find((option) => option.field === this.selectedYField2())?.label ??
      this.selectedYField2()
    );
  });
  protected readonly chartTitle = computed(
    () => `${this.selectedYLabel()} by ${this.selectedAxis().toLowerCase()}`,
  );
  private readonly selectedTo = computed(() => {
    if (this.selectedAxis() === 'distance') {
      return this.activityDistance() ?? 0;
    }
    return this.activityDuration() ?? 0;
  });

  protected readonly records$ = combineLatest([
    toObservable(this.activityId),
    toObservable(this.selectedAxis),
    toObservable(this.rangeFrom),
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
    const field = this.selectedYField();
    const field2 = this.selectedYField2();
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

  protected chartMinValue(
    records: AggregatedActivityRecords,
    field: AggregatedActivityRecordValueField | '',
  ): number {
    if (!field) return 0;
    const values = records.points
      .map((record) => record[field].average)
      .filter((value): value is number => value !== null);
    return values.length ? Math.min(...values) * 0.95 : 0;
  }

  protected chartMinY(
    records: AggregatedActivityRecords,
    field: AggregatedActivityRecordValueField | '',
  ): number {
    return this.yAxisMinimumPolicy(field) === 'minimum' ? this.chartMinValue(records, field) : 0;
  }

  protected chartAxisMin(
    records: AggregatedActivityRecords,
    field: AggregatedActivityRecordValueField | '',
  ): number {
    return this.yAxisOption(field)?.reversed
      ? this.chartMaxValue(records, field)
      : this.chartMinY(records, field);
  }

  protected chartAxisMax(
    records: AggregatedActivityRecords,
    field: AggregatedActivityRecordValueField | '',
  ): number {
    return this.yAxisOption(field)?.reversed
      ? this.chartMinY(records, field)
      : this.chartMaxValue(records, field);
  }

  private yAxisMinimumPolicy(field: AggregatedActivityRecordValueField | ''): YAxisOption['minY'] {
    return this.yAxisOptions.find((option) => option.field === field)?.minY ?? 'zero';
  }

  protected xAxisPipe(): DurationPipe | KilometersPipe {
    return this.selectedAxis() === 'distance' ? this.kilometersPipe : this.durationPipe;
  }

  protected xAxisPipeArgs(): readonly unknown[] {
    return this.selectedAxis() === 'distance' ? [1] : [true];
  }

  protected resolvedYAxisPipe(): PipeTransform | null {
    return this.yAxisOption(this.selectedYField())?.pipe ?? null;
  }

  protected resolvedYAxisPipe2(): PipeTransform | null {
    return this.yAxisOption(this.selectedYField2())?.pipe ?? null;
  }

  protected resolvedYAxisPipeArgs(): readonly unknown[] {
    return this.yAxisOption(this.selectedYField())?.pipeArgs ?? [];
  }

  protected resolvedYAxisPipeArgs2(): readonly unknown[] {
    return this.yAxisOption(this.selectedYField2())?.pipeArgs ?? [];
  }

  private yAxisOption(field: AggregatedActivityRecordValueField | ''): YAxisOption | undefined {
    return this.yAxisOptions.find((option) => option.field === field);
  }

  protected selectAxis(axis: RecordAxis): void {
    this.selectedAxis.set(axis);
  }

  protected selectYField(field: AggregatedActivityRecordValueField): void {
    this.selectedYField.set(field);
  }

  protected selectYField2(field: AggregatedActivityRecordValueField | ''): void {
    this.selectedYField2.set(field);
  }
}
