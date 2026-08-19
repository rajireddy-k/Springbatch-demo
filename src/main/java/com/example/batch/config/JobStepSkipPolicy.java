package com.example.batch.config;

import org.springframework.batch.core.step.skip.SkipLimitExceededException;
import org.springframework.batch.core.step.skip.SkipPolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class JobStepSkipPolicy implements SkipPolicy {

    @Override
    public boolean shouldSkip(Throwable t, long skipCount) throws SkipLimitExceededException {
        if(t instanceof org.springframework.dao.DataIntegrityViolationException && skipCount < 5) {
            return true;
        }
        return false;
    }
}
