import { Component } from '@angular/core';
import { Header } from '../../components/header/header';

@Component({
  imports: [Header],
  selector: 'app-home',
  styleUrl: './home.page.scss',
  templateUrl: './home.page.html',
})
export class HomePage {}
