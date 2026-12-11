import { AsyncPipe, DatePipe, DecimalPipe } from '@angular/common';
import { Component, computed, DestroyRef, HostListener, inject, signal } from '@angular/core';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { Header } from '../../components/header/header';
import { DurationPipe } from '../../pipes/duration.pipe';
import { finalize, forkJoin, map, startWith, Subject, switchMap } from 'rxjs';
import { ActivityService } from '../../services/activity.service';
import { ConnectApiService } from '../../services/connect-api.service';
import { ActivityPage } from '../../models/activity-page';


const PAGE_SIZE: number = 15;
const PAGINATION_SIZE: number = 7;


@Component({
  imports: [AsyncPipe, DatePipe, DecimalPipe, DurationPipe, Header, RouterLink],
  selector: 'app-activities',
  styleUrl: './activities.page.scss',
  templateUrl: './activities.page.html',
})
export class ActivitiesPage {
  private readonly activityService = inject(ActivityService);
  private readonly connectApiService = inject(ConnectApiService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly refreshActivities$ = new Subject<void>();
  readonly page = signal(0);
  readonly pageSize = PAGE_SIZE;
  readonly sort = signal('date,desc');

  readonly tableRows: Array<Array<string>> = [
    ['name', 'Activity'],
    ['date', 'Date'],
    ['distance', 'Distance'],
    ['duration', 'Duration'],
    ['averagePace', 'Average pace'],
  ];

  readonly activitiesPage$ = this.refreshActivities$.pipe(
    startWith(undefined),
    switchMap(() => this.activityService.getAll(this.page(), this.pageSize, this.sort())),
  );
  readonly isUploadModalOpen = signal(false);
  readonly selectedFiles = signal<File[]>([]);
  readonly isUploading = signal(false);
  readonly uploadError = signal<string | null>(null);
  readonly isSyncing = signal(false);
  readonly syncError = signal<string | null>(null);
  readonly syncMessage = signal<string | null>(null);

  readonly totalPages = toSignal(
    this.activitiesPage$.pipe(
      map((page) => page.page.totalPages),
    ), {initialValue: 0});
  readonly paginationPages = computed(() => {
    let _totalPages: number = this.totalPages();
    if (_totalPages <= PAGINATION_SIZE) {
      let pagination: Array<number> = new Array(_totalPages);
      for (let i = 0; i < _totalPages; i++) {
        pagination[i] = i;
      }
      return pagination;
    } else {
      let _page: number = this.page();
      let pagination: Array<number> = new Array(PAGINATION_SIZE);
      let start: number = Math.min(
        Math.max(0, _page - Math.floor(PAGINATION_SIZE/2)),
        _totalPages - PAGINATION_SIZE);
      for (let i = 0; i < PAGINATION_SIZE; i++) {
        pagination[i] = start + i;
      }
      return pagination;
    }
  });

  syncActivities(): void {
    this.isSyncing.set(true);
    this.syncError.set(null);
    this.syncMessage.set(null);
    this.connectApiService
      .loadNewActivities()
      .pipe(
        finalize(() => this.isSyncing.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (result) => {
          this.syncMessage.set(
            result.activitiesImported === 1
              ? 'Loaded 1 activity from Garmin.'
              : `Loaded ${result.activitiesImported} activities from Garmin.`,
          );
          this.refreshActivities$.next();
        },
        error: () =>
          this.syncError.set('Activities could not be loaded from Garmin. Please try again.'),
      });
  }

  openUploadModal(): void {
    this.selectedFiles.set([]);
    this.uploadError.set(null);
    this.isUploadModalOpen.set(true);
  }

  closeUploadModal(): void {
    if (!this.isUploading()) {
      this.isUploadModalOpen.set(false);
    }
  }

  selectFiles(event: Event): void {
    const input = event.target as HTMLInputElement;
    const files = Array.from(input.files ?? []);
    const hasInvalidFile = files.some((file) => !file.name.toLowerCase().endsWith('.fit'));

    this.selectedFiles.set(files);
    this.uploadError.set(hasInvalidFile ? 'Please select only .fit files.' : null);
  }

  uploadActivities(): void {
    const files = this.selectedFiles();
    if (!files.length || files.some((file) => !file.name.toLowerCase().endsWith('.fit'))) {
      this.uploadError.set('Please select one or more .fit files.');
      return;
    }

    this.isUploading.set(true);
    this.uploadError.set(null);
    forkJoin(files.map((file) => this.activityService.upload(file)))
      .pipe(
        finalize(() => this.isUploading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: () => {
          this.isUploadModalOpen.set(false);
          this.refreshActivities$.next();
        },
        error: () =>
          this.uploadError.set('The activities could not all be uploaded. Please try again.'),
      });
  }

  previousPage(activityPage: ActivityPage): void {
    if (this.page() > 0) {
      this.page.update((page) => page - 1);
      this.refreshActivities$.next();
    }
  }

  toPage(page: number): void {
    if (0 <= page && page < this.totalPages()) {
      this.page.update((p) => page);
      this.refreshActivities$.next();
    }
  }

  nextPage(totalPages: number): void {
    if (this.page() + 1 < totalPages) {
      this.page.update((page) => page + 1);
      this.refreshActivities$.next();
    }
  }

  sortBy(field: string, asc: boolean): void {
    this.sort.update((sort) => `${field},${asc ? 'asc' : 'desc'}`);
    this.refreshActivities$.next();
  }

  @HostListener('document:keydown.escape')
  handleEscape(): void {
    this.closeUploadModal();
  }
}
