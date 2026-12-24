import { ComponentFixture, TestBed } from '@angular/core/testing';
import { LoadState } from './load-state';

describe('LoadState', () => {
  let component: LoadState;
  let fixture: ComponentFixture<LoadState>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LoadState],
    }).compileComponents();

    fixture = TestBed.createComponent(LoadState);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
