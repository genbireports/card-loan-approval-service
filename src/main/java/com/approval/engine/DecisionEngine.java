package com.approval.engine;

import com.approval.model.*;

public class DecisionEngine {

    private final RiskModel model;

    public DecisionEngine(RiskModel model) {
        this.model = model;
    }

    public DecisionResult evaluate(Applicant a) {
        double dti = a.computeDTI();
        int score = a.getCreditScore() != null ? a.getCreditScore() : 0;
        CardTier tier = a.getRequestedCardTier();

        // Automatic Decline rules
        AdverseActionNotice aan = new AdverseActionNotice();
        if (score < model.minScoreAbsolute()) {
            aan.add(AdverseActionCode.LOW_CREDIT_SCORE);
        }
        if (dti > model.maxDtiAbsolute()) {
            aan.add(AdverseActionCode.HIGH_DTI);
        }
        if (a.getBureauHistory() != null) {
            Integer bkYears = a.getBureauHistory().getBankruptcyFiledYearsAgo();
            Integer defMonths = a.getBureauHistory().getRecentDefaultsMonthsAgo();
            if (bkYears != null && bkYears <= model.bankruptcyLookbackYears()) {
                aan.add(AdverseActionCode.BANKRUPTCY_HISTORY);
            }
            if (defMonths != null && defMonths <= model.recentDefaultLookbackMonths()) {
                aan.add(AdverseActionCode.RECENT_DEFAULT);
            }
        }
        if (!aan.isEmpty()) {
            return DecisionResult.decline(aan);
        }

        // Manual Review triggers
        boolean refer = false;
        if (Boolean.TRUE.equals(a.getConflictingData()) || Boolean.TRUE.equals(a.getAddressMismatch())) {
            refer = true;
        }
        if (Boolean.TRUE.equals(a.getThinFile())) {
            BureauHistory h = a.getBureauHistory();
            int openAccounts = h != null && h.getOpenAccounts() != null ? h.getOpenAccounts() : 0;
            if (openAccounts <= model.thinFileAccountsMax()) {
                refer = true;
            }
        }
        // Requested limit unusually high relative to computed formula -> referral
        double computedLimit = estimateFormulaLimit(a);
        if (a.getRequestedCreditLimit() != null && computedLimit > 0 &&
                a.getRequestedCreditLimit() > computedLimit * model.highRequestedLimitMultiplier()) {
            refer = true;
        }
        if (refer) return DecisionResult.refer();

        // Automatic Approval rules
        boolean meetsScoreTier = score >= model.minScoreForTier(tier);
        boolean meetsDtiTier = dti <= model.maxDtiForTier(tier);
        boolean hasNoSignificantNegatives = hasNoSignificantNegativeItems(a);

        if (meetsScoreTier && meetsDtiTier && hasNoSignificantNegatives) {
            return DecisionResult.approve();
        }

        // Otherwise, manual review for borderline cases
        return DecisionResult.refer();
    }

    private boolean hasNoSignificantNegativeItems(Applicant a) {
        BureauHistory h = a.getBureauHistory();
        if (h == null) return true;
        boolean recentDefaults = h.getRecentDefaultsMonthsAgo() != null &&
                h.getRecentDefaultsMonthsAgo() <= model.recentDefaultLookbackMonths();
        boolean recentBk = h.getBankruptcyFiledYearsAgo() != null &&
                h.getBankruptcyFiledYearsAgo() <= model.bankruptcyLookbackYears();
        return !(recentDefaults || recentBk);
    }

    private double estimateFormulaLimit(Applicant a) {
        double income = a.getGrossMonthlyIncome() != null ? a.getGrossMonthlyIncome() : 0.0;
        double existingMinPayments = a.getTotalMonthlyDebtPayments() != null ? a.getTotalMonthlyDebtPayments() : 0.0;
        double multiplier = RiskFactors.multiplierForScore(
                a.getCreditScore() != null ? a.getCreditScore() : 0, model);
        return (income * multiplier) - existingMinPayments;
    }
}
