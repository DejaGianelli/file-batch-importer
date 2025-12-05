package com.example.demo;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class JobController {

    private final JobLauncher jobLauncher;

    private final Job importerJob;

    @Autowired
    public JobController(JobLauncher jobLauncher, Job importerJob) {
        this.jobLauncher = jobLauncher;
        this.importerJob = importerJob;
    }

    @RequestMapping("/start-importer.html")
    public void handle() throws Exception {
        JobParameters jobParameters = new JobParameters();
        jobLauncher.run(importerJob, jobParameters);
    }
}