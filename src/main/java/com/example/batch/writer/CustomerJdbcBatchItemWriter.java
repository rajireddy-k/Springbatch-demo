package com.example.batch.writer;

import com.example.batch.model.Customer;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.database.JdbcBatchItemWriter;

import javax.sql.DataSource;

public class CustomerJdbcBatchItemWriter extends JdbcBatchItemWriter<Customer> {

    public CustomerJdbcBatchItemWriter(DataSource dataSource) {
        super();
        setDataSource(dataSource);
        afterPropertiesSet();
    }
}
