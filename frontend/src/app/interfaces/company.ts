
export interface Company {
  id: number;
  name: string;
  legalName?: string;
  tradeName?: string;
  gstin: string;
  pan?: string;
  email?: string;
  phone?: string;
  address?: string;
  city?: string;
  state: string;
  country?: string;
  pincode?: string;
  website?: string;
  type: string;
  registrationDate: string;
  status: 'ACTIVE' | 'INACTIVE';
  createdAt?: string;
  updatedAt?: string;

  owner?: {
    id: number;
    name: string;
    email: string;
  } | null;
}
