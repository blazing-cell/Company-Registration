
export interface CompanyAuditLog {
  id: number;
  companyId: number;
  action: string;
  actorUserId: number;
  requestedByUserId: number | null;
  requestId: number | null;
  changedAt: string;
  changes: string;
}

export interface CompanyAuditHistoryPage {
  content: CompanyAuditLog[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
}
