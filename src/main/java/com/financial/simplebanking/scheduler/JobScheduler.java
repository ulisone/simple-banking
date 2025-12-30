package com.financial.simplebanking.scheduler;

import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JobScheduler {

    private final JobLauncher jobLauncher;
    private final Job dailyInterestJob;

    // Run every day at 2:00 AM
    @Scheduled(cron = "0 0 2 * * ?")
    public void runDailyInterestJob() throws Exception {
        jobLauncher.run(
                dailyInterestJob,
                new JobParametersBuilder()
                        .addString("JobID", String.valueOf(System.currentTimeMillis()))
                        .toJobParameters()
        );
    }
}
