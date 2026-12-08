package com.company.company_management.service;

import com.company.company_management.dto.GstApiResponse;



public interface GstProvider {
	GstApiResponse fetchDetails(String gstin);
}