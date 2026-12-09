
import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { CompanyRequestService } from './company-request';

describe('CompanyRequestService', () => {
  let service: CompanyRequestService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient()
      ]
    });

    service = TestBed.inject(CompanyRequestService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
