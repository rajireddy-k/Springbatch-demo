package com.partition.batch.process;

import com.example.batch.model.Customer;
import com.example.batch.processor.CustomerProcessor;
import com.example.batch.reader.JsonCustomerReader;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.partition.support.Partitioner;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
@EnableBatchProcessing
public class BatchConfig {

    @Bean
    JsonCustomerReader reader() throws Exception {
        return new JsonCustomerReader("/source_batch/input/customers.json");
    }

    @Bean
    CustomerProcessor processor() {
        return new CustomerProcessor();
    }

    @Bean
    JdbcBatchItemWriter<Customer> writer(DataSource dataSource) {

        return new JdbcBatchItemWriterBuilder<Customer>()
                .dataSource(dataSource)
                .sql("""
                    INSERT INTO customer(first_name, last_name, email, birth_date, age)
                    VALUES (:firstName, :lastName, :email, :birthDate, :age)
                    """)
                .beanMapped()
                .build();
    }

    @Bean
    public Job partitionJob(JobRepository jobRepository,
                            Step masterStep) {
        return new JobBuilder("partitionJob", jobRepository)
                .start(masterStep)
                .build();
    }

    @Bean
    public Step masterStep(JobRepository jobRepository,
                           Partitioner partitioner,
                           Step slaveStep) {

        return new StepBuilder("masterStep", jobRepository)
                .partitioner("slaveStep", partitioner)
                .step(slaveStep)
                .gridSize(4)
                .taskExecutor(taskExecutor(4))
                .build();
    }

    @Bean
    public Step slaveStep(JobRepository jobRepository,
                          PlatformTransactionManager transactionManager,
                          ItemReader<Customer> reader,
                          ItemProcessor<Customer, Customer> processor,
                          ItemWriter<Customer> writer) {

        return new StepBuilder("slaveStep", jobRepository)
                .<Customer, Customer>chunk(10, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .transactionManager(transactionManager)
                .build();
    }

    @Bean
    public TaskExecutor taskExecutor(int grideSize) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(grideSize);
        executor.setMaxPoolSize(grideSize);
        executor.setQueueCapacity(grideSize);
        executor.setThreadNamePrefix("batch-thread-");
        executor.initialize();
        return executor;
    }
}
