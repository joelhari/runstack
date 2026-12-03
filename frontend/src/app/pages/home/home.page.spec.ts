import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { ActivityService } from '../../services/activity.service';
import { HomePage } from './home.page';

describe('HomePage', () => {
  let component: HomePage;
  let fixture: ComponentFixture<HomePage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HomePage],
      providers: [
        provideRouter([]),
        { provide: ActivityService, useValue: { getSummaries: () => of([]) } },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(HomePage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render the main navigation', () => {
    const links = Array.from(
      (fixture.nativeElement as HTMLElement).querySelectorAll<HTMLAnchorElement>('nav .nav-link'),
    );

    expect(links.map((link) => link.textContent?.trim())).toEqual(['Home', 'Activities']);
    expect(links.map((link) => link.getAttribute('href'))).toEqual(['/home', '/activities']);
  });

  it('should render the weekly distance chart', () => {
    expect((fixture.nativeElement as HTMLElement).querySelector('app-line-chart')).toBeTruthy();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Total distance per week');
  });
});
