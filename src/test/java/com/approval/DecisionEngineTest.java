package com.approval;

import com.approval.engine.DecisionEngine;
import com.approval.engine.RiskModel;
import com.approval.model.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class DecisionEngineTest {

    private RiskModel model() {
        var minScoreByTier = Map.of(
                CardTier.STANDARD_BLUE, 660,
                CardTier.GOLD_REWARDS, 700,
                CardTier.PLATINUM_ELITE, 740
        );
        var maxDtiByTier = Map.of(
                CardTier.STANDARD_BLUE, 0.35,
                CardTier.GOLD_REWARDS, 0.33,
                CardTier.PLATINUM_ELITE, 0.30
        );
        var multipliers = List.of(
                range(740, 900, 0.15),
                range(700, 740, 0.12),
                range(660, 700, 0.10),
                range(580, 660, 0.07),
                range(0, 580, 0.05)
        );
        var mcplByTier = Map.of(
                CardTier.STANDARD_BLUE, 500.0,
                CardTier.GOLD_REWARDS, 2500.0,
                CardTier.PLATINUM_ELITE, 10000.0
        );
        return new RiskModel(minScoreByTier, maxDtiByTier,
                580, 0.40, 7, 24, multipliers, mcplByTier,
                2, 1.5, 0);
    }

    private RiskModel.RangeMultiplier range(int min, int max, double m) {
        var r = new RiskModel.RangeMultiplier();
        r.min = min; r.max = max; r.multiplier = m;
        return r;
    }

    @Test
    void autoApproveWhenMeetsAll() {
        Applicant a = new Applicant();
        a.setFullName("Test A");
        a.setRequestedCardTier(CardTier.GOLD_REWARDS);
        a.setCreditScore(720);
        a.setGrossMonthlyIncome(10000.0);
        a.setTotalMonthlyDebtPayments(3000.0); // DTI = 0.3 <= 0.33
        BureauHistory h = new BureauHistory();
        h.setBankruptcyFiledYearsAgo(null);
        h.setRecentDefaultsMonthsAgo(null);
        a.setBureauHistory(h);

        DecisionEngine de = new DecisionEngine(model());
        DecisionResult res = de.evaluate(a);
        assertEquals(Decision.APPROVE, res.getDecision());
    }

    @Test
    void autoDeclineLowScore() {
        Applicant a = new Applicant();
        a.setFullName("Test B");
        a.setRequestedCardTier(CardTier.STANDARD_BLUE);
        a.setCreditScore(560); // below absolute
        a.setGrossMonthlyIncome(8000.0);
        a.setTotalMonthlyDebtPayments(1000.0);

        DecisionEngine de = new DecisionEngine(model());
        DecisionResult res = de.evaluate(a);
        assertEquals(Decision.DECLINE, res.getDecision());
        assertNotNull(res.getAdverseActionNotice());
        assertTrue(res.getAdverseActionNotice().getCodes().contains(AdverseActionCode.LOW_CREDIT_SCORE));
    }

    @Test
    void referOnConflicts() {
        Applicant a = new Applicant();
        a.setFullName("Test C");
        a.setRequestedCardTier(CardTier.PLATINUM_ELITE);
        a.setCreditScore(750);
        a.setGrossMonthlyIncome(15000.0);
        a.setTotalMonthlyDebtPayments(2000.0);
        a.setConflictingData(true);

        DecisionEngine de = new DecisionEngine(model());
        DecisionResult res = de.evaluate(a);
        assertEquals(Decision.REFER, res.getDecision());
    }
}

