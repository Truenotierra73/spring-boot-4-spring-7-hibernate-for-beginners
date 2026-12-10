package com.agustinbollati.springboot.cruddemo.repository;

import com.agustinbollati.springboot.cruddemo.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
}
