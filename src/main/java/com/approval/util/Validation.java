package com.approval.util;

import com.approval.model.Applicant;
import com.approval.exceptions.UnderwritingException;

public class Validation {
    public static void validateApplicant(Applicant a) {
        if (a.getFullName() == null || a.getFullName().isBlank()) {
            throw new UnderwritingException("Applicant name is required.");
        }
        if (a.getRequestedCardTier() == null) {
            throw new UnderwritingException("Requested card tier is required.");
        }
        if (a.getGrossMonthlyIncome() == null || a.getGrossMonthlyIncome() <= 0) {
            throw new UnderwritingException("Gross monthly income must be positive.");
        }
        if (a.getTotalMonthlyDebtPayments() == null || a.getTotalMonthlyDebtPayments() < 0) {
            throw new UnderwritingException("Total monthly debt payments must be non-negative.");
        }
        if (a.getCreditScore() == null || a.getCreditScore() < 0) {
            throw new UnderwritingException("Credit score must be non-negative.");
        }
    }
}

