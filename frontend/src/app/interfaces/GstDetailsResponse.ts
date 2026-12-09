
export interface GstApiResponse {
  success: boolean;
  gstin: string;
  data: {
    gstin: string;
    legal_name: string;
    trade_name: string;
    status: string;
    registration_date: string;
    address: string;
    city: string;
    pincode: string;
    business_constitution: string | null;
    address_details?: {
      state?: string;
      city?: string;
      pincode?: string;
    };
  };
}
