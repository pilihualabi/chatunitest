package com.keshet.unittest.pipeline.step;

import com.keshet.unittest.config.Config;
import com.keshet.unittest.api.impl.PromptConstructorImpl;
import com.keshet.unittest.dto.PromptInfo;
import com.keshet.unittest.dto.RoundRecord;

import static com.keshet.unittest.runner.AbstractRunner.runTest;

/**
 * 验证阶段
 */
public class Validation {
    private final Config config;

    public Validation(Config config) {
        this.config = config;
    }

    public boolean execute(PromptConstructorImpl pc) {
        PromptInfo promptInfo = pc.getPromptInfo();

        if (promptInfo.getUnitTest().isEmpty()) {
            return false;
        }
        if (runTest(config, pc.getFullTestName(), promptInfo, promptInfo.getRound())) {
            return true;
        }else{
            RoundRecord roundRecord = promptInfo.getRecords().get(promptInfo.getRound());
            roundRecord.setHasError(true);
            roundRecord.setErrorMsg(promptInfo.getErrorMsg());
        }

        return false;
    }
}
