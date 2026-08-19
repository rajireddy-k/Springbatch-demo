package com.example.batch.config;

import com.example.batch.listeners.JobCompletionNotificationListener;
import com.example.batch.model.Customer;
import com.example.batch.processor.CustomerProcessor;
import com.example.batch.reader.JsonCustomerReader;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.support.TaskExecutorJobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ParseException;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;
import javax.sql.DataSource;
import java.io.IOException;

@Configuration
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
    Step importStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            JsonCustomerReader reader,
            CustomerProcessor processor,
            JdbcBatchItemWriter<Customer> writer) {

        return new StepBuilder("importStep", jobRepository)
                .<Customer, Customer>chunk(10, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .faultTolerant()
                .retry(IOException.class)
                .retryLimit(3)
                .skip(ParseException.class)
                .skipLimit(5)
                .build();
    }


    @Bean
    Job importJob(
            JobRepository jobRepository,
            Step importStep) {

        return new JobBuilder("importCustomerJob", jobRepository)
                .start(importStep)
                .listener(new JobCompletionNotificationListener())
                .build();
    }

    @Bean
    public ThreadPoolTaskExecutor threadPoolTaskExecutor(){
        var executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(1);
        executor.setQueueCapacity(2);
        executor.setThreadNamePrefix("customer-spring-batch");
        executor.setRejectedExecutionHandler((runnable, exec) -> {
            throw new RuntimeException("Max running + queued jobs reached. Try later!");
        });
        executor.initialize();
        return executor;
    }

    @Bean
    public JobLauncher customerJobLauncher(JobRepository jobRepository, ThreadPoolTaskExecutor threadPoolTaskExecutor) throws Exception {
        TaskExecutorJobLauncher launcher = new TaskExecutorJobLauncher();
        launcher.setJobRepository(jobRepository);
        launcher.setTaskExecutor(threadPoolTaskExecutor);
        launcher.afterPropertiesSet();
        return launcher;
    }
}