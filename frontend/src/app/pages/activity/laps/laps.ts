import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, ElementRef, inject, input, signal } from '@angular/core';
import { BarChart } from '../../../components/bar-chart/bar-chart';
import { ActivityLap } from '../../../models/activity-lap';
import { DurationPipe } from '../../../pipes/duration.pipe';
import { KilometersPipe } from '../../../pipes/kilometers.pipe';
import { PacePipe } from '../../../pipes/pace.pipe';

interface LapColumn {
  title: string;
  value: (lap: ActivityLap) => string;
}

interface LapChartRecord {
  barIndex: number;
  distance: number;
  lapDistance: number;
  lapId: number;
  pace: number;
}

@Component({
  imports: [BarChart],
  selector: 'app-laps',
  styleUrl: './laps.scss',
  templateUrl: './laps.html',
})
export class Laps {
  private readonly elementRef = inject<ElementRef<HTMLElement>>(ElementRef);

  readonly laps = input<readonly ActivityLap[] | null>(null);

  protected readonly durationPipe = new DurationPipe();
  protected readonly datePipe = new DatePipe('en-US');
  protected readonly decimalPipe = new DecimalPipe('en-US');
  protected readonly highlightedBarIndex = signal<number | null>(null);
  protected readonly highlightedLapId = signal<number | null>(null);
  protected readonly kilometersPipe = new KilometersPipe();
  protected readonly pacePipe = new PacePipe();

  protected readonly columns: readonly LapColumn[] = [
    { title: 'Start time', value: (lap) => this.datePipe.transform(lap.startedAt, 'medium') ?? '—' },
    { title: 'Distance', value: (lap) => this.kilometersPipe.transform(lap.distance, 2) },
    { title: 'Elapsed duration', value: (lap) => this.durationPipe.transform(lap.elapsedDuration) },
    { title: 'Timer duration', value: (lap) => this.durationPipe.transform(lap.timerDuration) },
    { title: 'Average pace', value: (lap) => this.durationPipe.transform(lap.averagePace) },
    { title: 'Total strides', value: (lap) => this.number(lap.totalStrides, '1.0-0') },
    { title: 'Enhanced average speed', value: (lap) => this.pace(lap.enhancedAverageSpeed) },
    { title: 'Enhanced maximum speed', value: (lap) => this.pace(lap.enhancedMaximumSpeed) },
    { title: 'Grade-adjusted average speed', value: (lap) => this.pace(lap.averageGradeAdjustedSpeed) },
    { title: 'Average heart rate', value: (lap) => this.number(lap.averageHeartRate, '1.0-0', ' bpm') },
    { title: 'Maximum heart rate', value: (lap) => this.number(lap.maximumHeartRate, '1.0-0', ' bpm') },
    { title: 'Average cadence', value: (lap) => this.number(lap.averageCadence, '1.0-0', ' spm') },
    { title: 'Maximum cadence', value: (lap) => this.number(lap.maximumCadence, '1.0-0', ' spm') },
    { title: 'Average power', value: (lap) => this.number(lap.averagePower, '1.0-0', ' W') },
    { title: 'Maximum power', value: (lap) => this.number(lap.maximumPower, '1.0-0', ' W') },
    { title: 'Normalized power', value: (lap) => this.number(lap.normalizedPower, '1.0-0', ' W') },
    { title: 'Total ascent', value: (lap) => this.number(lap.totalAscent, '1.0-0', ' m') },
    { title: 'Total descent', value: (lap) => this.number(lap.totalDescent, '1.0-0', ' m') },
    { title: 'Average vertical oscillation', value: (lap) => this.number(lap.averageVerticalOscillation, '1.0-2', ' mm') },
    { title: 'Average stance time', value: (lap) => this.number(lap.averageStanceTime, '1.0-2', ' ms') },
    { title: 'Average vertical ratio', value: (lap) => this.number(lap.averageVerticalRatio, '1.0-2', '%') },
    { title: 'Average step length', value: (lap) => this.number(lap.averageStepLength, '1.0-2', ' mm') },
    { title: 'Average temperature', value: (lap) => this.number(lap.averageTemperature, '1.0-0', ' °C') },
    { title: 'Minimum temperature', value: (lap) => this.number(lap.minimumTemperature, '1.0-0', ' °C') },
    { title: 'Maximum temperature', value: (lap) => this.number(lap.maximumTemperature, '1.0-0', ' °C') },
    { title: 'Total calories', value: (lap) => this.number(lap.totalCalories, '1.0-0', ' kcal') },
    { title: 'Metabolic calories', value: (lap) => this.number(lap.metabolicCalories, '1.0-0', ' kcal') },
    { title: 'Enhanced average altitude', value: (lap) => this.number(lap.enhancedAverageAltitude, '1.0-1', ' m') },
    { title: 'Enhanced minimum altitude', value: (lap) => this.number(lap.enhancedMinimumAltitude, '1.0-1', ' m') },
    { title: 'Enhanced maximum altitude', value: (lap) => this.number(lap.enhancedMaximumAltitude, '1.0-1', ' m') },
  ];

  private number(value: number | null, format: string, unit = ''): string {
    return value === null ? '—' : `${this.decimalPipe.transform(value, format)}${unit}`;
  }

  private pace(value: number | null): string {
    return this.pacePipe.transform(value);
  }

  protected lapChartRecords(laps: readonly ActivityLap[]): LapChartRecord[] {
    let distance = 0;
    return laps.map((lap, barIndex) => {
      const lapDistance = lap.distance ?? 0;
      const record = {
        barIndex,
        distance,
        lapDistance,
        lapId: lap.id,
        pace: lap.averagePace ?? 0,
      };
      distance += lapDistance;
      return record;
    });
  }

  protected highlightLap(record: object): void {
    const { barIndex, lapId } = record as LapChartRecord;
    this.highlightedBarIndex.set(barIndex);
    this.highlightedLapId.set(lapId);
    this.scrollLapIntoView(lapId);
  }

  protected clearHighlightedLap(record: object): void {
    const lapId = (record as LapChartRecord).lapId;
    if (this.highlightedLapId() === lapId) {
      this.highlightedBarIndex.set(null);
      this.highlightedLapId.set(null);
    }
  }

  protected highlightLapRow(lapId: number, barIndex: number): void {
    this.highlightedLapId.set(lapId);
    this.highlightedBarIndex.set(barIndex);
  }

  protected clearHighlightedLapRow(lapId: number): void {
    if (this.highlightedLapId() === lapId) {
      this.highlightedLapId.set(null);
      this.highlightedBarIndex.set(null);
    }
  }

  protected lapChartMaxDistance(laps: readonly ActivityLap[]): number {
    return laps.reduce((total, lap) => total + (lap.distance ?? 0), 0);
  }

  protected lapChartMinPace(laps: readonly ActivityLap[]): number {
    const paces = this.lapPaces(laps);
    return paces.length ? Math.max(...paces) + 60_000 : 10_000;
  }

  protected lapChartMaxPace(laps: readonly ActivityLap[]): number {
    const paces = this.lapPaces(laps);
    return paces.length ? Math.max(0, Math.min(...paces) - 10_000) : 0;
  }

  private lapPaces(laps: readonly ActivityLap[]): number[] {
    return laps.flatMap((lap) => (lap.averagePace === null ? [] : [lap.averagePace]));
  }

  private scrollLapIntoView(lapId: number): void {
    const host = this.elementRef.nativeElement;
    const scrollContainer = host.querySelector<HTMLElement>('.lap-table');
    const header = scrollContainer?.querySelector<HTMLElement>('thead');
    const row = scrollContainer?.querySelector<HTMLElement>(`tr[data-lap-id="${lapId}"]`);
    if (!scrollContainer || !header || !row) return;

    const containerRect = scrollContainer.getBoundingClientRect();
    const headerRect = header.getBoundingClientRect();
    const rowRect = row.getBoundingClientRect();
    const visibleTop = Math.max(containerRect.top, headerRect.bottom);

    if (rowRect.top < visibleTop) {
      scrollContainer.scrollTop -= visibleTop - rowRect.top;
    } else if (rowRect.bottom > containerRect.bottom) {
      scrollContainer.scrollTop += rowRect.bottom - containerRect.bottom;
    }
  }
}
