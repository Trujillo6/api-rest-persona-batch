package com.batch.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "PERSON")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Person {
	
	
	@Id
	@Column(name = "ID")
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int id;

	@Column(name ="FIRST_NAME")
	private String first_name;

	@Column(name ="LAST_NAME")
	private String last_name;

	@Column(name ="EMAIL")
	private String email;

}
