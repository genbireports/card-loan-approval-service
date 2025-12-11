package com.approval.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Applicant {
    private String fullName;
    private CardTier requestedCardTier;
    private Double requestedCreditLimit;
    private Double grossMonthlyIncome;
    private Double totalMonthlyDebtPayments;
    private Integer creditScore;
    private Double internalBankingRelationshipScore; // simplistic proxy

    private BureauHistory bureauHistory;

    // Referral triggers
    private Boolean conflictingData;
    private Boolean addressMismatch;
    private Boolean thinFile;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public CardTier getRequestedCardTier() { return requestedCardTier; }
    public void setRequestedCardTier(CardTier requestedCardTier) { this.requestedCardTier = requestedCardTier; }

    public Double getRequestedCreditLimit() { return requestedCreditLimit; }
    public void setRequestedCreditLimit(Double requestedCreditLimit) { this.requestedCreditLimit = requestedCreditLimit; }

    public Double getGrossMonthlyIncome() { return grossMonthlyIncome; }
    public void setGrossMonthlyIncome(Double grossMonthlyIncome) { this.grossMonthlyIncome = grossMonthlyIncome; }

    public Double getTotalMonthlyDebtPayments() { return totalMonthlyDebtPayments; }
    public void setTotalMonthlyDebtPayments(Double totalMonthlyDebtPayments) { this.totalMonthlyDebtPayments = totalMonthlyDebtPayments; }

    public Integer getCreditScore() { return creditScore; }
    public void setCreditScore(Integer creditScore) { this.creditScore = creditScore; }

    public Double getInternalBankingRelationshipScore() { return internalBankingRelationshipScore; }
    public void setInternalBankingRelationshipScore(Double internalBankingRelationshipScore) { this.internalBankingRelationshipScore = internalBankingRelationshipScore; }

    public BureauHistory getBureauHistory() { return bureauHistory; }
    public void setBureauHistory(BureauHistory bureauHistory) { this.bureauHistory = bureauHistory; }

    public Boolean getConflictingData() { return conflictingData != null && conflictingData; }
    public void setConflictingData(Boolean conflictingData) { this.conflictingData = conflictingData; }

    public Boolean getAddressMismatch() { return addressMismatch != null && addressMismatch; }
    public void setAddressMismatch(Boolean addressMismatch) { this.addressMismatch = addressMismatch; }

    public Boolean getThinFile() { return thinFile != null && thinFile; }
    public void setThinFile(Boolean thinFile) { this.thinFile = thinFile; }

    public double computeDTI() {
        double income = grossMonthlyIncome != null ? grossMonthlyIncome : 0.0;
        double debts = totalMonthlyDebtPayments != null ? totalMonthlyDebtPayments : 0.0;
        if (income <= 0) return 1.0; // worst-case
        return debts / income;
    }
}

