package com.example.batch.listeners;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.lang.Nullable;

@Slf4j
public class StepCompletionNotificationListener implements StepExecutionListener {

    public void beforeStep(StepExecution stepExecution) {
      log.info("Step started: " + stepExecution.getStepName() + " at: " + stepExecution.getStartTime());
    }

    @Nullable
    public ExitStatus afterStep(StepExecution stepExecution) {
        log.info("Step finished: " + stepExecution.getStepName() + " with status: " + stepExecution.getExitStatus() + " at: " + stepExecution.getEndTime());
        return stepExecution.getExitStatus();
    }
}
