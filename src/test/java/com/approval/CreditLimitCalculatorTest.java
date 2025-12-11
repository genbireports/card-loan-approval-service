package com.approval;

import com.approval.engine.CreditLimitCalculator;
import com.approval.engine.RiskModel;
import com.approval.model.Applicant;
import com.approval.model.CardTier;
import com.approval.model.CreditLimitResult;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class CreditLimitCalculatorTest {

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
        var multipliers = List.of(range(740, 900, 0.15), range(700, 740, 0.12), range(660, 700, 0.10),
                range(580, 660, 0.07), range(0, 580, 0.05));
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
    void enforcesMcpl() {
        Applicant a = new Applicant();
        a.setRequestedCardTier(CardTier.GOLD_REWARDS);
        a.setGrossMonthlyIncome(5000.0);
        a.setTotalMonthlyDebtPayments(4500.0); // raw limit likely low
        a.setCreditScore(710);

        CreditLimitCalculator clc = new CreditLimitCalculator(model());
        CreditLimitResult res = clc.assignLimit(a);
        assertTrue(res.assignedLimit() >= 2500.0);
        assertEquals(2500.0, res.appliedMcpl());
    }

    @Test
    void computesFormula() {
        Applicant a = new Applicant();
        a.setRequestedCardTier(CardTier.STANDARD_BLUE);
        a.setGrossMonthlyIncome(10000.0);
        a.setTotalMonthlyDebtPayments(1000.0);
        a.setCreditScore(700); // multiplier 0.12

        CreditLimitCalculator clc = new CreditLimitCalculator(model());
        CreditLimitResult res = clc.assignLimit(a);
        double expectedRaw = (10000.0 * 0.12) - 1000.0; // 1200 - 1000 = 200
        double expected = Math.max(expectedRaw, 500.0); // MCPL enforced
        assertEquals(expected, res.assignedLimit(), 1e-6);
    }
}

