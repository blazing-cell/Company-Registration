import { TestBed } from '@angular/core/testing';
import { PasswordSetup } from './password-setup';

describe('PasswordSetup', () => {
  let service: PasswordSetup;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(PasswordSetup);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
