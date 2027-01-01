import { TestBed } from '@angular/core/testing';
import { TasksApi } from '../../../core/services/tasks-api';
import { TaskList } from './task-list';
import { provideRouter, Router } from '@angular/router';
import { of } from 'rxjs';
import type { Mock } from 'vitest';
import { Task } from '../../../core/models/task.model';
import { signal } from '@angular/core';
import { PomodoroTimerService } from '../../pomodoro/pomodoro-timer.service';

describe('TaskList', () => {
  let fauxTasksApi: { list: Mock };
  const timerState = signal<'STANDBY' | 'RUNNING'>('STANDBY');
  const fauxTimer = { state: timerState, startFocusOn: vi.fn(), loadUserSettings: vi.fn() };

  const deuxTaches: Task[] = [
    {
      id: 1,
      title: 'Tache1',
      description: '',
      estimatedMinutes: 0,
      priority: 'HAUTE',
      dueDate: '',
      status: 'ACTIVE',
      completedAt: null,
      createdAt: '',
      updatedAt: '',
      tags: [],
      realMinutes: 0,
      remainingMinutes: 0,
    },

    {
      id: 2,
      title: 'Tache2',
      description: 'sfdfdsfdsfdsf',
      estimatedMinutes: 30,
      priority: 'NORMALE',
      dueDate: '',
      status: 'EN_PAUSE',
      completedAt: null,
      createdAt: '',
      updatedAt: '',
      tags: [],
      realMinutes: 0,
      remainingMinutes: 0,
    },
  ];

  beforeEach(async () => {
    // Étape A : on fabrique le faux.
    fauxTasksApi = { list: vi.fn().mockReturnValue(of([])) };
    timerState.set('STANDBY');
    fauxTimer.startFocusOn.mockClear();

    // Étape B : on dit à Angular d'utiliser ce faux. Le composant n'existe pas encore.
    await TestBed.configureTestingModule({
      imports: [TaskList],
      providers: [
        provideRouter([]),
        { provide: TasksApi, useValue: fauxTasksApi },
        { provide: PomodoroTimerService, useValue: fauxTimer },
      ],
    }).compileComponents();
  });

  it('affiche un message quand il ny a aucune tâche', async () => {
    // Étape C : on crée le composant. Il appelle list() et reçoit [].
    const fixture = TestBed.createComponent(TaskList);
    await fixture.whenStable();

    expect(fixture.nativeElement.querySelector('li').textContent.trim()).toBe(
      'Aucune tâche pour le moment.',
    );
  });

  it('affiche une ligne par tâche', async () => {
    // Étape C1 : AVANT de créer le composant, on change la réponse du faux.
    fauxTasksApi.list.mockReturnValue(of(deuxTaches));

    // Étape C2 : maintenant on crée le composant. Il appelle list().
    const fixture = TestBed.createComponent(TaskList);
    await fixture.whenStable();

    expect(fixture.nativeElement.querySelectorAll('li')).toHaveLength(2);
  });

  it("affiche à l'ouverture les toutes tâches du filtre all", async () => {
    const fixture = TestBed.createComponent(TaskList);
    await fixture.whenStable();

    expect(fauxTasksApi.list).toHaveBeenCalledWith('all');
  });

  it.each([
    { texte: 'Terminées', filtre: 'completed' },
    { texte: 'Importantes', filtre: 'important' },
    { texte: "Aujourd'hui", filtre: 'today' },
    { texte: 'Toutes', filtre: 'all' },
  ])('l\'onglet $texte appelle list("$filtre") et se marque actif', async ({ texte, filtre }) => {
    // 1. On crée le composant : il appelle list('all') au démarrage
    const fixture = TestBed.createComponent(TaskList);
    await fixture.whenStable();

    // Avant le clic : un seul appel, celui du démarrage
    expect(fauxTasksApi.list).toHaveBeenCalledTimes(1);

    // 2. On retrouve tous les boutons, puis celui dont le texte est dans le each
    const boutons: HTMLButtonElement[] = Array.from(
      fixture.nativeElement.querySelectorAll('button'),
    );
    const bouton = boutons.find((b) => b.textContent?.trim() === texte)!;

    // 3. On clique, puis on attend que Angular mette le DOM à jour
    bouton.click();
    await fixture.whenStable();

    // Après le clic : un deuxième appel, et c'est bien celui du bon filtre
    expect(fauxTasksApi.list).toHaveBeenCalledTimes(2);
    expect(fauxTasksApi.list).toHaveBeenLastCalledWith(filtre);

    // 4. On vérifie l'appel au faux service ET l'état du bouton
    expect(fauxTasksApi.list).toHaveBeenCalledWith(filtre);
    expect(bouton.getAttribute('aria-pressed')).toBe('true');
  });

  it("n'affiche les tâches terminées que sur l'onglet Terminées", async () => {
    // 1. Le faux répond selon le filtre demandé
    fauxTasksApi.list.mockImplementation((filtre: string) =>
      of(
        filtre === 'completed'
          ? [
              {
                id: 3,
                title: 'Tache3',
                description: '',
                estimatedMinutes: 0,
                priority: 'HAUTE',
                dueDate: '',
                status: 'TERMINEE',
                completedAt: '2026-12-09',
                createdAt: '',
                updatedAt: '',
                tags: [],
                realMinutes: 0,
                remainingMinutes: 0,
              },
            ]
          : deuxTaches,
      ),
    );

    // 2. Au démarrage : filtre 'all'
    const fixture = TestBed.createComponent(TaskList);
    await fixture.whenStable();
    expect(fixture.nativeElement.textContent).not.toContain('Tache3');
    expect(fixture.nativeElement.querySelectorAll('li')).toHaveLength(2);

    // 3. On clique "Terminées" : filtre 'completed'
    const boutons: HTMLButtonElement[] = Array.from(
      fixture.nativeElement.querySelectorAll('button'),
    );
    boutons.find((b) => b.textContent?.trim() === 'Terminées')!.click();
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain('Tache3');
    expect(fixture.nativeElement.querySelectorAll('li')).toHaveLength(1);
  });

  it('launch a session and switch to pomodoros page', async () => {
    fauxTasksApi.list.mockReturnValue(of(deuxTaches));
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    const fixture = TestBed.createComponent(TaskList);
    await fixture.whenStable();

    const boutons: HTMLButtonElement[] = Array.from(
      fixture.nativeElement.querySelectorAll('button'),
    );
    boutons.find((b) => b.textContent?.trim() === 'Lancer un Pomodoro')!.click();

    expect(fauxTimer.startFocusOn).toHaveBeenCalledWith(1);
    expect(navigate).toHaveBeenCalledWith(['/pomodoro']);
  });

  it('disable button when pomodoro is running', async () => {
    fauxTasksApi.list.mockReturnValue(of(deuxTaches));
    timerState.set('RUNNING');
    const fixture = TestBed.createComponent(TaskList);
    await fixture.whenStable();

    const boutons: HTMLButtonElement[] = Array.from(
      fixture.nativeElement.querySelectorAll('button'),
    );
    const bouton = boutons.find((b) => b.textContent?.trim() === 'Lancer un Pomodoro')!;
    expect(bouton.disabled).toBe(true);
  });
});
