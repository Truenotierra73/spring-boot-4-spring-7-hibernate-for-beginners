# Implementación del patrón DTO en una arquitectura multicapa con Spring Boot y JPA `EntityManager`

En una API REST profesional, exponer directamente las entidades JPA (`@Entity`) en los controladores acopla el contrato público de la API con el modelo de base de datos. Cualquier cambio en una columna, relación o regla de persistencia puede romper a los clientes HTTP, además de abrir la puerta a vulnerabilidades como *mass assignment* o serialización accidental de datos sensibles.

El patrón **DTO (Data Transfer Object)** resuelve este problema introduciendo objetos específicos para transportar datos entre el cliente y la API, manteniendo cada capa enfocada en una única responsabilidad.

```text
Cliente HTTP
   │  (JSON <-> DTO)
   ▼
Capa REST Controller (@RestController)
   │  (DTO)
   ▼
Capa Service (@Service + interfaz) ──▶ Capa Mapper (@Component)
   │  (Entity)                              ▲ (DTO <-> Entity)
   ▼                                        │
Capa DAO (@Repository + interfaz) ──────────┘
   │  (JPA EntityManager)
   ▼
Base de datos (MariaDB)
```

---

## Estructura de paquetes recomendada

Siguiendo el ejemplo de gestión de empleados (`Employee`) con Java 25, Spring Boot 4 y Spring Framework 7, una organización clara por capas es:

```text
com.ejemplo.empleados
├── controller
│   └── EmployeeRestController.java
├── dto
│   ├── EmployeeCreateRequest.java
│   ├── EmployeeUpdateRequest.java
│   ├── EmployeePatchRequest.java
│   └── EmployeeResponse.java
├── mapper
│   └── EmployeeMapper.java
├── service
│   ├── EmployeeService.java
│   └── EmployeeServiceImpl.java
├── dao
│   ├── EmployeeDAO.java
│   └── EmployeeDAOImpl.java
├── entity
│   └── Employee.java
└── exception
    └── EmployeeNotFoundException.java
```

---

## Entidad JPA de partida (`Employee`)

La entidad representa la tabla en la base de datos y **solo debe conocerse desde la capa Service hacia abajo (Service, Mapper y DAO)**. Nunca debe cruzar hacia el controlador ni hacia el cliente HTTP.

```java
package com.ejemplo.empleados.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "employee")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "first_name", nullable = false, length = 45)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 45)
    private String lastName;

    @Column(name = "email", nullable = false, length = 45)
    private String email;

    public Employee() {
    }

    public Employee(String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
```

---

## 1. Definición de los DTOs (Capa Presentación / API)

Los DTOs definen el **contrato público** de la API: qué datos acepta cada endpoint y qué datos devuelve. En Java 25, los `record` son ideales para DTOs porque son inmutables, concisos y compatibles de forma nativa con Jackson y Jakarta Bean Validation.

### Buenas prácticas al diseñar DTOs

- **Separar entrada y salida**: No reutilices un mismo DTO para `POST`/`PUT`, `PATCH` y respuestas `GET`. Por ejemplo, al crear un empleado (`POST`), el cliente no debe enviar `id`; en cambio, en la respuesta (`GET`, `POST`, `PUT`, `PATCH`), sí devolvemos el `id` generado.
- **DTO específico para `PATCH`**: En una actualización parcial, los campos son opcionales (`null` significa "no modificar"). Si un campo viene informado, se validan su formato y longitud.
- **Validación en la frontera HTTP**: Las anotaciones de Bean Validation (`@NotBlank`, `@Email`, `@Size`) van en los DTOs de entrada, no contaminando necesariamente la lógica de presentación.

```java
package com.ejemplo.empleados.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada para crear un empleado (POST).
 * No incluye 'id' porque lo genera la base de datos.
 */
public record EmployeeCreateRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 45, message = "El nombre no puede superar los 45 caracteres")
        String firstName,

        @NotBlank(message = "El apellido es obligatorio")
        @Size(max = 45, message = "El apellido no puede superar los 45 caracteres")
        String lastName,

        @NotBlank(message = "El correo electrónico es obligatorio")
        @Email(message = "El formato del correo electrónico no es válido")
        @Size(max = 45, message = "El correo electrónico no puede superar los 45 caracteres")
        String email
) {
}
```

```java
package com.ejemplo.empleados.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada para reemplazo completo de un empleado (PUT).
 * Todos los campos obligatorios deben enviarse.
 */
public record EmployeeUpdateRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 45, message = "El nombre no puede superar los 45 caracteres")
        String firstName,

        @NotBlank(message = "El apellido es obligatorio")
        @Size(max = 45, message = "El apellido no puede superar los 45 caracteres")
        String lastName,

        @NotBlank(message = "El correo electrónico es obligatorio")
        @Email(message = "El formato del correo electrónico no es válido")
        @Size(max = 45, message = "El correo electrónico no puede superar los 45 caracteres")
        String email
) {
}
```

```java
package com.ejemplo.empleados.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada para actualización parcial de un empleado (PATCH).
 * Los campos null indican que no se deben modificar.
 */
public record EmployeePatchRequest(
        @Size(min = 1, max = 45, message = "El nombre debe tener entre 1 y 45 caracteres")
        @Pattern(regexp = ".*\\S.*", message = "El nombre no puede estar en blanco")
        String firstName,

        @Size(min = 1, max = 45, message = "El apellido debe tener entre 1 y 45 caracteres")
        @Pattern(regexp = ".*\\S.*", message = "El apellido no puede estar en blanco")
        String lastName,

        @Email(message = "El formato del correo electrónico no es válido")
        @Size(max = 45, message = "El correo electrónico no puede superar los 45 caracteres")
        String email
) {
    public boolean isEmpty() {
        return firstName == null && lastName == null && email == null;
    }
}
```

```java
package com.ejemplo.empleados.dto;

/**
 * DTO de salida para respuestas de la API.
 */
public record EmployeeResponse(
        int id,
        String firstName,
        String lastName,
        String email
) {
}
```

---

## 2. Capa Mapper (Responsabilidad Única de Conversión)

La capa Mapper tiene una única responsabilidad: **transformar objetos entre el modelo de API (DTO) y el modelo de persistencia (`Entity`)**.

### Por qué aislar el mapeo en una clase dedicada

- Evita ensuciar la capa `Service` con código repetitivo de `getters` y `setters`.
- Evita que la capa `REST` conozca la existencia de la entidad JPA.
- Centraliza las reglas de conversión en un componente fácil de probar unitariamente sin levantar base de datos ni contexto web.
- No debe contener lógica de negocio ni inyectar DAOs/repositorios.

```java
package com.ejemplo.empleados.mapper;

import com.ejemplo.empleados.dto.EmployeeCreateRequest;
import com.ejemplo.empleados.dto.EmployeePatchRequest;
import com.ejemplo.empleados.dto.EmployeeResponse;
import com.ejemplo.empleados.dto.EmployeeUpdateRequest;
import com.ejemplo.empleados.entity.Employee;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EmployeeMapper {

    public Employee toEntity(EmployeeCreateRequest request) {
        return new Employee(
                request.firstName().trim(),
                request.lastName().trim(),
                request.email().trim()
        );
    }

    public void updateEntity(Employee target, EmployeeUpdateRequest request) {
        target.setFirstName(request.firstName().trim());
        target.setLastName(request.lastName().trim());
        target.setEmail(request.email().trim());
    }

    public void patchEntity(Employee target, EmployeePatchRequest request) {
        if (request.firstName() != null) {
            target.setFirstName(request.firstName().trim());
        }
        if (request.lastName() != null) {
            target.setLastName(request.lastName().trim());
        }
        if (request.email() != null) {
            target.setEmail(request.email().trim());
        }
    }

    public EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail()
        );
    }

    public List<EmployeeResponse> toResponseList(List<Employee> employees) {
        return employees.stream()
                .map(this::toResponse)
                .toList();
    }
}
```

> **Nota sobre librerías de mapeo:** En proyectos grandes se puede usar **MapStruct** para generar implementaciones en tiempo de compilación, pero un `@Component` manual como `EmployeeMapper` ofrece control total, cero magia y excelente legibilidad.

---

## 3. Capa DAO (Persistencia pura)

La capa DAO (*Data Access Object*) encapsula exclusivamente la comunicación con la base de datos mediante **JPA `EntityManager`**.

### Reglas clave de la capa DAO

- Se define una **interfaz** (`EmployeeDAO`) y su **implementación** (`EmployeeDAOImpl`) anotada con `@Repository`.
- `@Repository` habilita el escaneo de componentes y la traducción automática de excepciones de JPA/Hibernate a la jerarquía `DataAccessException` de Spring.
- **Trabaja únicamente con entidades (`Employee`)**, nunca con DTOs.
- No define transacciones ni reglas de negocio: solo ejecuta operaciones de persistencia (`find`, `createQuery`, `persist`, `merge`, `remove`).
- Al devolver `Optional<Employee>` en búsquedas por ID, obliga explícitamente a la capa de servicio a manejar la ausencia del registro.

```java
package com.ejemplo.empleados.dao;

import com.ejemplo.empleados.entity.Employee;

import java.util.List;
import java.util.Optional;

public interface EmployeeDAO {

    List<Employee> findAll();

    Optional<Employee> findById(int id);

    Employee save(Employee employee);

    void delete(Employee employee);
}
```

```java
package com.ejemplo.empleados.dao;

import com.ejemplo.empleados.entity.Employee;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class EmployeeDAOImpl implements EmployeeDAO {

    private final EntityManager entityManager;

    public EmployeeDAOImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<Employee> findAll() {
        TypedQuery<Employee> query = entityManager.createQuery(
                "SELECT e FROM Employee e ORDER BY e.id ASC",
                Employee.class
        );
        return query.getResultList();
    }

    @Override
    public Optional<Employee> findById(int id) {
        Employee employee = entityManager.find(Employee.class, id);
        return Optional.ofNullable(employee);
    }

    @Override
    public Employee save(Employee employee) {
        if (employee.getId() == 0) {
            entityManager.persist(employee);
            return employee;
        }
        return entityManager.merge(employee);
    }

    @Override
    public void delete(Employee employee) {
        Employee managedEmployee = entityManager.contains(employee)
                ? employee
                : entityManager.merge(employee);
        entityManager.remove(managedEmployee);
    }
}
```

> **Detalle importante sobre `persist` vs `merge`:** Cuando `id == 0` (entidad nueva), `entityManager.persist(employee)` inserta el registro y rellena el `id` autogenerado en la misma instancia. Cuando `id > 0`, `entityManager.merge(employee)` sincroniza los cambios con el contexto de persistencia.

---

## 4. Capa Service (Orquestación y Mapeo)

La capa Service representa los **casos de uso** de la aplicación. Actúa como puente entre el contrato HTTP (DTOs) y la persistencia (Entidades).

### Responsabilidades principales

- Exponer una interfaz (`EmployeeService`) cuyos métodos **reciben DTOs de entrada y devuelven DTOs de salida** (`EmployeeResponse`).
- Delimitar las **transacciones** con `@Transactional` (y `@Transactional(readOnly = true)` en consultas para optimizar rendimiento y evitar escrituras accidentales).
- Validar reglas de negocio (por ejemplo, comprobar que un recurso existe antes de actualizarlo o eliminarlo, o rechazar un `PATCH` vacío).
- Coordinar al `EmployeeDAO` y al `EmployeeMapper`.

```java
package com.ejemplo.empleados.exception;

public class EmployeeNotFoundException extends RuntimeException {

    public EmployeeNotFoundException(int id) {
        super("No se encontró el empleado con id: " + id);
    }
}
```

```java
package com.ejemplo.empleados.service;

import com.ejemplo.empleados.dto.EmployeeCreateRequest;
import com.ejemplo.empleados.dto.EmployeePatchRequest;
import com.ejemplo.empleados.dto.EmployeeResponse;
import com.ejemplo.empleados.dto.EmployeeUpdateRequest;

import java.util.List;

public interface EmployeeService {

    List<EmployeeResponse> findAll();

    EmployeeResponse findById(int id);

    EmployeeResponse create(EmployeeCreateRequest request);

    EmployeeResponse update(int id, EmployeeUpdateRequest request);

    EmployeeResponse patch(int id, EmployeePatchRequest request);

    void deleteById(int id);
}
```

```java
package com.ejemplo.empleados.service;

import com.ejemplo.empleados.dao.EmployeeDAO;
import com.ejemplo.empleados.dto.EmployeeCreateRequest;
import com.ejemplo.empleados.dto.EmployeePatchRequest;
import com.ejemplo.empleados.dto.EmployeeResponse;
import com.ejemplo.empleados.dto.EmployeeUpdateRequest;
import com.ejemplo.empleados.entity.Employee;
import com.ejemplo.empleados.exception.EmployeeNotFoundException;
import com.ejemplo.empleados.mapper.EmployeeMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeDAO employeeDAO;
    private final EmployeeMapper employeeMapper;

    public EmployeeServiceImpl(EmployeeDAO employeeDAO, EmployeeMapper employeeMapper) {
        this.employeeDAO = employeeDAO;
        this.employeeMapper = employeeMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll() {
        List<Employee> employees = employeeDAO.findAll();
        return employeeMapper.toResponseList(employees);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse findById(int id) {
        Employee employee = getEmployeeOrThrow(id);
        return employeeMapper.toResponse(employee);
    }

    @Override
    @Transactional
    public EmployeeResponse create(EmployeeCreateRequest request) {
        Employee employee = employeeMapper.toEntity(request);
        Employee savedEmployee = employeeDAO.save(employee);
        return employeeMapper.toResponse(savedEmployee);
    }

    @Override
    @Transactional
    public EmployeeResponse update(int id, EmployeeUpdateRequest request) {
        Employee existingEmployee = getEmployeeOrThrow(id);
        employeeMapper.updateEntity(existingEmployee, request);
        Employee updatedEmployee = employeeDAO.save(existingEmployee);
        return employeeMapper.toResponse(updatedEmployee);
    }

    @Override
    @Transactional
    public EmployeeResponse patch(int id, EmployeePatchRequest request) {
        if (request == null || request.isEmpty()) {
            throw new IllegalArgumentException("Debe enviarse al menos un campo para actualizar");
        }

        Employee existingEmployee = getEmployeeOrThrow(id);
        employeeMapper.patchEntity(existingEmployee, request);
        Employee patchedEmployee = employeeDAO.save(existingEmployee);
        return employeeMapper.toResponse(patchedEmployee);
    }

    @Override
    @Transactional
    public void deleteById(int id) {
        Employee existingEmployee = getEmployeeOrThrow(id);
        employeeDAO.delete(existingEmployee);
    }

    private Employee getEmployeeOrThrow(int id) {
        return employeeDAO.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }
}
```

---

## 5. Capa REST Controller (Punto de entrada HTTP)

El controlador es un **adaptador del protocolo HTTP**. No sabe nada sobre entidades JPA, `EntityManager`, ni cómo se mapean los datos internamente.

### Responsabilidades principales

- Exponer las rutas REST y mapear los verbos HTTP (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`).
- Activar la validación automática de los DTOs con `@Valid`.
- Delegar la ejecución al `EmployeeService`.
- Devolver los códigos de estado HTTP semánticamente correctos mediante `ResponseEntity`:
  - `200 OK` en consultas (`GET`) y actualizaciones (`PUT`, `PATCH`).
  - `201 Created` (con cabecera `Location`) al crear un recurso (`POST`).
  - `204 No Content` al eliminar un recurso (`DELETE`).

```java
package com.ejemplo.empleados.controller;

import com.ejemplo.empleados.dto.EmployeeCreateRequest;
import com.ejemplo.empleados.dto.EmployeePatchRequest;
import com.ejemplo.empleados.dto.EmployeeResponse;
import com.ejemplo.empleados.dto.EmployeeUpdateRequest;
import com.ejemplo.empleados.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeRestController {

    private final EmployeeService employeeService;

    public EmployeeRestController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // 1. GET (Listar todos) -> 200 OK
    @GetMapping
    public ResponseEntity<List<EmployeeResponse>> findAll() {
        return ResponseEntity.ok(employeeService.findAll());
    }

    // 2. GET (Obtener por ID) -> 200 OK
    @GetMapping("/{employeeId}")
    public ResponseEntity<EmployeeResponse> findById(@PathVariable int employeeId) {
        return ResponseEntity.ok(employeeService.findById(employeeId));
    }

    // 3. POST (Crear nuevo) -> 201 Created + Location header
    @PostMapping
    public ResponseEntity<EmployeeResponse> create(@Valid @RequestBody EmployeeCreateRequest request) {
        EmployeeResponse created = employeeService.create(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    // 4. PUT (Actualización completa) -> 200 OK
    @PutMapping("/{employeeId}")
    public ResponseEntity<EmployeeResponse> update(
            @PathVariable int employeeId,
            @Valid @RequestBody EmployeeUpdateRequest request
    ) {
        return ResponseEntity.ok(employeeService.update(employeeId, request));
    }

    // 5. PATCH (Actualización parcial) -> 200 OK
    @PatchMapping("/{employeeId}")
    public ResponseEntity<EmployeeResponse> patch(
            @PathVariable int employeeId,
            @Valid @RequestBody EmployeePatchRequest request
    ) {
        return ResponseEntity.ok(employeeService.patch(employeeId, request));
    }

    // 6. DELETE (Eliminar) -> 204 No Content
    @DeleteMapping("/{employeeId}")
    public ResponseEntity<Void> delete(@PathVariable int employeeId) {
        employeeService.deleteById(employeeId);
        return ResponseEntity.noContent().build();
    }
}
```

---

## Resumen del flujo CRUD completo

| Método HTTP | Ruta | DTO Entrada | DTO Salida | Código HTTP |
|---|---|---|---|---|
| `GET` | `/api/employees` | — | `List<EmployeeResponse>` | `200 OK` |
| `GET` | `/api/employees/{id}` | — | `EmployeeResponse` | `200 OK` |
| `POST` | `/api/employees` | `EmployeeCreateRequest` | `EmployeeResponse` | `201 Created` |
| `PUT` | `/api/employees/{id}` | `EmployeeUpdateRequest` | `EmployeeResponse` | `200 OK` |
| `PATCH` | `/api/employees/{id}` | `EmployeePatchRequest` | `EmployeeResponse` | `200 OK` |
| `DELETE` | `/api/employees/{id}` | — | — | `204 No Content` |

---

## Ventajas obtenidas con esta arquitectura

1. **Desacoplamiento total:** Cambiar el nombre de una columna o añadir campos internos en `Employee` (por ejemplo, `passwordHash` o `createdAt`) no afecta al contrato JSON de la API.
2. **Seguridad por diseño:** Al usar `EmployeeCreateRequest` o `EmployeePatchRequest` en lugar de recibir la entidad o un `Map<String, Object>`, el cliente nunca puede inyectar ni sobrescribir el `id` ni campos protegidos.
3. **Contratos claros por operación:** Cada verbo HTTP expresa exactamente qué campos son obligatorios (`POST`/`PUT`) y cuáles son opcionales (`PATCH`).
4. **Mantenibilidad y testabilidad:** Cada capa depende únicamente de interfaces o componentes específicos y recibe sus dependencias por constructor, lo que facilita las pruebas unitarias con *mocks* y la evolución del sistema.

---

## 6. Escalando a proyectos reales: buenas prácticas para evitar código repetitivo

El ejemplo anterior es ideal para entender las responsabilidades de cada capa paso a paso. Sin embargo, en un proyecto real con decenas de entidades, **no** se debe replicar mecánicamente `DAO` + `DAOImpl` + `Mapper` + 4 `DTOs` + `Service` + `ServiceImpl` por cada tabla de la base de datos. Hacer eso 1:1 genera mucho código repetitivo (*boilerplate*) y suele indicar que la API está demasiado acoplada al esquema relacional.

La práctica estándar en proyectos profesionales con Spring Boot es **diseñar por recursos o agregados de negocio** y apoyarse en herramientas del ecosistema para eliminar el código mecánico.

### 6.1. Diseñar por agregado o recurso, no por tabla

No todas las entidades `@Entity` necesitan su propia API ni su propio `DAO`:

- **Entidades raíz (*Aggregate Roots*):** Por ejemplo, `Order`, `Customer`, `Employee`. Tienen `Controller`, `Service` y acceso a datos propios.
- **Entidades dependientes o de detalle:** Por ejemplo, `OrderItem`, `InvoiceLine`, `Address`. Normalmente se persisten en cascada (`CascadeType.ALL`) a través de su entidad padre (`Order`) y se representan como DTOs anidados dentro de `OrderResponse` o `OrderRequest`, sin necesidad de un `OrderItemDAO` ni un `OrderItemController`.

### 6.2. Capa DAO: evitar `DAOImpl` manuales cuando el CRUD es estándar

Si no tienes una restricción explícita de usar `EntityManager` a mano, existen dos formas principales de evitar repetir `findAll`, `findById`, `save` y `delete`:

#### Opción recomendada: Spring Data JPA (`JpaRepository`)

En la gran mayoría de proyectos con Spring Boot, la capa de acceso a datos se reduce a una interfaz que extiende `JpaRepository` (o `ListCrudRepository`):

```java
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
    Optional<Employee> findByEmail(String email);
}
```

Spring Data JPA genera la implementación en tiempo de ejecución, traduce excepciones y ofrece paginación (`Pageable`), ordenación y consultas derivadas sin escribir una sola línea de `DAOImpl`. Si en algún caso puntual necesitas `EntityManager` (por ejemplo, consultas dinámicas con `CriteriaBuilder` o operaciones *batch*), puedes añadir un fragmento *custom* solo para ese repositorio.

#### Alternativa si debes usar `EntityManager` puro: `BaseJpaDAO<T, ID>`

Si la arquitectura del proyecto exige trabajar directamente con `EntityManager` sin Spring Data JPA, la buena práctica es extraer las operaciones comunes a una clase base genérica:

```java
public abstract class BaseJpaDAO<T, ID> {

    protected final EntityManager entityManager;
    private final Class<T> entityClass;

    protected BaseJpaDAO(EntityManager entityManager, Class<T> entityClass) {
        this.entityManager = entityManager;
        this.entityClass = entityClass;
    }

    public Optional<T> findById(ID id) {
        return Optional.ofNullable(entityManager.find(entityClass, id));
    }

    public List<T> findAll() {
        String jpql = "SELECT e FROM " + entityClass.getSimpleName() + " e";
        return entityManager.createQuery(jpql, entityClass).getResultList();
    }

    public T save(T entity) {
        return entityManager.merge(entity);
    }

    public void delete(T entity) {
        T managed = entityManager.contains(entity) ? entity : entityManager.merge(entity);
        entityManager.remove(managed);
    }
}
```

De este modo, cada DAO concreto hereda el CRUD base y declara únicamente sus consultas específicas de negocio.

### 6.3. Capa Mapper con MapStruct: ¿necesito un Mapper por cada recurso que expongo?

En proyectos reales en Java se suele utilizar **MapStruct** en lugar de mappers manuales. MapStruct es un procesador de anotaciones que **genera el código de mapeo en tiempo de compilación** (sin reflexión en tiempo de ejecución, con rendimiento equivalente al código escrito a mano y errores detectados al compilar).

**Respuesta directa:** **Sí, lo habitual es definir una interfaz `@Mapper` por cada recurso o agregado principal que expones** (por ejemplo, `EmployeeMapper`, `OrderMapper`, `CustomerMapper`), porque cada recurso tiene sus propios DTOs y reglas de transformación.

Sin embargo, eso **no** implica repetir código ni crear un mapper por cada tabla secundaria:

1. **Solo declaras firmas de métodos (sin implementación):**
   Si una entidad tiene 20 o 30 campos con el mismo nombre que el DTO, en la interfaz solo escribes la firma (`EmployeeResponse toResponse(Employee employee);`). MapStruct genera toda la implementación (`EmployeeMapperImpl`) al compilar.

2. **Configuración centralizada con `@MapperConfig`:**
   Para no repetir atributos como `componentModel = "spring"` o las políticas de campos no mapeados en cada recurso, se define una configuración compartida:

   ```java
   @MapperConfig(
           componentModel = MappingConstants.ComponentModel.SPRING,
           unmappedTargetPolicy = ReportingPolicy.IGNORE
   )
   public interface CentralMapperConfig {
   }
   ```

   Cada mapper de recurso simplemente la referencia:

   ```java
   @Mapper(config = CentralMapperConfig.class)
   public interface EmployeeMapper {

       Employee toEntity(EmployeeCreateRequest request);

       EmployeeResponse toResponse(Employee employee);

       List<EmployeeResponse> toResponseList(List<Employee> employees);

       void updateEntity(@MappingTarget Employee target, EmployeeUpdateRequest request);

       @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
       void patchEntity(@MappingTarget Employee target, EmployeePatchRequest request);
   }
   ```

3. **Sub-entidades dentro del mismo agregado (`uses` o métodos internos):**
   Si `Order` tiene una lista de `OrderItem`, no necesitas exponer un recurso `OrderItem` ni crear un `OrderItemController`. Puedes declarar el mapeo de `OrderItem -> OrderItemResponse` dentro del mismo `OrderMapper`, o componer mappers con `@Mapper(config = CentralMapperConfig.class, uses = {OrderItemMapper.class})`.

4. **Interfaz base genérica (`BaseMapper`) opcional:**
   Si varios recursos comparten exactamente la misma estructura de métodos CRUD (`toResponse`, `toResponseList`, `toEntity`), puedes definir una interfaz genérica `BaseMapper<E, REQ, RES>` y hacer que `EmployeeMapper extends BaseMapper<Employee, EmployeeRequest, EmployeeResponse>`. Aun así, cada recurso mantiene su propia interfaz anotada con `@Mapper` para que MapStruct genere el bean de Spring correspondiente y puedas añadir anotaciones `@Mapping` específicas cuando haga falta.

5. **Cuándo prescindir de MapStruct:**
   En entidades muy pequeñas (3-4 campos) sin reglas de transformación, o cuando devuelves proyecciones directas desde la base de datos en lecturas (`GET`), también es válido usar un método de fábrica estático en el propio `record` (por ejemplo, `EmployeeResponse.from(employee)`) para no crear una interfaz adicional innecesaria.

### 6.4. Capa DTO: reducir variantes y usar proyecciones

- **Unificar `Create` y `Update` cuando coinciden:** Si `POST` y `PUT` reciben exactamente los mismos campos y validaciones (como ocurre en el ejemplo de `Employee`), no hace falta duplicar `EmployeeCreateRequest` y `EmployeeUpdateRequest`; basta con un único `EmployeeRequest` (o `EmployeeSaveRequest`). Sepáralos únicamente cuando sus campos o reglas de validación difieran realmente.
- **Usar `record` de Java:** Elimina *getters*, constructores, `equals`, `hashCode` y `toString`.
- **Proyecciones directas en consultas de lectura (`GET`):** Para listados, reportes o búsquedas paginadas, no siempre es necesario cargar la entidad `@Entity` completa en el contexto de persistencia y luego mapearla. Puedes proyectar directamente al DTO desde JPQL:

```java
TypedQuery<EmployeeResponse> query = entityManager.createQuery("""
        SELECT new com.ejemplo.empleados.dto.EmployeeResponse(
            e.id, e.firstName, e.lastName, e.email
        )
        FROM Employee e
        ORDER BY e.id ASC
        """, EmployeeResponse.class);
```

Esto mejora el rendimiento en lectura y evita pasar por el `Mapper` en endpoints de consulta.

### 6.5. Capa Service: ¿siempre hace falta interfaz + `Impl`?

En la mayoría de aplicaciones Spring Boot modernas, **crear una interfaz `XService` con una única implementación `XServiceImpl` por cada entidad no aporta beneficios reales** y duplica cada firma de método. Es buena práctica definir una interfaz en el servicio únicamente cuando:

- Existen múltiples implementaciones reales (por ejemplo, distintas estrategias de pago o integraciones con proveedores externos).
- Necesitas desacoplar módulos grandes (arquitectura hexagonal / puertos y adaptadores).

Si solo hay una implementación, una clase `@Service` concreta (o servicios orientados a casos de uso) es más limpia y fácil de mantener.

### 6.6. Resumen práctico: enfoque didáctico vs. producción

| Capa | Enfoque didáctico (`EntityManager` puro) | Enfoque recomendado en producción |
|---|---|---|
| **Persistencia** | `DAO` + `DAOImpl` por entidad | `JpaRepository` (Spring Data JPA) o `BaseJpaDAO<T, ID>` si usas `EntityManager` |
| **Mapeo** | Clase `@Component` manual | **MapStruct** (`@Mapper` por recurso con `@MapperConfig` compartida) |
| **DTOs** | 1 `record` por cada verbo HTTP | `record` unificados (`Request` / `Response` / `Patch`) + proyecciones en lectura |
| **Servicios** | Interfaz + `Impl` siempre | Clase `@Service` directa (interfaz solo si hay múltiples implementaciones) |

---

## 7. Combinando `JpaRepository` y `EntityManager` en un mismo proyecto

En proyectos reales es muy común querer **la productividad de `JpaRepository`** para el 80-90 % de las operaciones (CRUD, paginación, búsquedas simples) y, al mismo tiempo, **la potencia y control de `EntityManager`** para el 10-20 % restante (filtros dinámicos, consultas complejas, proyecciones DTO a medida o procesamiento por lotes).

La mejor forma de combinarlos **no** es inyectar `EntityManager` dentro del `@Service` (eso rompe la separación de capas) ni duplicar repositorios innecesariamente. La solución estándar de Spring Data JPA es el **patrón de fragmento personalizado (*Custom Repository Fragment*)**.

### 7.1. Arquitectura visual: patrón *Custom Repository Fragment*

La idea central es que el `@Service` interactúe con **una única interfaz** (`EmployeeRepository`), sin saber qué métodos los resuelve Spring Data JPA automáticamente y cuáles están programados a mano con `EntityManager`.

```text
┌─────────────────────────────────────────────────────────────────────────┐
│                         Capa Service (@Service)                         │
│                                                                         │
│   EmployeeService  ──(inyecta solo una dependencia)──▶ EmployeeRepository│
└────────────────────────────────────┬────────────────────────────────────┘
                                     │
                                     ▼
┌─────────────────────────────────────────────────────────────────────────┐
│             EmployeeRepository (interfaz única expuesta)                │
│                                                                         │
│   extends JpaRepository<Employee, Integer>, EmployeeRepositoryCustom    │
└───────────────────┬─────────────────────────────────┬───────────────────┘
                    │                                 │
      (métodos CRUD estándar)           (métodos complejos a medida)
                    │                                 │
                    ▼                                 ▼
┌───────────────────────────────────┐ ┌───────────────────────────────────┐
│  SimpleJpaRepository (Automático) │ │   EmployeeRepositoryCustomImpl    │
│                                   │ │                                   │
│  • findAll() / findAll(Pageable)  │ │  • searchByFilters(...)           │
│  • findById(id)                   │ │  • bulkInsert(...)                │
│  • save(entity)                   │ │  • consultas con CriteriaBuilder  │
│  • deleteById(id)                 │ │  • proyecciones DTO complejas     │
│  • findByEmail(...)               │ │                                   │
│                                   │ │  [Usa EntityManager directamente] │
└───────────────────┬───────────────┘ └─────────────────┬─────────────────┘
                    │                                   │
                    └─────────────────┬─────────────────┘
                                      ▼
                        ┌───────────────────────────┐
                        │   Base de datos (MariaDB) │
                        └───────────────────────────┘
```

#### ¿Cómo funciona en tiempo de ejecución?

Cuando arranca la aplicación, Spring Data JPA detecta que `EmployeeRepository` hereda de `EmployeeRepositoryCustom`, busca automáticamente una clase llamada **`EmployeeRepositoryCustomImpl`** (por convención, el sufijo `Impl` sobre el nombre del fragmento) y construye un **proxy único** que redirige cada llamada al destino correcto:

```text
Llamada desde el Service                          Destino real en el Proxy
────────────────────────                          ──────────────────────────
repository.findById(1)            ─────────────▶  SimpleJpaRepository (Spring Data)
repository.save(employee)         ─────────────▶  SimpleJpaRepository (Spring Data)
repository.findByEmail("a@b.com") ─────────────▶  Query derivada (Spring Data)
repository.searchByFilters(...)   ─────────────▶  EmployeeRepositoryCustomImpl (EntityManager)
```

> **Nota importante:** En Spring Boot / Spring Data JPA moderno, la implementación personalizada **no** debe anotarse con `@Repository` si solo quieres que forme parte del fragmento, aunque en la práctica lo más importante es respetar la convención de nombres: `<NombreFragmento>Impl` (por ejemplo, `EmployeeRepositoryCustom` → `EmployeeRepositoryCustomImpl`).

---

### 7.2. Implementación paso a paso

Siguiendo el mismo recurso `Employee`, así se estructura la combinación de ambos mundos:

```text
com.ejemplo.empleados.repository
├── EmployeeRepository.java              <-- Interfaz principal (la única que ve el Service)
├── EmployeeRepositoryCustom.java        <-- Contrato de métodos personalizados
└── EmployeeRepositoryCustomImpl.java    <-- Implementación con EntityManager
```

#### Paso 1: Definir el fragmento personalizado (`EmployeeRepositoryCustom`)

Aquí declaras únicamente las operaciones que requieren flexibilidad extra (por ejemplo, una búsqueda dinámica con filtros opcionales que devuelve directamente un DTO o una lista paginada):

```java
package com.ejemplo.empleados.repository;

import com.ejemplo.empleados.dto.EmployeeResponse;

import java.util.List;

public interface EmployeeRepositoryCustom {

    List<EmployeeResponse> searchByFilters(String firstName, String lastName, String emailDomain);
}
```

#### Paso 2: Implementar el fragmento con `EntityManager` (`EmployeeRepositoryCustomImpl`)

En esta clase tienes acceso total a `EntityManager`, `CriteriaBuilder`, SQL nativo, `flush()`, `clear()`, etc.:

```java
package com.ejemplo.empleados.repository;

import com.ejemplo.empleados.dto.EmployeeResponse;
import com.ejemplo.empleados.entity.Employee;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import java.util.ArrayList;
import java.util.List;

public class EmployeeRepositoryCustomImpl implements EmployeeRepositoryCustom {

    private final EntityManager entityManager;

    public EmployeeRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<EmployeeResponse> searchByFilters(String firstName, String lastName, String emailDomain) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<EmployeeResponse> query = cb.createQuery(EmployeeResponse.class);
        Root<Employee> root = query.from(Employee.class);

        // Proyección directa a DTO (record) sin cargar entidades completas
        query.select(cb.construct(
                EmployeeResponse.class,
                root.get("id"),
                root.get("firstName"),
                root.get("lastName"),
                root.get("email")
        ));

        List<Predicate> predicates = new ArrayList<>();

        if (firstName != null && !firstName.isBlank()) {
            predicates.add(cb.like(cb.lower(root.get("firstName")), "%" + firstName.toLowerCase() + "%"));
        }
        if (lastName != null && !lastName.isBlank()) {
            predicates.add(cb.like(cb.lower(root.get("lastName")), "%" + lastName.toLowerCase() + "%"));
        }
        if (emailDomain != null && !emailDomain.isBlank()) {
            predicates.add(cb.like(cb.lower(root.get("email")), "%@" + emailDomain.toLowerCase()));
        }

        query.where(predicates.toArray(Predicate[]::new));
        query.orderBy(cb.asc(root.get("id")));

        return entityManager.createQuery(query).getResultList();
    }
}
```

#### Paso 3: Combinar ambos en `EmployeeRepository`

La interfaz principal hereda de `JpaRepository` **y** de `EmployeeRepositoryCustom`:

```java
package com.ejemplo.empleados.repository;

import com.ejemplo.empleados.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeRepository
        extends JpaRepository<Employee, Integer>, EmployeeRepositoryCustom {

    // Consulta derivada generada automáticamente por Spring Data JPA
    Optional<Employee> findByEmail(String email);
}
```

#### Paso 4: Consumir todo de forma transparente desde el `Service`

El servicio solo inyecta `EmployeeRepository`. Para él es completamente transparente qué método viene de `JpaRepository` y cuál de `EntityManager`:

```java
package com.ejemplo.empleados.service;

import com.ejemplo.empleados.dto.EmployeeCreateRequest;
import com.ejemplo.empleados.dto.EmployeeResponse;
import com.ejemplo.empleados.entity.Employee;
import com.ejemplo.empleados.exception.EmployeeNotFoundException;
import com.ejemplo.empleados.mapper.EmployeeMapper;
import com.ejemplo.empleados.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;

    public EmployeeService(EmployeeRepository employeeRepository, EmployeeMapper employeeMapper) {
        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findById(int id) {
        // Resuelto automáticamente por JpaRepository
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
        return employeeMapper.toResponse(employee);
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> search(String firstName, String lastName, String emailDomain) {
        // Resuelto por EmployeeRepositoryCustomImpl usando EntityManager + CriteriaBuilder
        return employeeRepository.searchByFilters(firstName, lastName, emailDomain);
    }

    @Transactional
    public EmployeeResponse create(EmployeeCreateRequest request) {
        // Resuelto automáticamente por JpaRepository
        Employee saved = employeeRepository.save(employeeMapper.toEntity(request));
        return employeeMapper.toResponse(saved);
    }
}
```

---

### 7.3. Alternativa para reportes pesados: separar `Repository` de `QueryDAO`

Cuando las consultas de lectura no pertenecen a una única entidad (por ejemplo, un *dashboard* que cruza `Employee`, `Department`, `Payroll` y `Project`), forzarlos dentro de `EmployeeRepositoryCustom` puede ensuciar el repositorio de la entidad.

En esos casos se aplica una separación sencilla (**CQRS ligero**):

```text
                   ┌──▶ EmployeeRepository (JpaRepository) ──▶ Escritura y CRUD de Employee
EmployeeService ───┤
                   └──▶ EmployeeReportDAO (EntityManager)  ──▶ Consultas analíticas / JOINs complejos -> DTO
```

- **Usa *Custom Repository Fragment*** cuando la operación personalizada pertenece claramente al agregado/entidad (filtros dinámicos sobre `Employee`, *batch insert/update* de `Employee`).
- **Usa un `QueryDAO` independiente con `EntityManager`** cuando la consulta cruza múltiples agregados para construir reportes o vistas de solo lectura.

---

### 7.4. Guía rápida: ¿cuándo usar `JpaRepository` y cuándo `EntityManager`?

| Necesidad | Herramienta recomendada | Motivo |
|---|---|---|
| CRUD básico (`findById`, `save`, `delete`) | `JpaRepository` | Cero código manual y paginación/ordenación integrada (`Pageable`). |
| Búsquedas simples por 1-2 campos | `JpaRepository` (métodos derivados o `@Query`) | Se resuelve con una firma de método (`findByEmail`). |
| Filtros dinámicos con muchos parámetros opcionales | `EntityManager` (`CriteriaBuilder`) | Evita decenas de `@Query` combinatorias o JPQL concatenado con `null`. |
| Proyecciones DTO complejas o SQL nativo avanzado | `EntityManager` | Control total de la consulta, funciones específicas de MariaDB y rendimiento. |
| Inserciones/actualizaciones masivas (*batch*) | `EntityManager` (`persist`, `flush`, `clear`) | Controla el tamaño del contexto de persistencia para no saturar la memoria. |
