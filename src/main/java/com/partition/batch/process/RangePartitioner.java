package com.partition.batch.process;

import org.springframework.batch.core.partition.support.Partitioner;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class RangePartitioner implements Partitioner {

    @Override
    public Map<String, ExecutionContext> partition(int gridSize) {

        Map<String, ExecutionContext> result = new HashMap<>();

        int min = 1;
        int max = 100000;

        int targetSize = (max - min) / gridSize + 1;

        int start = min;
        int end = start + targetSize - 1;

        for (int i = 0; i < gridSize; i++) {

            ExecutionContext context = new ExecutionContext();

            if (end >= max) {
                end = max;
            }

            context.putInt("minValue", start);
            context.putInt("maxValue", end);

            result.put("partition" + i, context);

            start += targetSize;
            end += targetSize;
        }

        return result;
    }
}
