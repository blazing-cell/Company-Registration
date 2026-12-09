import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CompanyRequests } from './company-requests';

describe('CompanyRequests', () => {
  let component: CompanyRequests;
  let fixture: ComponentFixture<CompanyRequests>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CompanyRequests],
    }).compileComponents();

    fixture = TestBed.createComponent(CompanyRequests);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
