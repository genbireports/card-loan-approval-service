package com.approval.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public class AdverseActionNotice {
    private final Set<AdverseActionCode> codes = new LinkedHashSet<AdverseActionCode>();

    public AdverseActionNotice add(AdverseActionCode code) {
        codes.add(code);
        return this;
    }

    public Set<AdverseActionCode> getCodes() {
        return Collections.unmodifiableSet(codes);
    }

    public boolean isEmpty() {
        return codes.isEmpty();
    }
}

