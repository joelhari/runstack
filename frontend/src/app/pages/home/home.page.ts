import { Component } from '@angular/core';
import { Header } from '../../components/header/header';
import { Calendar } from '../../components/calendar/calendar';
import { SummaryChart } from '../../components/summary-chart/summary-chart';

@Component({
  imports: [Header, Calendar, SummaryChart],
  selector: 'app-home',
  styleUrl: './home.page.scss',
  templateUrl: './home.page.html',
})
export class HomePage {}
