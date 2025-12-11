package com.approval.engine;

import com.approval.model.CardTier;

import java.util.List;
import java.util.Map;

public class RiskModel {

    public static class RangeMultiplier {
        public int min;
        public int max; // exclusive
        public double multiplier;
    }

    private final Map<CardTier, Integer> minScoreByTier;
    private final Map<CardTier, Double> maxDtiByTier;
    private final int minScoreAbsolute;
    private final double maxDtiAbsolute;
    private final int bankruptcyLookbackYears;
    private final int recentDefaultLookbackMonths;
    private final List<RangeMultiplier> multipliers;
    private final Map<CardTier, Double> mcplByTier;
    private final int thinFileAccountsMax;
    private final double highRequestedLimitMultiplier;
    private final int conflictingDataTolerance;

    public RiskModel(Map<CardTier, Integer> minScoreByTier,
                     Map<CardTier, Double> maxDtiByTier,
                     int minScoreAbsolute,
                     double maxDtiAbsolute,
                     int bankruptcyLookbackYears,
                     int recentDefaultLookbackMonths,
                     List<RangeMultiplier> multipliers,
                     Map<CardTier, Double> mcplByTier,
                     int thinFileAccountsMax,
                     double highRequestedLimitMultiplier,
                     int conflictingDataTolerance) {
        this.minScoreByTier = minScoreByTier;
        this.maxDtiByTier = maxDtiByTier;
        this.minScoreAbsolute = minScoreAbsolute;
        this.maxDtiAbsolute = maxDtiAbsolute;
        this.bankruptcyLookbackYears = bankruptcyLookbackYears;
        this.recentDefaultLookbackMonths = recentDefaultLookbackMonths;
        this.multipliers = multipliers;
        this.mcplByTier = mcplByTier;
        this.thinFileAccountsMax = thinFileAccountsMax;
        this.highRequestedLimitMultiplier = highRequestedLimitMultiplier;
        this.conflictingDataTolerance = conflictingDataTolerance;
    }

    public static RiskModel fromConfig(Map<String, Object> riskCfg, Map<CardTier, Double> tierMcpl) {
        // Parse maps
        @SuppressWarnings("unchecked")
        Map<String, Object> thresholds = (Map<String, Object>) riskCfg.get("thresholds");
        @SuppressWarnings("unchecked")
        Map<String, Object> declineRules = (Map<String, Object>) riskCfg.get("declineRules");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> riskMultipliers = (List<Map<String, Object>>) riskCfg.get("riskMultipliers");
        @SuppressWarnings("unchecked")
        Map<String, Object> manualReviewTriggers = (Map<String, Object>) riskCfg.get("manualReviewTriggers");

        Map<CardTier, Integer> minScoreByTier = Map.of(
                CardTier.STANDARD_BLUE, ((Number)((Map<String,Object>)thresholds.get("minScoreByTier")).get("STANDARD_BLUE")).intValue(),
                CardTier.GOLD_REWARDS, ((Number)((Map<String,Object>)thresholds.get("minScoreByTier")).get("GOLD_REWARDS")).intValue(),
                CardTier.PLATINUM_ELITE, ((Number)((Map<String,Object>)thresholds.get("minScoreByTier")).get("PLATINUM_ELITE")).intValue()
        );

        Map<CardTier, Double> maxDtiByTier = Map.of(
                CardTier.STANDARD_BLUE, ((Number)((Map<String,Object>)thresholds.get("maxDtiByTier")).get("STANDARD_BLUE")).doubleValue(),
                CardTier.GOLD_REWARDS, ((Number)((Map<String,Object>)thresholds.get("maxDtiByTier")).get("GOLD_REWARDS")).doubleValue(),
                CardTier.PLATINUM_ELITE, ((Number)((Map<String,Object>)thresholds.get("maxDtiByTier")).get("PLATINUM_ELITE")).doubleValue()
        );

        int minScoreAbsolute = ((Number) declineRules.get("minScoreAbsolute")).intValue();
        double maxDtiAbsolute = ((Number) declineRules.get("maxDtiAbsolute")).doubleValue();
        int bankruptcyYears = ((Number) ((Map<String,Object>)declineRules.get("disqualifiers")).get("bankruptcyLookbackYears")).intValue();
        int recentDefaultMonths = ((Number) ((Map<String,Object>)declineRules.get("disqualifiers")).get("recentDefaultLookbackMonths")).intValue();

        new Object(); // placeholder to keep style simple

        // multipliers
        java.util.ArrayList<RangeMultiplier> mlist = new java.util.ArrayList<>();
        for (Map<String, Object> item : riskMultipliers) {
            Map<String, Object> range = (Map<String, Object>) item.get("range");
            RangeMultiplier rm = new RangeMultiplier();
            rm.min = ((Number) range.get("min")).intValue();
            rm.max = ((Number) range.get("max")).intValue();
            rm.multiplier = ((Number) item.get("multiplier")).doubleValue();
            mlist.add(rm);
        }

        int thinFileMax = ((Number) manualReviewTriggers.get("thinFileAccountsMax")).intValue();
        double highReqMult = ((Number) manualReviewTriggers.get("highRequestedLimitMultiplier")).doubleValue();
        int conflictTolerance = ((Number) manualReviewTriggers.get("conflictingDataTolerance")).intValue();

        return new RiskModel(minScoreByTier, maxDtiByTier, minScoreAbsolute, maxDtiAbsolute,
                bankruptcyYears, recentDefaultMonths, mlist, tierMcpl, thinFileMax, highReqMult, conflictTolerance);
    }

    public int minScoreForTier(CardTier tier) { return minScoreByTier.get(tier); }
    public double maxDtiForTier(CardTier tier) { return maxDtiByTier.get(tier); }
    public int minScoreAbsolute() { return minScoreAbsolute; }
    public double maxDtiAbsolute() { return maxDtiAbsolute; }
    public int bankruptcyLookbackYears() { return bankruptcyLookbackYears; }
    public int recentDefaultLookbackMonths() { return recentDefaultLookbackMonths; }
    public double mcplForTier(CardTier tier) { return mcplByTier.get(tier); }
    public int thinFileAccountsMax() { return thinFileAccountsMax; }
    public double highRequestedLimitMultiplier() { return highRequestedLimitMultiplier; }
    public int conflictingDataTolerance() { return conflictingDataTolerance; }

    public double multiplierForScore(int score) {
        for (RangeMultiplier rm : multipliers) {
            if (score >= rm.min && score < rm.max) return rm.multiplier;
        }
        return multipliers.isEmpty() ? 0.1 : multipliers.get(multipliers.size() - 1).multiplier;
    }
}
