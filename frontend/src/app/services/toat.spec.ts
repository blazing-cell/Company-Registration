import { TestBed } from '@angular/core/testing';
import { Toast as Toat } from '../shared/toast/toast';
describe('Toat', () => {
  let service: Toat;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(Toat);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
