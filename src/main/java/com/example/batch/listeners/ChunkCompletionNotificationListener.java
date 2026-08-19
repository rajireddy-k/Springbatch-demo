package com.example.batch.listeners;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.ChunkListener;

@Slf4j
public class ChunkCompletionNotificationListener implements ChunkListener {

    @Override
    public void beforeChunk(org.springframework.batch.core.scope.context.ChunkContext context) {
        // Code to execute before the chunk is processed
        log.info("Starting a new chunk processing: " + context.getStepContext().getStepName());
    }

    @Override
    public void afterChunk(org.springframework.batch.core.scope.context.ChunkContext context) {
        // Code to execute after the chunk is processed
        log.info("Finished processing a chunk: " + context.getStepContext().getStepName());
    }

    @Override
    public void afterChunkError(org.springframework.batch.core.scope.context.ChunkContext context) {
        // Code to execute if an error occurs during chunk processing
        log.info("Error occurred during chunk processing in step: " + context.getStepContext().getStepName());
    }
}
