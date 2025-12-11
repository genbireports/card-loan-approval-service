package com.approval;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.approval.engine.CreditLimitCalculator;
import com.approval.engine.DecisionEngine;
import com.approval.engine.RiskModel;
import com.approval.model.*;
import com.approval.util.ConfigLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public class App {
    private static final Logger log = LoggerFactory.getLogger(App.class);

    public static void main(String[] args) throws Exception {
        if (args.length < 3) {
            System.err.println("Usage: java -jar app.jar <risk-config.yaml> <card-tiers.yaml> <applicant.json>");
            System.exit(1);
        }

        Path riskCfg = Path.of(args[0]);
        Path tierCfg = Path.of(args[1]);
        Path applicantJson = Path.of(args[2]);

        var config = ConfigLoader.loadRiskConfig(riskCfg);
        var tiers = ConfigLoader.loadCardTiers(tierCfg);

        ObjectMapper mapper = new ObjectMapper();
        Applicant applicant = mapper.readValue(applicantJson.toFile(), Applicant.class);

        RiskModel model = RiskModel.fromConfig(config, tiers);
        DecisionEngine engine = new DecisionEngine(model);
        DecisionResult result = engine.evaluate(applicant);

        log.info("Decision: {}", result.getDecision());
        if (result.getDecision() == Decision.DECLINE) {
            AdverseActionNotice aan = result.getAdverseActionNotice();
            log.info("Decline reasons: {}", aan.getCodes());
        } else if (result.getDecision() == Decision.APPROVE) {
            CreditLimitCalculator clc = new CreditLimitCalculator(model);
            CreditLimitResult limitResult = clc.assignLimit(applicant);
            log.info("Approved Tier: {}", applicant.getRequestedCardTier());
            log.info("Assigned Credit Limit: {}", String.format("%.2f", limitResult.assignedLimit()));
            log.info("Applied MCPL: {}", String.format("%.2f", limitResult.appliedMcpl()));
        } else {
            log.info("Referral to Manual Review triggered.");
        }
    }
}
