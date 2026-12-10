package com.agustinbollati.springboot.cruddemo.service;

import com.agustinbollati.springboot.cruddemo.entity.Employee;
import com.agustinbollati.springboot.cruddemo.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeServiceImpl implements EmployeeService {
	private final EmployeeRepository employeeRepository;

	@Autowired
	public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
		this.employeeRepository = employeeRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public Employee findById(int id) {
		Optional<Employee> employee = this.employeeRepository.findById(id);

		if (employee.isEmpty())
			throw new RuntimeException("Did not find employee with id " + id);

		return employee.get();
	}

	@Override
	@Transactional(readOnly = true)
	public List<Employee> findAll() {
		return this.employeeRepository.findAll();
	}

	@Override
	@Transactional
	public Employee save(Employee employee) {
		return this.employeeRepository.save(employee);
	}

	@Override
	@Transactional
	public void deleteById(int id) {
		this.employeeRepository.deleteById(id);
	}
}
