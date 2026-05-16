package com.batch.controller;

import java.io.File;
import java.util.Date;

import javax.sql.DataSource;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.json.JsonFileItemWriter;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.batch.export.json.PersonExportToJsonConfig;
import com.batch.modelo.Person;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/jobs/person/api/v1")
@RequiredArgsConstructor
public class PersonJobLauncherController {

    private final JobLauncher jobLauncher;
    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final DataSource dataSource;
    private final PersonExportToJsonConfig jobConfig;
    private final Job importJob;
    
    @PostMapping("/export-persons")
    public String launchExportJob(@RequestParam(defaultValue = "person_export.json") String fileName) {
        try {
            File exportDir = new File("exports");
            if (!exportDir.exists()) {
                exportDir.mkdirs();
            }
            
            String filePath = "exports/" + fileName;
            
            // Obtener reader del bean
            JdbcCursorItemReader<Person> reader = jobConfig.personDbReader(dataSource);
            
            // Crear writer dinámicamente (NO es un bean)
            JsonFileItemWriter<Person> writer = jobConfig.personJsonWriter(filePath);
            
            // Crear step dinámicamente (NO es un bean)
            Step step = jobConfig.exportPersonToJsonStep(jobRepository, transactionManager, reader, writer);
            
            // Crear job dinámicamente (NO es un bean)
            Job job = jobConfig.exportPersonToJsonJob(jobRepository, step);
            
            JobParameters params = new JobParametersBuilder()
                    .addLong("timestamp", System.currentTimeMillis())
                    .addString("outputFile", filePath)
                    .toJobParameters();
            
            jobLauncher.run(job, params);
            
            return "JOB LANZADO CORRECTAMENTE. ARCHIVO: " + filePath;
            
        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR AL EJECUTAR EL JOB: " + e.getMessage();
        }
    }
    
    @GetMapping("/download-json")
    public ResponseEntity<FileSystemResource> downloadJsonPerson(
            @RequestParam(defaultValue = "person_export.json") String fileName) {
        
        File file = new File("exports/" + fileName);
        
        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }
    
        FileSystemResource resource = new FileSystemResource(file);
        
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=" + file.getName())
                .header("Content-Type", "application/json")
                .contentLength(file.length())
                .body(resource);
    }
    
    @PostMapping("/import-csv")
    public String importCsvJob() {
        try {
            JobParameters params = new JobParametersBuilder()
                    .addLong("timestamp", new Date().getTime())
                    .toJobParameters();
            
            JobExecution execution = jobLauncher.run(importJob, params);
            
            return "✅ JOB EJECUTADO CORRECTAMENTE CON ESTADO: " + execution.getStatus();
            
        } catch (Exception e) {
            e.printStackTrace();
            return "❌ ERROR AL EJECUTAR EL JOB: " + e.getMessage();
        }
    }
}