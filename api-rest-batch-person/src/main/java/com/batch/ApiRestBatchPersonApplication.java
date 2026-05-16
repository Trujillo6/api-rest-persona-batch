package com.batch;


import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;


@SpringBootApplication
public class ApiRestBatchPersonApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiRestBatchPersonApplication.class, args);
	}
	
	/*@Bean
	CommandLineRunner run (JobLauncher jobLauncher, Job job) {
		return Args -> {
			JobParameters parameters=new JobParametersBuilder()
					.addLong("time",System.currentTimeMillis())
					.toJobParameters();
			jobLauncher.run(job, parameters);
		};
	}*/
	

}
