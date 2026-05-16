package com.batch.config;


import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;

import org.springframework.batch.item.data.RepositoryItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.core.io.ClassPathResource;

import org.springframework.transaction.PlatformTransactionManager;


import com.batch.modelo.Person;
import com.batch.processor.PersonItemProcessor;
import com.batch.repository.PersonaRepository;

@Configuration
@EnableBatchProcessing
public class BatchConfig {

	
	@Bean
	FlatFileItemReader<Person> reader(){
		return new FlatFileItemReaderBuilder<Person>().name("personItemReader")
				.resource(new ClassPathResource("persons.csv"))
				.delimited()
				.names("first_name","last_name","email")
				.fieldSetMapper(new BeanWrapperFieldSetMapper<>() {
					{
						setTargetType(Person.class);
					}
				}).linesToSkip(1).build();
		
	}
	
	
	@Bean 
	PersonItemProcessor processor() {
		
		return new PersonItemProcessor();
	}
	
	@Bean
	RepositoryItemWriter<Person> writer(PersonaRepository repository){
		RepositoryItemWriter<Person> writer=new RepositoryItemWriter<>();
		writer.setRepository(repository);
		writer.setMethodName("save");
		return writer;
	}
	
	@Bean
	Job importJob (JobRepository jobRepository,Step step1 ) {
		return  new JobBuilder("importPersonJob", jobRepository)
				.incrementer(new RunIdIncrementer())
				.flow(step1)
				.end()
				.build();
		
		
	}
	
	 @Bean
	 Step step1(JobRepository jobRepository, PlatformTransactionManager transactionManager,
			 FlatFileItemReader<Person> reader, PersonItemProcessor processor,
			 RepositoryItemWriter<Person> writer) {
		 return new StepBuilder("step1", jobRepository)
				 .<Person,Person>chunk(10,transactionManager)
				 .reader(reader)
				 .processor(processor)
				 .writer(writer)
				 .build();
	 }
}
