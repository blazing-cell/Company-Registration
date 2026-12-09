
import { ChangeDetectorRef, Component, inject, OnInit, ViewChild } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { LocationService } from '../../services/location';
import { Sidebar } from '../sidebar/sidebar';
import { CompaniesService } from '../../services/companies';
import { ToastService } from '../../services/toat';
import { Company } from '../../interfaces/company';
import { CompanyRequestService } from '../../services/company-request';

@Component({
  selector: 'app-company-add',
  standalone: true,
  imports: [FormsModule,  CommonModule],
  templateUrl: './company-add.html',
  styleUrl: './company-add.scss'
})
export class CompanyAdd implements OnInit {

  @ViewChild('companyForm') companyForm!: NgForm;

  private router = inject(Router);
  private companiesService = inject(CompaniesService);
  private toast = inject(ToastService);
  private companyRequestService=inject(CompanyRequestService)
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

  // Read and normalize the logged-in user's role.
const storedRoles = localStorage.getItem('roles');

let roles: string[] = [];

try {
  roles = storedRoles
    ? JSON.parse(storedRoles)
    : [];
} catch {
  roles = [];
}

// Support either a single role or a roles array.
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

  // ADMIN creates directly; USER submits an approval request.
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
        (typeof error.error === 'string'
          ? error.error
          : null) ||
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

        this.toast.show(
          'Failed to load countries.',
          'error'
        );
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

        this.toast.show(
          'Failed to load states.',
          'error'
        );
      }
    });
  }

  // Load cities for the selected country and state.
  loadCities(
    countryIso2: string,
    stateIso2: string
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
        this.cdr.detectChanges();
      },
      error: () => {
        this.loadingCities = false;

        this.toast.show(
          'Failed to load cities.',
          'error'
        );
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

    this.loadCities(
      this.selectedCountryIso2,
      stateIso2
    );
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
    this.toast.show('Please enter a valid GSTIN format.', 'error');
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
        return;
      }

      const data = response.data;
const constitution = (
  data.business_constitution || data.legal_name || ''
).toLowerCase();

if (constitution.includes('private limited')) {
  this.company.type = 'Pvt Ltd';
} else if (constitution.includes('llp')) {
  this.company.type = 'LLP';
} else if (constitution.includes('partnership')) {
  this.company.type = 'Partnership';
} else if (constitution.includes('proprietorship')) {
  this.company.type = 'Proprietorship';
}
      // Populate company and tax information.
      this.company.name =
        data.trade_name || data.legal_name || '';

      this.company.legalName = data.legal_name || '';
      this.company.tradeName = data.trade_name || '';
      this.company.pan = gstin.substring(2, 12);
      this.company.registrationDate =
        data.registration_date || '';

      this.company.address = data.address || '';
      this.company.pincode =
        data.pincode || data.address_details?.pincode || '';

      if (data.status) {
        this.company.status =
          data.status.toUpperCase() === 'ACTIVE'
            ? 'ACTIVE'
            : 'INACTIVE';
      }

      // Read location details from the GST response.
      const gstState = data.address_details?.state || '';
      const gstCity =
        data.city || data.address_details?.city || '';

      // Match India against the country dropdown options.
      const india = this.countries.find(
        country => country.iso2 === 'IN'
      );

      if (!india) {
        this.company.country = 'India';
        this.toast.show(
          'GSTIN verified, but the country list is not ready. Please retry.',
          'error'
        );
        this.cdr.detectChanges();
        return;
      }

      this.selectedCountryIso2 = india.iso2;
      this.company.country = india.name;

      // Load states first, without using loadStates(),
      // because loadStates() clears the location fields.
      this.loadingStates = true;

      this.locationService.getStates(india.iso2).subscribe({
        next: (states) => {
          this.states = states;
          this.loadingStates = false;

          const matchingState = this.states.find(
            state =>
              state.name?.trim().toLowerCase() ===
              gstState.trim().toLowerCase()
          );

          if (!matchingState) {
            this.selectedStateIso2 = '';
            this.company.state = gstState;
            this.selectedCityName = '';
            this.company.city = gstCity;

            this.toast.show(
              'GSTIN verified, but its state was not found in the dropdown.',
              'error'
            );
            this.cdr.detectChanges();
            return;
          }

          this.selectedStateIso2 = matchingState.iso2;
          this.company.state = matchingState.name;

          // Load cities only after the state has been matched.
          this.loadingCities = true;
          this.cities = [];
          this.selectedCityName = '';
          this.company.city = '';

          this.locationService.getCities(
            india.iso2,
            matchingState.iso2
          ).subscribe({
            next: (cities) => {
              this.cities = cities;
              this.loadingCities = false;

              const matchingCity = this.cities.find(
                city =>
                  city.name?.trim().toLowerCase() ===
                  gstCity.trim().toLowerCase()
              );

              if (matchingCity) {
                this.selectedCityName = matchingCity.name;
                this.company.city = matchingCity.name;
              } else {
                this.selectedCityName = '';
                this.company.city = '';

                this.toast.show(
                  `GSTIN verified, but "${gstCity}" was not found in the city dropdown. Please select it manually.`,
                  'error'
                );
              }

              this.gstinVerified = true;
              this.cdr.detectChanges();

              if (matchingCity) {
                this.toast.show(
                  'GSTIN verified. Company details populated.',
                  'success'
                );
              }
            },
            error: () => {
              this.loadingCities = false;
              this.gstinVerified = true;
              this.cdr.detectChanges();

              this.toast.show(
                'GSTIN verified, but cities could not be loaded. Please select the city manually.',
                'error'
              );
            }
          });
        },
        error: () => {
          this.loadingStates = false;
          this.gstinVerified = true;
          this.cdr.detectChanges();

          this.toast.show(
            'GSTIN verified, but states could not be loaded. Please select the state and city manually.',
            'error'
          );
        }
      });

      this.cdr.detectChanges();
    },
    error: (error) => {
      this.verifyingGstin = false;
      this.gstinVerified = false;

      this.toast.show(
        error?.error?.message || 'Unable to verify GSTIN.',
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
