package com.batch.export.json;

import javax.sql.DataSource;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.json.JacksonJsonObjectMarshaller;
import org.springframework.batch.item.json.JsonFileItemWriter;
import org.springframework.batch.item.json.builder.JsonFileItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.transaction.PlatformTransactionManager;

import com.batch.modelo.Person;

@Configuration
@EnableBatchProcessing
public class PersonExportToJsonConfig {

    @Bean
    public JdbcCursorItemReader<Person> personDbReader(DataSource dataSource) {
        JdbcCursorItemReader<Person> reader = new JdbcCursorItemReader<>();
        reader.setName("personDbReader");
        reader.setDataSource(dataSource);
        reader.setSql("SELECT ID, FIRST_NAME, LAST_NAME, EMAIL FROM PERSON");
        reader.setRowMapper(new BeanPropertyRowMapper<>(Person.class));
        return reader;
    }
    
    // Este método NO es @Bean - es un factory method
    public JsonFileItemWriter<Person> personJsonWriter(String filePath) {
        return new JsonFileItemWriterBuilder<Person>()
                .name("personJsonWriter_" + System.currentTimeMillis())
                .resource(new FileSystemResource(filePath))
                .jsonObjectMarshaller(new JacksonJsonObjectMarshaller<>())
                .headerCallback(writer -> writer.write("["))
                .footerCallback(writer -> writer.write("]"))
                .build();
    }
    
    // Este método NO es @Bean - es un factory method
    public Step exportPersonToJsonStep(JobRepository jobRepository,
                                       PlatformTransactionManager transactionManager,
                                       JdbcCursorItemReader<Person> reader,
                                       JsonFileItemWriter<Person> writer) {
        return new StepBuilder("exportPersonToJsonStep_" + System.currentTimeMillis(), jobRepository)
                .<Person, Person>chunk(10, transactionManager)
                .reader(reader)
                .writer(writer)
                .build();
    }
    
    // Este método NO es @Bean - es un factory method
    public Job exportPersonToJsonJob(JobRepository jobRepository, Step step) {
        return new JobBuilder("exportPersonToJsonJob_" + System.currentTimeMillis(), jobRepository)
                .start(step)
                .build();
    }
}