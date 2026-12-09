package com.agustinbollati.springboot.cruddemo.rest;

import com.agustinbollati.springboot.cruddemo.entity.Employee;
import com.agustinbollati.springboot.cruddemo.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/employees")
public class EmployeeRestController {
    private final EmployeeService employeeService;
	private final JsonMapper jsonMapper;

	@Autowired
	public EmployeeRestController(EmployeeService employeeService, JsonMapper jsonMapper) {
		this.employeeService = employeeService;
		this.jsonMapper = jsonMapper;
	}

	@GetMapping("/{employeeId}")
	public Employee getEmployee(@PathVariable("employeeId") int id) {
		Employee employee = this.employeeService.findById(id);

		if (employee == null) {
			throw new RuntimeException("Employee id not found - " + id);
		}

		return employee;
	}

	@GetMapping
	public List<Employee> findAll() {
		return this.employeeService.findAll();
	}

	@PostMapping
	public Employee addEmployee(@RequestBody Employee employee) {
		employee.setId(0);

		return this.employeeService.save(employee);
	}

	@PutMapping("/{employeeId}")
	public Employee updateEmployee(@PathVariable("employeeId") int id, @RequestBody Employee employee) {
		Employee existingEmployee = this.employeeService.findById(id);

		if (existingEmployee == null) {
			throw new RuntimeException("Employee id not found - " + id);
		}

		existingEmployee.setId(id);
		existingEmployee.setFirstName(employee.getFirstName());
		existingEmployee.setLastName(employee.getLastName());
		existingEmployee.setEmail(employee.getEmail());

		return this.employeeService.save(existingEmployee);
	}

	@PatchMapping("/{employeeId}")
	public Employee patchEmployee(@PathVariable("employeeId") int id, @RequestBody Map<String, Object> patchPayload) {
		Employee existingEmployee = this.employeeService.findById(id);

		if (existingEmployee == null) {
			throw new RuntimeException("Employee id not found - " + id);
		}

		if (patchPayload == null || patchPayload.isEmpty()) {
			throw new RuntimeException("Patch payload is empty");
		}

		if (patchPayload.containsKey("id")) {
			throw new RuntimeException("Cannot patch id");
		}

		Employee patchedEmployee = this.jsonMapper.updateValue(existingEmployee, patchPayload);

		return this.employeeService.save(patchedEmployee);
	}

	@DeleteMapping("/{employeeId}")
	public ResponseEntity<HttpStatus> deleteEmployee(@PathVariable("employeeId") int id) {
		Employee employee = this.employeeService.findById(id);

		if (employee == null) {
			throw new RuntimeException("Employee id not found - " + id);
		}

		this.employeeService.deleteById(id);

		return ResponseEntity.noContent().build();
	}
}
