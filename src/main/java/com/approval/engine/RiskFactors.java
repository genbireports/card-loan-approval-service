package com.approval.engine;

public class RiskFactors {

    public static double multiplierForScore(int score, RiskModel model) {
        return model.multiplierForScore(score);
    }
}
