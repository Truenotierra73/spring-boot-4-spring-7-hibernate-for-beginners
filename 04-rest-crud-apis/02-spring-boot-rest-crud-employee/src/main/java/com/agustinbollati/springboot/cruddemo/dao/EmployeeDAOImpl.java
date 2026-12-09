package com.agustinbollati.springboot.cruddemo.dao;

import com.agustinbollati.springboot.cruddemo.entity.Employee;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class EmployeeDAOImpl implements EmployeeDAO {
	private final EntityManager entityManager;

	@Autowired
	public EmployeeDAOImpl(EntityManager entityManager) {
		this.entityManager = entityManager;
	}

	@Override
	public Employee findById(int id) {
		return this.entityManager.find(Employee.class, id);
	}

	@Override
	public List<Employee> findAll() {
		TypedQuery<Employee> query = this.entityManager.createQuery("FROM Employee", Employee.class);

		List<Employee> employees = query.getResultList();

		return employees;
	}

	@Override
	public Employee save(Employee employee) {
		return this.entityManager.merge(employee);
	}

	@Override
	public void deleteById(int id) {
		Employee employee = this.findById(id);

		this.entityManager.remove(employee);
	}
}
