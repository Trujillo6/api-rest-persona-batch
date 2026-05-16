package com.batch.processor;

import org.springframework.batch.item.ItemProcessor;

import com.batch.modelo.Person;

public class PersonItemProcessor implements ItemProcessor<Person, Person>{

	@Override
	public Person process(Person person) throws Exception {
		// TODO Auto-generated method stub
		System.out.println("Procesando Persona:"+person);
		return person;
	}
	
	

}
