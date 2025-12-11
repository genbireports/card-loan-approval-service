package com.approval.engine;

import com.approval.model.Applicant;
import com.approval.model.CardTier;
import com.approval.model.CreditLimitResult;

public class CreditLimitCalculator {

    private final RiskModel model;

    public CreditLimitCalculator(RiskModel model) {
        this.model = model;
    }

    // Credit Limit = (Verified Income × Risk Factor) − Existing Minimum Payments
    public CreditLimitResult assignLimit(Applicant a) {
        double income = a.getGrossMonthlyIncome() != null ? a.getGrossMonthlyIncome() : 0.0;
        double existingMinPayments = a.getTotalMonthlyDebtPayments() != null ? a.getTotalMonthlyDebtPayments() : 0.0;

        int score = a.getCreditScore() != null ? a.getCreditScore() : 0;
        double riskFactor = model.multiplierForScore(score);

        double rawLimit = (income * riskFactor) - existingMinPayments;
        if (rawLimit < 0) rawLimit = 0.0;

        CardTier tier = a.getRequestedCardTier();
        double mcpl = model.mcplForTier(tier);

        double assigned = Math.max(rawLimit, mcpl);
        return new CreditLimitResult(assigned, mcpl);
    }
}

