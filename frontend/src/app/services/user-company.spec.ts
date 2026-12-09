
import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';

import { UserCompanyService } from './user-company';

describe('UserCompanyService', () => {
  let service: UserCompanyService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });

    service = TestBed.inject(UserCompanyService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
