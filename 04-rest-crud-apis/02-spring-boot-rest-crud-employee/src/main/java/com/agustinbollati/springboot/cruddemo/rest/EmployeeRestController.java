package com.agustinbollati.springboot.cruddemo.rest;

import com.agustinbollati.springboot.cruddemo.dao.EmployeeDAO;
import com.agustinbollati.springboot.cruddemo.entity.Employee;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/employees")
public class EmployeeRestController {
    public EmployeeDAO employeeDAO;

	public EmployeeRestController(EmployeeDAO employeeDAO) {
		this.employeeDAO = employeeDAO;
	}

	@GetMapping
	public List<Employee> findAll() {
		return this.employeeDAO.findAll();
	}
}
