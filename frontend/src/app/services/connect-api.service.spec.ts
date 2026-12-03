import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ConnectApiService } from './connect-api.service';

describe('ConnectApiService', () => {
  let service: ConnectApiService;
  let httpTesting: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ConnectApiService);
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpTesting.verify());

  it('triggers a Connect API activity sync', () => {
    service.loadNewActivities().subscribe();

    const request = httpTesting.expectOne(
      'http://localhost:8080/api/v1/connect-api/activities/sync',
    );
    expect(request.request.method).toBe('POST');
    request.flush({
      activitiesFound: 2,
      activitiesImported: 2,
      previousSyncAt: '2026-12-01T00:00:00Z',
      syncedAt: '2026-12-03T10:00:00Z',
    });
  });
});
