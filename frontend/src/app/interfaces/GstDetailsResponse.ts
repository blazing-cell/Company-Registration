
export interface GstApiResponse {
  success: boolean;
  data: {
    gstin: string;
    legal_name: string;
    trade_name: string;
    status: string;
    registration_date: string;
    address: string;
    state: string;
    district: string;
    pincode: string;
    pan: string;
    taxpayer_type: string;
    constitution: string;
  };
}
