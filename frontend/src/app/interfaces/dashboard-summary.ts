import { CompanySummary } from "./company-summary";
export interface DashboardSummary {
  totalCompanies: number;
  activeCompanies: number;
  inactiveCompanies: number;
  recentCompanies: CompanySummary[];
}