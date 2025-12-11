package com.approval.model;

public class DecisionResult {
    private final Decision decision;
    private final AdverseActionNotice adverseActionNotice;

    public DecisionResult(Decision decision, AdverseActionNotice aan) {
        this.decision = decision;
        this.adverseActionNotice = aan;
    }

    public Decision getDecision() { return decision; }
    public AdverseActionNotice getAdverseActionNotice() { return adverseActionNotice; }

    public static DecisionResult approve() { return new DecisionResult(Decision.APPROVE, null); }
    public static DecisionResult decline(AdverseActionNotice aan) { return new DecisionResult(Decision.DECLINE, aan); }
    public static DecisionResult refer() { return new DecisionResult(Decision.REFER, null); }
}

