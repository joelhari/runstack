import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { ActivityService } from '../../services/activity.service';
import { ActivitiesPage } from './activities.page';
import { ConnectApiService } from '../../services/connect-api.service';

describe('ActivitiesPage', () => {
  let component: ActivitiesPage;
  let fixture: ComponentFixture<ActivitiesPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ActivitiesPage],
      providers: [
        provideRouter([]),
        {
          provide: ActivityService,
          useValue: {
            getAll: () =>
              of({
                content: [{
                  id: 1,
                  name: 'Morning run',
                  date: '2026-11-18',
                  distance: 5,
                  duration: 1_800_000,
                  averagePace: 360_000,
                }],
                number: 0,
                size: 20,
                totalElements: 1,
                totalPages: 1,
                first: true,
                last: true,
              }),
            upload: () => of({}),
          },
        },
        {
          provide: ConnectApiService,
          useValue: {
            loadNewActivities: () =>
              of({ activitiesFound: 0, activitiesImported: 0, previousSyncAt: '', syncedAt: '' }),
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(ActivitiesPage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('renders activities using the lap table layout', () => {
    const table = (fixture.nativeElement as HTMLElement).querySelector('table');
    const headings = Array.from(table?.querySelectorAll('thead th') ?? []).map((heading) =>
      heading.textContent?.trim(),
    );

    expect(table?.classList.contains('table-hover')).toBe(true);
    expect(table?.classList.contains('align-middle')).toBe(true);
    expect(headings).toEqual(['Activity', 'Date', 'Distance', 'Duration', 'Average pace']);
  });

  it('loads new activities from Garmin', () => {
    const connectApi = TestBed.inject(ConnectApiService);
    const loadNewActivities = vi.spyOn(connectApi, 'loadNewActivities');

    const button = Array.from(
      (fixture.nativeElement as HTMLElement).querySelectorAll('button'),
    ).find((candidate) => candidate.textContent?.trim() === 'Load from Garmin');
    button?.click();
    fixture.detectChanges();

    expect(loadNewActivities).toHaveBeenCalledOnce();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'Loaded 0 activities from Garmin.',
    );
  });
});
