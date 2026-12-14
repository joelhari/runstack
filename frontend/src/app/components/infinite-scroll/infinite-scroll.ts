import { Component, HostListener, output } from '@angular/core';

@Component({
  imports: [],
  selector: 'app-infinite-scroll',
  styleUrl: './infinite-scroll.scss',
  templateUrl: './infinite-scroll.html',
})
export class InfiniteScroll {
  readonly nearBottom = output<void>();

  private readonly threshold = 240;
  private hasNotifiedForCurrentBottom = false;

  @HostListener('scroll', ['$event'])
  protected onScroll(event: Event): void {
    const element = event.currentTarget as HTMLElement;
    const distanceFromBottom = element.scrollHeight - element.scrollTop - element.clientHeight;
    const isNearBottom = distanceFromBottom <= this.threshold;

    if (isNearBottom && !this.hasNotifiedForCurrentBottom) {
      this.hasNotifiedForCurrentBottom = true;
      this.nearBottom.emit();
    } else if (!isNearBottom) {
      this.hasNotifiedForCurrentBottom = false;
    }
  }
}
