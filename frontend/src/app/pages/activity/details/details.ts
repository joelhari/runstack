import { DecimalPipe } from '@angular/common';
import { Component, PipeTransform, input } from '@angular/core';
import { Activity } from '../../../models/activity';
import { DurationPipe } from '../../../pipes/duration.pipe';
import { PacePipe } from '../../../pipes/pace.pipe';
import { KilometersPipe } from '../../../pipes/kilometers.pipe';

type ActivityMetric = Exclude<keyof Activity, 'id' | 'name' | 'date'>;

interface DetailField {
  key: ActivityMetric;
  title: string;
  pipe: PipeTransform;
  pipeArgs: readonly unknown[];
  unit?: string;
}

interface DetailGroup {
  title: string | null;
  fields: readonly DetailField[][];
}

@Component({
  selector: 'app-details',
  styleUrl: './details.scss',
  templateUrl: './details.html',
})
export class Details {
  readonly activity = input.required<Activity>();

  private readonly decimalPipe = new DecimalPipe('en-US');
  private readonly durationPipe = new DurationPipe();
  private readonly kilometersPipe = new KilometersPipe();
  private readonly pacePipe = new PacePipe();

  protected readonly groups: readonly DetailGroup[] = [
    {
      title: null,
      fields: [
        [
          { key: 'distance', title: 'Distance', pipe: this.kilometersPipe, pipeArgs: [] },
          { key: 'duration', title: 'Duration', pipe: this.durationPipe, pipeArgs: [true] },
          { key: 'averagePace', title: 'Average pace', pipe: this.durationPipe, pipeArgs: [] },
        ]
      ],
    },
    {
      title: 'Performance',
      fields: [
        [
          { key: 'timerDuration', title: 'Timer duration', pipe: this.durationPipe, pipeArgs: [true] },
          { key: 'totalStrides', title: 'Total strides', pipe: this.decimalPipe, pipeArgs: ['1.0-0'] },
        ], [
          { key: 'enhancedAverageSpeed', title: 'Enhanced average speed', pipe: this.pacePipe, pipeArgs: [] },
          { key: 'enhancedMaximumSpeed', title: 'Enhanced maximum speed', pipe: this.pacePipe, pipeArgs: [] },
          { key: 'averageGradeAdjustedSpeed', title: 'Grade-adjusted average speed', pipe: this.pacePipe, pipeArgs: [] },
        ], [
          { key: 'averagePower', title: 'Average power', pipe: this.decimalPipe, pipeArgs: ['1.0-0'], unit: ' W' },
          { key: 'maximumPower', title: 'Maximum power', pipe: this.decimalPipe, pipeArgs: ['1.0-0'], unit: ' W' },
          { key: 'normalizedPower', title: 'Normalized power', pipe: this.decimalPipe, pipeArgs: ['1.0-0'], unit: ' W' },
        ], [
          { key: 'totalAscent', title: 'Total ascent', pipe: this.decimalPipe, pipeArgs: ['1.0-0'], unit: ' m' },
          { key: 'totalDescent', title: 'Total descent', pipe: this.decimalPipe, pipeArgs: ['1.0-0'], unit: ' m' },
        ],
      ],
    },
    {
      title: 'Heart rate and cadence',
      fields: [
        [
          { key: 'averageHeartRate', title: 'Average heart rate', pipe: this.decimalPipe, pipeArgs: ['1.0-0'], unit: ' bpm' },
          { key: 'maximumHeartRate', title: 'Maximum heart rate', pipe: this.decimalPipe, pipeArgs: ['1.0-0'], unit: ' bpm' },
        ], [
          { key: 'averageRunningCadence', title: 'Average running cadence', pipe: this.decimalPipe, pipeArgs: ['1.0-0'], unit: ' spm' },
          { key: 'maximumRunningCadence', title: 'Maximum running cadence', pipe: this.decimalPipe, pipeArgs: ['1.0-0'], unit: ' spm' },
        ],
      ]
    },
    {
      title: 'Running dynamics',
      fields: [
        [
          { key: 'averageVerticalOscillation', title: 'Average vertical oscillation', pipe: this.decimalPipe, pipeArgs: ['1.0-2'], unit: ' mm' },
          { key: 'averageStanceTime', title: 'Average stance time', pipe: this.decimalPipe, pipeArgs: ['1.0-2'], unit: ' ms' },
          { key: 'averageVerticalRatio', title: 'Average vertical ratio', pipe: this.decimalPipe, pipeArgs: ['1.0-2'], unit: '%' },
          { key: 'averageStepLength', title: 'Average step length', pipe: this.decimalPipe, pipeArgs: ['1.0-2'], unit: ' mm' },
        ],
      ]
    },
    {
      title: 'Other metrics',
      fields:  [
        [
          { key: 'averageTemperature', title: 'Average temperature', pipe: this.decimalPipe, pipeArgs: ['1.0-0'], unit: ' °C' },
          { key: 'minimumTemperature', title: 'Minimum temperature', pipe: this.decimalPipe, pipeArgs: ['1.0-0'], unit: ' °C' },
          { key: 'maximumTemperature', title: 'Maximum temperature', pipe: this.decimalPipe, pipeArgs: ['1.0-0'], unit: ' °C' },
        ], [
          { key: 'totalTrainingEffect', title: 'Total training effect', pipe: this.decimalPipe, pipeArgs: ['1.0-2'] },
          { key: 'totalAnaerobicTrainingEffect', title: 'Total anaerobic training effect', pipe: this.decimalPipe, pipeArgs: ['1.0-2'] },
        ], [
          { key: 'totalCalories', title: 'Total calories', pipe: this.decimalPipe, pipeArgs: ['1.0-0'], unit: ' kcal' },
          { key: 'metabolicCalories', title: 'Metabolic calories', pipe: this.decimalPipe, pipeArgs: ['1.0-0'], unit: ' kcal' },
        ]
      ]
    },
  ];

  protected hasValue(value: number | null | undefined): boolean {
    return value !== null && value !== undefined;
  }

  protected hasValues(fields: readonly DetailField[][]): boolean {
    return fields.some((fieldGroup) => fieldGroup.some((field) => this.hasValue(this.activity()[field.key])));
  }

  protected formatField(field: DetailField): string {
    const value = this.activity()[field.key];
    return `${field.pipe.transform(value, ...field.pipeArgs)}${field.unit ?? ''}`;
  }
}
