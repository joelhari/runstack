import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { of } from 'rxjs';
import { LineChart } from '../../../../components/line-chart/line-chart';
import { ActivityService } from '../../../../services/activity.service';
import { ActivityRecordChart } from './activity-record-chart';

describe('ActivityRecordChart', () => {
  let fixture: ComponentFixture<ActivityRecordChart>;
  let getRecords: ReturnType<typeof vi.fn>;

  beforeEach(async () => {
    getRecords = vi.fn().mockReturnValue(
      of({
        axis: 'time',
        from: 0,
        to: 3_600_000,
        bucketWidth: 7_200,
        sourceRecordCount: 20,
        points: [
          {
            x: 1_000,
            heartRate: { average: 140, minimum: 130, maximum: 150, count: 10 },
            speed: { average: 3.3333333, minimum: 3.2, maximum: 3.5, count: 10 },
            paceT: { average: 300_000, minimum: 290_000, maximum: 310_000, count: 10 },
            power: { average: 250, minimum: 240, maximum: 260, count: 10 },
          },
          {
            x: 2_000,
            heartRate: { average: null, minimum: null, maximum: null, count: 0 },
            speed: { average: 3.125, minimum: 3, maximum: 3.25, count: 10 },
            paceT: { average: 320_000, minimum: 310_000, maximum: 330_000, count: 10 },
            power: { average: 270, minimum: 260, maximum: 280, count: 10 },
          },
        ],
      }),
    );
    await TestBed.configureTestingModule({
      imports: [ActivityRecordChart],
      providers: [{ provide: ActivityService, useValue: { getRecords } }],
    }).compileComponents();

    fixture = TestBed.createComponent(ActivityRecordChart);
    fixture.componentRef.setInput('activityId', 42);
    fixture.componentRef.setInput('axis', 'time');
    fixture.componentRef.setInput('activityDistance', 10_000);
    fixture.componentRef.setInput('activityDuration', 3_600_000);
    fixture.componentRef.setInput('yField', 'heartRate');
    fixture.componentRef.setInput('yField2', 'power');
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('loads its range and configures the line chart', () => {
    expect(getRecords).toHaveBeenCalledWith(42, 'time', 0, 3_600_000, 500);

    const chart = fixture.debugElement.query(By.directive(LineChart))
      .componentInstance as LineChart;
    expect(chart.records()).toEqual([{ x: 1_000, value: 140, value2: 250 }]);
    expect(chart.color()).toBe('danger');
    expect(chart.xField()).toBe('x');
    expect(chart.yField()).toBe('value');
    expect(chart.yField2()).toBe('value2');
    expect(chart.color2()).toBe('warning');
    expect(chart.minX()).toBe(0);
    expect(chart.maxX()).toBe(3_600_000);
    expect(chart.maxY()).toBe(147);
    expect(chart.maxY2()).toBe(283.5);
    expect(chart.yAxisPipe()?.transform(140, ...chart.yAxisPipeArgs())).toBe('140');
    expect(chart.yAxisPipeArgs()).toEqual(['1.0-0']);
    expect(chart.yAxisPipe2()?.transform(250, ...(chart.yAxisPipeArgs2() ?? []))).toBe('250');
    expect(chart.yAxisPipeArgs2()).toEqual(['1.0-0']);
  });

  it('switches the x-axis between time and distance', async () => {
    const buttons = fixture.nativeElement.querySelectorAll('.btn-group button');
    expect(buttons[1].classList.contains('active')).toBe(true);

    buttons[0].click();
    fixture.detectChanges();
    await fixture.whenStable();

    expect(buttons[0].classList.contains('active')).toBe(true);
    expect(getRecords).toHaveBeenCalledWith(42, 'distance', 0, 10_000, 500);
    expect(fixture.nativeElement.querySelector('figcaption').textContent).toContain(
      'Heart rate by distance',
    );
  });

  it('selects the primary y-axis value from the dropdown', () => {
    const powerOptions = fixture.nativeElement.querySelectorAll(
      '.dropdown-item',
    ) as NodeListOf<HTMLButtonElement>;
    const powerOption = Array.from(powerOptions).find(
      (button) => button.textContent?.trim() === 'Power',
    );

    powerOption?.click();
    fixture.detectChanges();

    const chart = fixture.debugElement.query(By.directive(LineChart))
      .componentInstance as LineChart;
    expect(chart.records()).toEqual([
      { x: 1_000, value: 250, value2: 250 },
      { x: 2_000, value: 270, value2: 270 },
    ]);
    expect(chart.maxY()).toBe(283.5);
    expect(chart.color()).toBe('warning');
    expect(fixture.nativeElement.querySelector('.dropdown-toggle').textContent.trim()).toBe(
      'Power',
    );
    expect(fixture.nativeElement.querySelector('figcaption').textContent).toContain(
      'Power by time',
    );
  });

  it('allows the second y-axis value to be cleared', () => {
    const noneOption = fixture.nativeElement.querySelector(
      '.secondary-y-dropdown-menu .dropdown-item',
    ) as HTMLButtonElement;

    noneOption.click();
    fixture.detectChanges();

    const chart = fixture.debugElement.query(By.directive(LineChart))
      .componentInstance as LineChart;
    expect(chart.yField2()).toBe('');
    expect(chart.records()).toEqual([{ x: 1_000, value: 140 }]);
    expect(
      fixture.nativeElement.querySelector('.secondary-y-dropdown-toggle').textContent.trim(),
    ).toBe('None');
  });

  it('uses the y-axis option minimum policy', () => {
    const options = fixture.nativeElement.querySelectorAll(
      '.dropdown-menu:not(.secondary-y-dropdown-menu) .dropdown-item',
    ) as NodeListOf<HTMLButtonElement>;
    const paceOption = Array.from(options).find((button) => button.textContent?.trim() === 'Pace');

    paceOption?.click();
    fixture.detectChanges();

    const chart = fixture.debugElement.query(By.directive(LineChart))
      .componentInstance as LineChart;
    expect(chart.minY()).toBe(336_000);
    expect(chart.maxY()).toBe(285_000);
  });

  it('formats speed as pace', () => {
    const options = fixture.nativeElement.querySelectorAll(
      '.dropdown-menu:not(.secondary-y-dropdown-menu) .dropdown-item',
    ) as NodeListOf<HTMLButtonElement>;
    const speedOption = Array.from(options).find(
      (button) => button.textContent?.trim() === 'Speed (pace)',
    );

    speedOption?.click();
    fixture.detectChanges();

    const chart = fixture.debugElement.query(By.directive(LineChart))
      .componentInstance as LineChart;
    expect(chart.yAxisPipe()?.transform(3.3333333)).toBe('05:00 min/km');
    expect(chart.yAxisPipeArgs()).toEqual([]);
  });
});
