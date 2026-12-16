
import {
  ChangeDetectorRef,
  Component,
  inject,
  OnInit,
  ViewChild
} from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { LocationService } from '../../services/location';
import { CompaniesService } from '../../services/companies';
import { ToastService } from '../../services/toat';
import { Company } from '../../interfaces/company';
import { CompanyRequestService } from '../../services/company-request';

@Component({
  selector: 'app-company-add',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './company-add.html',
  styleUrl: './company-add.scss'
})
export class CompanyAdd implements OnInit {

  @ViewChild('companyForm') companyForm!: NgForm;

  private router = inject(Router);
  private companiesService = inject(CompaniesService);
  private toast = inject(ToastService);
  private companyRequestService = inject(CompanyRequestService);
  private cdr = inject(ChangeDetectorRef);
  private locationService = inject(LocationService);

  company: Partial<Company> = {
    name: '',
    legalName: '',
    tradeName: '',
    gstin: '',
    pan: '',
    email: '',
    phone: '',
    website: '',
    address: '',
    city: '',
    state: '',
    country: 'India',
    pincode: '',
    type: '',
    registrationDate: '',
    status: 'ACTIVE'
  };

  saving = false;
  verifyingGstin = false;
  gstinVerified = false;

  selectedCountryIso2 = 'IN';
  selectedStateIso2 = '';
  selectedCityName = '';

  countries: any[] = [];
  states: any[] = [];
  cities: any[] = [];

  loadingCountries = false;
  loadingStates = false;
  loadingCities = false;

  ngOnInit(): void {
    this.loadCountries();
  }

  // Register the company after validating all form fields.
  saveCompany(): void {
    if (this.saving) {
      return;
    }

    if (this.companyForm.invalid) {
      this.companyForm.control.markAllAsTouched();
      this.toast.show(
        'Please correct the highlighted fields.',
        'error'
      );
      return;
    }

    if (this.company.gstin?.trim() && !this.gstinVerified) {
      this.toast.show(
        'Please verify the GSTIN before registering.',
        'error'
      );
      return;
    }

    const storedRoles = localStorage.getItem('roles');
    let roles: string[] = [];

    try {
      roles = storedRoles ? JSON.parse(storedRoles) : [];
    } catch {
      roles = [];
    }

    const role = (
      localStorage.getItem('role') ||
      roles[0] ||
      ''
    ).replace(/^ROLE_/i, '').toUpperCase();

    if (role !== 'ADMIN' && role !== 'USER') {
      this.toast.show(
        'Unable to identify your role. Please sign in again.',
        'error'
      );
      return;
    }

    this.saving = true;

    const request$ = role === 'ADMIN'
      ? this.companiesService.addCompany(this.company)
      : this.companyRequestService.submitCompanyRequest(this.company);

    request$.subscribe({
      next: () => {
        this.saving = false;

        if (role === 'ADMIN') {
          this.toast.show(
            'Company registered successfully.',
            'success'
          );
          this.router.navigate(['/companies']);
        } else {
          this.toast.show(
            'Company registration request submitted successfully. Awaiting admin approval.',
            'success'
          );
          this.router.navigate(['/user/my-requests']);
        }
      },

      error: (error: HttpErrorResponse) => {
        this.saving = false;

        const message =
          error.error?.message ||
          error.error?.detail ||
          (typeof error.error === 'string' ? error.error : null) ||
          (error.status === 403
            ? 'You do not have permission to perform this action.'
            : 'Failed to submit. Please try again.');

        this.toast.show(message, 'error');
      }
    });
  }

  // Load available countries.
  loadCountries(): void {
    this.loadingCountries = true;

    this.locationService.getCountries().subscribe({
      next: (data) => {
        this.countries = data;

        const india = this.countries.find(
          country => country.iso2 === 'IN'
        );

        if (india) {
          this.selectedCountryIso2 = india.iso2;
          this.company.country = india.name;
          this.loadStates(india.iso2);
        }

        this.loadingCountries = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.loadingCountries = false;
        this.toast.show('Failed to load countries.', 'error');
        this.cdr.detectChanges();
      }
    });
  }

  // Load states for the selected country.
  loadStates(countryIso2: string): void {
    this.states = [];
    this.selectedStateIso2 = '';
    this.company.state = '';

    this.cities = [];
    this.selectedCityName = '';
    this.company.city = '';

    if (!countryIso2) {
      return;
    }

    this.loadingStates = true;

    this.locationService.getStates(countryIso2).subscribe({
      next: (data) => {
        this.states = data;
        this.loadingStates = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.loadingStates = false;
        this.toast.show('Failed to load states.', 'error');
        this.cdr.detectChanges();
      }
    });
  }

  // Load cities for the selected country and state.
 
loadCities(
  countryIso2: string,
  stateIso2: string,
  cityToSelect: string = ''
): void {
  this.cities = [];
  this.selectedCityName = '';
  this.company.city = '';

  if (!countryIso2 || !stateIso2) {
    return;
  }

  this.loadingCities = true;

  this.locationService.getCities(
    countryIso2,
    stateIso2
  ).subscribe({
    next: (data) => {
      this.cities = data;
      this.loadingCities = false;

      if (cityToSelect) {
        const normalize = (value: string): string =>
          value
            .trim()
            .toLowerCase()
            .replace(/\b(urban|rural)\b/g, '')
            .replace(/[^a-z0-9]/g, '');

        const matchingCity = this.cities.find(
          city =>
            normalize(city.name || '') === normalize(cityToSelect)
        );

        if (matchingCity) {
          this.selectedCityName = matchingCity.name;
          this.company.city = matchingCity.name;
        }
      }

      this.cdr.detectChanges();
    },
    error: () => {
      this.loadingCities = false;
      this.toast.show('Failed to load cities.', 'error');
      this.cdr.detectChanges();
    }
  });
}


  // Handle country selection.
  onCountryChange(countryIso2: string): void {
    this.selectedCountryIso2 = countryIso2;

    const selectedCountry = this.countries.find(
      country => country.iso2 === countryIso2
    );

    this.company.country = selectedCountry?.name || '';
    this.loadStates(countryIso2);
  }

  // Handle state selection.
  onStateChange(stateIso2: string): void {
    this.selectedStateIso2 = stateIso2;

    const selectedState = this.states.find(
      state => state.iso2 === stateIso2
    );

    this.company.state = selectedState?.name || '';

    this.loadCities(this.selectedCountryIso2, stateIso2);
  }

  // Normalize location names for matching.
  private normalizeLocation(value: string): string {
    return value
      .trim()
      .toLowerCase()
      .replace(/\b(urban|rural)\b/g, '')
      .replace(/[^a-z0-9]/g, '');
  }

  // Verify GSTIN and populate the company details.
  verifyGstin(): void {
    const gstin = this.company.gstin?.trim().toUpperCase();

    if (!gstin) {
      this.toast.show('Please enter a GSTIN.', 'error');
      return;
    }

    const gstinPattern =
      /^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$/;

    if (!gstinPattern.test(gstin)) {
      this.gstinVerified = false;
      this.toast.show(
        'Please enter a valid GSTIN format.',
        'error'
      );
      return;
    }

    this.company.gstin = gstin;
    this.verifyingGstin = true;
    this.gstinVerified = false;

    this.companiesService.verifyGstin(gstin).subscribe({
      next: (response) => {
        this.verifyingGstin = false;

        if (!response?.success || !response?.data) {
          this.toast.show('GSTIN verification failed.', 'error');
          this.cdr.detectChanges();
          return;
        }

        const data = response.data;

        // GSTVerify returns constitution, not business_constitution.
        const constitution = (
          data.constitution ||
          data.legal_name ||
          ''
        ).toLowerCase();

        if (constitution.includes('private limited')) {
          this.company.type = 'Pvt Ltd';
        } else if (constitution.includes('public limited')) {
          this.company.type = '';
        } else if (constitution.includes('llp')) {
          this.company.type = 'LLP';
        } else if (constitution.includes('partnership')) {
          this.company.type = 'Partnership';
        } else if (constitution.includes('proprietorship')) {
          this.company.type = 'Proprietorship';
        }

        // Populate company and tax information.
        this.company.name = data.trade_name || data.legal_name || '';
        this.company.legalName = data.legal_name || '';
        this.company.tradeName = data.trade_name || '';
        this.company.pan = data.pan || gstin.substring(2, 12);
        const registrationDate = data.registration_date || '';

if (registrationDate) {
  const parts = registrationDate.split('/');

  this.company.registrationDate =
    parts.length === 3
      ? `${parts[2]}-${parts[1]}-${parts[0]}`
      : registrationDate;
} else {
  this.company.registrationDate = '';
}
        this.company.address = data.address || '';
        this.company.pincode = data.pincode || '';

        if (data.status) {
          this.company.status =
            data.status.toUpperCase() === 'ACTIVE'
              ? 'ACTIVE'
              : 'INACTIVE';
        }

        // Actual GSTVerify response fields:
        // state = "Karnataka"
        // district = "Bengaluru Urban"
        const gstState = (data.state || '').trim();
    const gstCity = (data.district || '').trim();
        const india = this.countries.find(
          country => country.iso2 === 'IN'
        );

        if (!india) {
          this.company.country = 'India';
          this.gstinVerified = true;
          this.cdr.detectChanges();

          this.toast.show(
            'GSTIN verified, but country options are not loaded. Please select the location manually.',
            'error'
          );
          return;
        }

        this.selectedCountryIso2 = india.iso2;
        this.company.country = india.name;

        // Reset old location values before loading new options.
        this.loadingStates = true;
        this.states = [];
        this.cities = [];
        this.selectedStateIso2 = '';
        this.selectedCityName = '';
        this.company.state = '';
        this.company.city = '';

        this.locationService.getStates(india.iso2).subscribe({
          next: (states) => {
            this.states = states;
            this.loadingStates = false;

            const normalizedState = this.normalizeLocation(gstState);

            const matchingState = states.find(
              state =>
                this.normalizeLocation(state.name || '') ===
                normalizedState
            );

            if (!matchingState) {
              this.gstinVerified = true;
              this.cdr.detectChanges();

              this.toast.show(
                `GSTIN verified, but state "${gstState}" was not found in the dropdown. Please select it manually.`,
                'error'
              );
              return;
            }

            this.selectedStateIso2 = matchingState.iso2;
            this.company.state = matchingState.name;

            // Load cities after matching the state.
            this.loadingCities = true;
            this.cities = [];

            this.locationService.getCities(
              india.iso2,
              matchingState.iso2
            ).subscribe({
              next: (cities) => {
                this.cities = cities;
                this.loadingCities = false;

                const normalizedCity =
                  this.normalizeLocation(gstCity);

                const matchingCity =
                  cities.find(
                    city =>
                      (city.name || '').trim().toLowerCase() ===
                      gstCity.toLowerCase()
                  ) ||
                  cities.find(
                    city =>
                      this.normalizeLocation(city.name || '') ===
                      normalizedCity
                  );

                if (matchingCity) {
                  this.selectedCityName = matchingCity.name;
                  this.company.city = matchingCity.name;
                } else {
                  this.selectedCityName = '';
                  this.company.city = '';
                }

                this.gstinVerified = true;
                this.cdr.detectChanges();

                if (matchingCity) {
                  this.toast.show(
                    'GSTIN verified. Company details populated.',
                    'success'
                  );
                } else {
                  this.toast.show(
                    `GSTIN verified, but "${gstCity || 'city'}" was not found in the city dropdown. Please select the city manually.`,
                    'error'
                  );
                }
              },
              error: () => {
                this.loadingCities = false;
                this.gstinVerified = true;
                this.cdr.detectChanges();

                this.toast.show(
                  'GSTIN verified, but city options could not be loaded. Please select the city manually.',
                  'error'
                );
              }
            });

            this.cdr.detectChanges();
          },
          error: () => {
            this.loadingStates = false;
            this.gstinVerified = true;
            this.cdr.detectChanges();

            this.toast.show(
              'GSTIN verified, but state options could not be loaded. Please select the state and city manually.',
              'error'
            );
          }
        });

        this.cdr.detectChanges();
      },

      error: (error: HttpErrorResponse) => {
        this.verifyingGstin = false;
        this.gstinVerified = false;

        this.toast.show(
          error.error?.message || 'Unable to verify GSTIN.',
          'error'
        );

        this.cdr.detectChanges();
      }
    });
  }

  // Return to the companies page.
  goBack(): void {
    this.router.navigate(['/companies']);
  }
}
