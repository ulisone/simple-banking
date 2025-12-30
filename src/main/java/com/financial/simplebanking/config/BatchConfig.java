package com.financial.simplebanking.config;

import com.financial.simplebanking.model.Account;
import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.database.JpaItemWriter;
import org.springframework.batch.item.database.JpaPagingItemReader;
import org.springframework.batch.item.database.builder.JpaPagingItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Configuration
@EnableBatchProcessing
@RequiredArgsConstructor
public class BatchConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final EntityManagerFactory entityManagerFactory;

    // 1. Reader
    @Bean
    public JpaPagingItemReader<Account> accountReader() {
        return new JpaPagingItemReaderBuilder<Account>()
                .name("accountReader")
                .entityManagerFactory(entityManagerFactory)
                .queryString("SELECT a FROM Account a ORDER BY a.id")
                .pageSize(100)
                .build();
    }

    // 2. Processor
    @Bean
    public ItemProcessor<Account, Account> interestProcessor() {
        // Simple annual interest rate of 2%
        BigDecimal dailyInterestRate = new BigDecimal("0.02").divide(new BigDecimal("365"), 10, RoundingMode.HALF_UP);

        return account -> {
            BigDecimal interest = account.getBalance().multiply(dailyInterestRate);
            account.setBalance(account.getBalance().add(interest));
            return account;
        };
    }

    // 3. Writer
    @Bean
    public JpaItemWriter<Account> accountWriter() {
        JpaItemWriter<Account> writer = new JpaItemWriter<>();
        writer.setEntityManagerFactory(entityManagerFactory);
        return writer;
    }

    // 4. Step
    @Bean
    public Step interestCalculationStep() {
        return new StepBuilder("interestCalculationStep", jobRepository)
                .<Account, Account>chunk(100, transactionManager)
                .reader(accountReader())
                .processor(interestProcessor())
                .writer(accountWriter())
                .build();
    }

    // 5. Job
    @Bean
    public Job dailyInterestJob() {
        return new JobBuilder("dailyInterestJob", jobRepository)
                .start(interestCalculationStep())
                .build();
    }
}
