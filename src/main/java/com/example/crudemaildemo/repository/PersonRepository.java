package com.example.crudemaildemo.repository;

import com.example.crudemaildemo.model.Person;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonRepository extends JpaRepository<Person, Long> {
}
