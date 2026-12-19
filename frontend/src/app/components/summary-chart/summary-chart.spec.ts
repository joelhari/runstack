import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ActivityService } from '../../services/activity.service';
import { SummaryChart } from './summary-chart';

describe('SummaryChart', () => {
  let component: SummaryChart;
  let fixture: ComponentFixture<SummaryChart>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SummaryChart],
      providers: [{ provide: ActivityService, useValue: { getSummaries: () => of([]) } }],
    }).compileComponents();

    fixture = TestBed.createComponent(SummaryChart);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
