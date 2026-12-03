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
          useValue: { getAll: () => of([]), upload: () => of({}) },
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
