import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'pace',
})
export class PacePipe implements PipeTransform {
  transform(speed: number | null | undefined): string {
    if (speed === null || speed === undefined || !Number.isFinite(speed) || speed <= 0) {
      return '—';
    }

    const totalSecondsPerKilometer = Math.round(1_000 / speed);
    const minutes = Math.floor(totalSecondsPerKilometer / 60);
    const seconds = totalSecondsPerKilometer % 60;

    return `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')} min/km`;
  }
}
