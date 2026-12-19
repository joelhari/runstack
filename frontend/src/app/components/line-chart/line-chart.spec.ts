import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Pipe, PipeTransform } from '@angular/core';
import { LineChart } from './line-chart';

@Pipe({ name: 'testLineChartPipe' })
class TestLineChartPipe implements PipeTransform {
  transform(value: number, prefix: string): string {
    return `${prefix}${value}`;
  }
}

describe('LineChart', () => {
  let component: LineChart;
  let fixture: ComponentFixture<LineChart>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LineChart],
    }).compileComponents();

    fixture = TestBed.createComponent(LineChart);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should draw a line through the configured record values', () => {
    fixture.componentRef.setInput('records', [
      { distance: 0, elevation: 10 },
      { distance: 50, elevation: 15 },
      { distance: 100, elevation: 20 },
    ]);
    fixture.componentRef.setInput('xField', 'distance');
    fixture.componentRef.setInput('yField', 'elevation');
    fixture.componentRef.setInput('xLabelField', 'label');
    fixture.componentRef.setInput('minX', 0);
    fixture.componentRef.setInput('maxX', 100);
    fixture.componentRef.setInput('minY', 10);
    fixture.componentRef.setInput('maxY', 20);
    fixture.detectChanges();

    const polyline = fixture.nativeElement.querySelector('polyline');
    expect(polyline.getAttribute('points')).toBe('0,100 50,50 100,0');
  });

  it('draws a circle at every data point', () => {
    fixture.componentRef.setInput('records', [
      { distance: 0, elevation: 10 },
      { distance: 50, elevation: 15 },
      { distance: 100, elevation: 20 },
    ]);
    fixture.componentRef.setInput('xField', 'distance');
    fixture.componentRef.setInput('yField', 'elevation');
    fixture.componentRef.setInput('xLabelField', 'label');
    fixture.componentRef.setInput('minX', 0);
    fixture.componentRef.setInput('maxX', 100);
    fixture.componentRef.setInput('minY', 10);
    fixture.componentRef.setInput('maxY', 20);
    fixture.detectChanges();

    const circles = fixture.nativeElement.querySelectorAll('.line-chart-point');
    expect(circles).toHaveLength(3);
    expect(circles[1].style.left).toBe('50%');
    expect(circles[1].style.top).toBe('50%');
  });

  it('does not draw point markers without x-axis labels', () => {
    fixture.componentRef.setInput('records', [{ distance: 0, elevation: 10 }]);
    fixture.componentRef.setInput('xField', 'distance');
    fixture.componentRef.setInput('yField', 'elevation');
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelectorAll('.line-chart-point')).toHaveLength(0);
  });

  it('uses the selected Bootstrap color for the line', () => {
    fixture.componentRef.setInput('color', 'danger');
    fixture.detectChanges();

    const svg = fixture.nativeElement.querySelector('svg');
    expect(svg.classList.contains('text-danger')).toBe(true);
  });

  it('draws altitude as a filled background area', () => {
    fixture.componentRef.setInput('records', [
      { x: 0, value: 10, altitude: 400 },
      { x: 50, value: 20, altitude: 500 },
      { x: 100, value: 15, altitude: 450 },
    ]);
    fixture.componentRef.setInput('xField', 'x');
    fixture.componentRef.setInput('yField', 'value');
    fixture.detectChanges();

    const area = fixture.nativeElement.querySelector('.line-chart-background-area');
    expect(area.classList.contains('z-0')).toBe(true);
    expect(area.querySelector('polygon').getAttribute('points')).toBe(
      '0,100 0,93.10344827586206 0,93.10344827586206 50,58.62068965517241 100,75.86206896551724 100,75.86206896551724 100,100',
    );
  });

  it('uses the chart records and x axis for a configured background field', () => {
    fixture.componentRef.setInput('records', [
      { distance: 25, value: 10, elevation: 400 },
      { distance: 75, value: 20, elevation: 500 },
    ]);
    fixture.componentRef.setInput('xField', 'distance');
    fixture.componentRef.setInput('yField', 'value');
    fixture.componentRef.setInput('backgroundYField', 'elevation');
    fixture.detectChanges();

    const polygon = fixture.nativeElement.querySelector('.line-chart-background-area polygon');
    expect(polygon.getAttribute('points')).toBe(
      '0,100 0,93.10344827586206 25,93.10344827586206 75,58.62068965517241 100,58.62068965517241 100,100',
    );
    expect('altitudeRecords' in component).toBe(false);
    expect('altitudeXField' in component).toBe(false);
  });

  it('draws an optional second line with an independent right y axis', () => {
    const pipe = new TestLineChartPipe();
    fixture.componentRef.setInput('records', [
      { x: 0, heartRate: 120, altitude: 400 },
      { x: 100, heartRate: 180, altitude: 600 },
    ]);
    fixture.componentRef.setInput('xField', 'x');
    fixture.componentRef.setInput('yField', 'heartRate');
    fixture.componentRef.setInput('minY', 100);
    fixture.componentRef.setInput('maxY', 200);
    fixture.componentRef.setInput('yField2', 'altitude');
    fixture.componentRef.setInput('color2', 'success');
    fixture.componentRef.setInput('minY2', 400);
    fixture.componentRef.setInput('maxY2', 600);
    fixture.componentRef.setInput('yAxisInterval2', 100);
    fixture.componentRef.setInput('yAxisPipe2', pipe);
    fixture.componentRef.setInput('yAxisPipeArgs2', ['m:']);
    fixture.detectChanges();

    const lines = fixture.nativeElement.querySelectorAll('.line-chart-line');
    expect(lines).toHaveLength(2);
    expect(lines[1].classList.contains('text-success')).toBe(true);
    expect(lines[1].querySelector('polyline').getAttribute('points')).toBe('0,100 100,0');

    const rightLabels = Array.from(
      fixture.nativeElement.querySelectorAll('.line-chart-right.position-relative > span'),
      (label) => (label as HTMLElement).textContent?.trim(),
    );
    expect(rightLabels).toEqual(['m:500']);

    const plot = lines[0].parentElement as HTMLElement;
    vi.spyOn(plot, 'getBoundingClientRect').mockReturnValue({
      bottom: 100,
      height: 100,
      left: 0,
      right: 100,
      top: 0,
      width: 100,
      x: 0,
      y: 0,
      toJSON: () => ({}),
    });
    plot.dispatchEvent(new MouseEvent('mousemove', { bubbles: true, clientX: 50 }));
    fixture.detectChanges();

    const secondCrosshair = plot.querySelector('.border-success-subtle') as HTMLElement;
    expect(secondCrosshair.classList.contains('invisible')).toBe(false);
    expect(secondCrosshair.style.top).toBe('50%');
    const updatedRightLabels = fixture.nativeElement.querySelectorAll(
      '.line-chart-right.position-relative > span',
    );
    expect(updatedRightLabels[updatedRightLabels.length - 1].textContent.trim()).toBe('m:500');
    expect(
      updatedRightLabels[updatedRightLabels.length - 1].classList.contains('text-success'),
    ).toBe(true);
  });

  it('does not render a right y axis without a second y field', () => {
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelectorAll('svg')).toHaveLength(1);
    expect(
      fixture.nativeElement.querySelectorAll('.line-chart-right.position-relative > span'),
    ).toHaveLength(0);
  });

  it('should clamp line points to the chart bounds', () => {
    fixture.componentRef.setInput('records', [
      { x: -10, y: 150 },
      { x: 110, y: -50 },
    ]);
    fixture.componentRef.setInput('xField', 'x');
    fixture.componentRef.setInput('yField', 'y');
    fixture.detectChanges();

    const polyline = fixture.nativeElement.querySelector('polyline');
    expect(polyline.getAttribute('points')).toBe('0,0 100,100');
  });

  it('should retain axis interval, pipe, and pipe argument inputs', () => {
    const pipe = new TestLineChartPipe();
    fixture.componentRef.setInput('minX', 0);
    fixture.componentRef.setInput('maxX', 30);
    fixture.componentRef.setInput('xAxisInterval', 10);
    fixture.componentRef.setInput('xAxisPipe', pipe);
    fixture.componentRef.setInput('xAxisPipeArgs', ['x:']);
    fixture.detectChanges();

    const labels = Array.from(
      fixture.nativeElement.querySelectorAll('.line-chart-bottom > .position-relative > span'),
      (label) => (label as HTMLElement).textContent?.trim(),
    );
    expect(labels).toEqual(['x:10', 'x:20']);
  });

  it('should show an interpolated crosshair at the mouse x position', () => {
    fixture.componentRef.setInput('color', 'success');
    fixture.componentRef.setInput('records', [
      { x: 0, y: 10 },
      { x: 100, y: 20 },
    ]);
    fixture.componentRef.setInput('xField', 'x');
    fixture.componentRef.setInput('yField', 'y');
    fixture.componentRef.setInput('minX', 0);
    fixture.componentRef.setInput('maxX', 100);
    fixture.componentRef.setInput('minY', 10);
    fixture.componentRef.setInput('maxY', 20);
    fixture.detectChanges();

    const plot = fixture.nativeElement.querySelector('svg').parentElement as HTMLElement;
    vi.spyOn(plot, 'getBoundingClientRect').mockReturnValue({
      bottom: 100,
      height: 100,
      left: 10,
      right: 210,
      top: 0,
      width: 200,
      x: 10,
      y: 0,
      toJSON: () => ({}),
    });
    plot.dispatchEvent(new MouseEvent('mousemove', { bubbles: true, clientX: 60 }));
    fixture.detectChanges();

    const horizontal = plot.querySelector('.border-success-subtle') as HTMLElement;
    const vertical = Array.from(plot.children).find(
      (element) => element.classList.contains('border-end') && element.classList.contains('z-n1'),
    ) as HTMLElement;
    expect(horizontal.classList.contains('invisible')).toBe(false);
    expect(vertical.classList.contains('invisible')).toBe(false);
    expect(horizontal.style.top).toBe('75%');
    expect(vertical.style.left).toBe('25%');
    expect(horizontal.classList.contains('border-success-subtle')).toBe(true);
    const leftLabels = fixture.nativeElement.querySelectorAll(
      '.line-chart-left.position-relative > span',
    );
    const bottomLabels = fixture.nativeElement.querySelectorAll(
      '.line-chart-bottom > .position-relative > span',
    );
    expect(leftLabels[leftLabels.length - 1].textContent.trim()).toBe('12.5');
    expect(leftLabels[leftLabels.length - 1].classList.contains('text-success')).toBe(true);
    expect(bottomLabels[bottomLabels.length - 1].textContent.trim()).toBe('25');

    plot.dispatchEvent(new MouseEvent('mouseleave'));
    fixture.detectChanges();
    expect(horizontal.classList.contains('invisible')).toBe(true);
    expect(vertical.classList.contains('invisible')).toBe(true);
    expect(fixture.nativeElement.textContent).not.toContain('12.5');
  });

  it('should use discrete labels and snap the crosshair to the nearest x value', () => {
    const crosshairIndices: Array<number | null> = [];
    component.crosshairRecordIndex.subscribe((index) => crosshairIndices.push(index));
    fixture.componentRef.setInput('records', [
      { index: 0, label: '01/2026', distance: 10 },
      { index: 1, label: '02/2026', distance: 20 },
      { index: 2, label: '03/2026', distance: 15 },
    ]);
    fixture.componentRef.setInput('xField', 'index');
    fixture.componentRef.setInput('xLabelField', 'label');
    fixture.componentRef.setInput('yField', 'distance');
    fixture.componentRef.setInput('minX', 0);
    fixture.componentRef.setInput('maxX', 2);
    fixture.componentRef.setInput('minY', 0);
    fixture.componentRef.setInput('maxY', 20);
    fixture.detectChanges();

    const labels = Array.from(
      fixture.nativeElement.querySelectorAll('.line-chart-bottom > .position-relative > span'),
      (label) => (label as HTMLElement).textContent?.trim(),
    );
    expect(labels).toEqual(['01/2026', '02/2026', '03/2026']);

    const plot = fixture.nativeElement.querySelector('svg').parentElement as HTMLElement;
    vi.spyOn(plot, 'getBoundingClientRect').mockReturnValue({
      bottom: 100,
      height: 100,
      left: 0,
      right: 100,
      top: 0,
      width: 100,
      x: 0,
      y: 0,
      toJSON: () => ({}),
    });
    plot.dispatchEvent(new MouseEvent('mousemove', { bubbles: true, clientX: 62 }));
    fixture.detectChanges();

    const vertical = Array.from(plot.children).find(
      (element) => element.classList.contains('border-end') && element.classList.contains('z-n1'),
    ) as HTMLElement;
    expect(vertical.style.left).toBe('50%');
    expect(fixture.nativeElement.textContent).toContain('02/2026');
    const crosshairLabels = fixture.nativeElement.querySelectorAll(
      '.line-chart-bottom .line-chart-crosshair-label-x',
    );
    expect(crosshairLabels[crosshairLabels.length - 1].textContent.trim()).toBe('02/2026');
    expect(crosshairIndices).toEqual([1]);

    plot.dispatchEvent(new MouseEvent('mouseleave', { bubbles: true }));
    expect(crosshairIndices).toEqual([1, null]);
  });

  it('should not expose bar-only inputs and outputs', () => {
    expect('barWidthField' in component).toBe(false);
    expect('highlightedBarIndex' in component).toBe(false);
    expect('barHover' in component).toBe(false);
    expect('barHoverEnd' in component).toBe(false);
  });
});
