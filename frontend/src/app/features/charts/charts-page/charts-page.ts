import { Component } from '@angular/core';
import { TagDonut } from '../tag-donut/tag-donut';
import { WeeklyFocusChart } from '../weekly-focus-chart/weekly-focus-chart';

@Component({
  imports: [TagDonut, WeeklyFocusChart],
  selector: 'app-charts-page',
  styleUrl: './charts-page.scss',
  templateUrl: './charts-page.html',
})
export class ChartsPage {}
