package com.keshet.unittest.api;

public interface Repairer {

    String ruleBasedRepair(String code);
    String LLMBasedRepair(String code);
    String LLMBasedRepair(String code, int rounds);

}
