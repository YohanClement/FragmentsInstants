import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { AppShell } from './app-shell';
import { Component } from '@angular/core';

@Component({ template: '' })
class EmptyPage {}

describe('AppShell', () => {
  let component: AppShell;
  let fixture: ComponentFixture<AppShell>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AppShell],
      providers: [provideRouter([{ path: '**', component: EmptyPage }])],
    }).compileComponents();

    fixture = TestBed.createComponent(AppShell);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should list the pages in the expected order', () => {
    const page: HTMLElement = fixture.nativeElement;
    const names = Array.from(page.querySelectorAll('nav a')).map((a) => a.textContent?.trim());
    expect(names).toEqual([
      'Accueil',
      'Tâches',
      'Pomodoro',
      'Statistiques',
      'Étiquettes',
      'Humeurs',
      'Bilan Hebdo',
      'Paramètres',
    ]);
  });

  it('should mark the link of the open page', async () => {
    await TestBed.inject(Router).navigateByUrl('/tags');
    await fixture.whenStable();

    const page: HTMLElement = fixture.nativeElement;
    const active = page.querySelectorAll('nav a[aria-current="page"]');
    expect(active.length).toBe(1);
    expect(active[0].textContent).toContain('Étiquettes');
  });
});
