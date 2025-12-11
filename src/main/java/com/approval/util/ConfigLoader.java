package com.approval.util;

import com.approval.model.CardTier;
import org.snakeyaml.engine.v2.api.Load;
import org.snakeyaml.engine.v2.api.LoadSettings;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class ConfigLoader {

    @SuppressWarnings("unchecked")
    public static Map<String, Object> loadRiskConfig(Path yamlPath) throws IOException {
        String content = Files.readString(yamlPath);
        LoadSettings settings = LoadSettings.builder().build();
        Load load = new Load(settings);
        return (Map<String, Object>) load.loadFromString(content);
    }

    @SuppressWarnings("unchecked")
    public static Map<CardTier, Double> loadCardTiers(Path yamlPath) throws IOException {
        String content = Files.readString(yamlPath);
        LoadSettings settings = LoadSettings.builder().build();
        Load load = new Load(settings);
        Map<String, Object> root = (Map<String, Object>) load.loadFromString(content);
        Map<String, Object> tiers = (Map<String, Object>) root.get("tiers");

        return Map.of(
                CardTier.STANDARD_BLUE, ((Number) ((Map<String,Object>)tiers.get("STANDARD_BLUE")).get("mcpl")).doubleValue(),
                CardTier.GOLD_REWARDS, ((Number) ((Map<String,Object>)tiers.get("GOLD_REWARDS")).get("mcpl")).doubleValue(),
                CardTier.PLATINUM_ELITE, ((Number) ((Map<String,Object>)tiers.get("PLATINUM_ELITE")).get("mcpl")).doubleValue()
        );
    }
}

