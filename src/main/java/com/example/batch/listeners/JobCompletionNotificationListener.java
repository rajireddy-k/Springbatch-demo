package com.example.batch.listeners;

import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.XSlf4j;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;

@Slf4j
public class JobCompletionNotificationListener implements JobExecutionListener {

    @Override
    public void beforeJob(org.springframework.batch.core.JobExecution jobExecution) {
       log.info("Job started: " + jobExecution.getJobInstance().getJobName() + " at: " + jobExecution.getStartTime());
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        log.info("Job finished: " + jobExecution.getJobInstance().getJobName() + " at: " + jobExecution.getEndTime());
    }
}
