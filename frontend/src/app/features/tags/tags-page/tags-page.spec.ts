import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TagsPage } from './tags-page';
import { Mock } from 'vitest';
import { of } from 'rxjs';
import { TagsApi } from '../../../core/services/tags-api';
import { provideRouter } from '@angular/router';

describe('TagsPage', () => {
  let component: TagsPage;
  let fauxTagsApi: { list: Mock };
  let fixture: ComponentFixture<TagsPage>;

  beforeEach(async () => {
    fauxTagsApi = {
      list: vi.fn().mockReturnValue(
        of([
          { id: 1, name: 'Atelier', isProtected: false },
          { id: 2, name: 'Enfants', isProtected: false },
        ]),
      ),
    };

    await TestBed.configureTestingModule({
      imports: [TagsPage],
      providers: [provideRouter([]), { provide: TagsApi, useValue: fauxTagsApi }],
    }).compileComponents();

    fixture = TestBed.createComponent(TagsPage);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('affiche les étiquettes reçues', async () => {
    expect(fixture.nativeElement.textContent).toContain('Atelier');
  });
});
