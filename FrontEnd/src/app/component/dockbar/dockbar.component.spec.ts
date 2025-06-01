import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DockbarComponent } from './dockbar.component';

describe('DockbarComponent', () => {
  let component: DockbarComponent;
  let fixture: ComponentFixture<DockbarComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DockbarComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(DockbarComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
