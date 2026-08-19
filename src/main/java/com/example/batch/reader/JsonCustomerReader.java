package com.example.batch.reader;

import com.example.batch.model.Customer;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.batch.item.ItemStream;
import org.springframework.batch.item.support.IteratorItemReader;
import org.springframework.core.io.FileSystemResource;

import java.io.IOException;
import java.util.List;

public class JsonCustomerReader extends IteratorItemReader<Customer> implements ItemStream {

    public JsonCustomerReader(String path) throws IOException {

        super(load(path));
    }

    private static List<Customer> load(String path) throws IOException {

        ObjectMapper mapper = new ObjectMapper();

        return mapper.readValue(
                new FileSystemResource(path).getFile(),
                new TypeReference<List<Customer>>() {
                });
    }

    public void update(org.springframework.batch.item.ExecutionContext executionContext) {
        executionContext.putString("file", "customers.json");
    }
}