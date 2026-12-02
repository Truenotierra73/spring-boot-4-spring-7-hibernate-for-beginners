package com.agustinbollati.springboot.cruddemo.dao;

import com.agustinbollati.springboot.cruddemo.entity.Employee;

import java.util.List;

public interface EmployeeDAO {
	List<Employee> findAll();
}
