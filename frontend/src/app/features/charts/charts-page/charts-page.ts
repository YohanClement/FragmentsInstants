import { Component } from '@angular/core';
import { TagDonut } from '../tag-donut/tag-donut';
import { WeeklyFocusChart } from '../weekly-focus-chart/weekly-focus-chart';
import { MoodFatigueTrendChart } from '../mood-fatigue-trend-chart/mood-fatigue-trend-chart';

@Component({
  imports: [TagDonut, WeeklyFocusChart, MoodFatigueTrendChart],
  selector: 'app-charts-page',
  styleUrl: './charts-page.scss',
  templateUrl: './charts-page.html',
})
export class ChartsPage {}
