package com.example.demo;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.launch.support.TaskExecutorJobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

@Slf4j
@Configuration
@EnableBatchProcessing
public class ImporterJobConfiguration {

    @Bean
    JobLauncher jobLauncher(JobRepository jobRepository) throws Exception {
        TaskExecutorJobLauncher jobLauncher = new TaskExecutorJobLauncher();
        jobLauncher.setJobRepository(jobRepository);
        jobLauncher.setTaskExecutor(new SimpleAsyncTaskExecutor());
        jobLauncher.afterPropertiesSet();
        return jobLauncher;
    }

    @Bean
    Job importerJob(JobRepository jobRepository, Step databaseIngestionStep) {
        return new JobBuilder("importer", jobRepository)
                .incrementer(new RunIdIncrementer())
                .start(databaseIngestionStep)
                .build();
    }

    @Bean
    Step databaseIngestionStep(JobRepository jobRepository,
                               PlatformTransactionManager transactionManager,
                               FlatFileItemReader<Address> addressFlatFileItemReader,
                               AddressItemWriter addressItemWriter) {
        return new StepBuilder("databaseIngestion", jobRepository)
                // 100 items will be processes in each transaction
                .<Address, Address>chunk(100, transactionManager)
                .reader(addressFlatFileItemReader)
                .writer(addressItemWriter)
                .build();
    }

    @Bean
    @StepScope
    AddressItemWriter addressItemWriter(AddressRepository addressRepository) {
        return new AddressItemWriter(addressRepository);
    }

    @Bean
    @StepScope
    FlatFileItemReader<Address> addressFlatFileItemReader() {
        FlatFileItemReader<Address> reader = new FlatFileItemReader<>();
        reader.setResource(new FileSystemResource("addresses.csv"));
        AddressLineMapper lineMapper = new AddressLineMapper();
        reader.setLineMapper(lineMapper);
        reader.open(new ExecutionContext());
        return reader;
    }
}
