import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { of } from 'rxjs';
import { ActivityService } from '../../../services/activity.service';
import { ActivityRecordChart } from './activity-record-chart/activity-record-chart';
import { Charts } from './charts';

describe('Charts', () => {
  let component: Charts;
  let fixture: ComponentFixture<Charts>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Charts],
      providers: [
        {
          provide: ActivityService,
          useValue: {
            getRecords: () =>
              of({
                axis: 'distance',
                from: 0,
                to: 1,
                bucketWidth: 1,
                sourceRecordCount: 0,
                points: [],
              }),
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(Charts);
    component = fixture.componentInstance;
    fixture.componentRef.setInput('activity', {
      id: 42,
      name: 'Morning run',
      date: '2026-11-21',
      distance: 10,
      duration: 3_600_000,
      averagePace: 360_000,
    });
    fixture.detectChanges();
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('configures distance and time activity record charts', () => {
    const charts = fixture.debugElement
      .queryAll(By.directive(ActivityRecordChart))
      .map((element) => element.componentInstance as ActivityRecordChart);

    expect(charts).toHaveLength(6);
    expect(charts[0].activityId()).toBe(42);
    expect(charts[0].axis()).toBe('distance');
    expect(charts[0].color()).toBe('danger');
    expect(charts[0].to()).toBe(10_000);
    expect(charts[0].title()).toBe('Heart rate by distance');
    expect(charts[0].yField()).toBe('heartRate');
    expect(charts[1].yField()).toBe('power');
    expect(charts[2].axis()).toBe('time');
    expect(charts[2].to()).toBe(3_600_000);
    expect(charts[2].title()).toBe('Time-window pace by time');
    expect(charts[2].yField()).toBe('paceT');
    expect(charts[3].axis()).toBe('distance');
    expect(charts[3].to()).toBe(10_000);
    expect(charts[3].title()).toBe('Time-window pace by distance');
    expect(charts[3].yField()).toBe('paceT');
    expect(charts[4].axis()).toBe('time');
    expect(charts[4].title()).toBe('Distance-window pace by time');
    expect(charts[4].yField()).toBe('paceD');
    expect(charts[5].axis()).toBe('distance');
    expect(charts[5].title()).toBe('Distance-window pace by distance');
    expect(charts[5].yField()).toBe('paceD');
  });
});
