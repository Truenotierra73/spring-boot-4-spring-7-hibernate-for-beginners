package com.agustinbollati.springboot.cruddemo.service;

import com.agustinbollati.springboot.cruddemo.entity.Employee;

import java.util.List;

public interface EmployeeService {
	List<Employee> findAll();
}
