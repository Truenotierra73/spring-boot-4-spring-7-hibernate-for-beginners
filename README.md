# Curso de Spring 7 y Spring Boot 4

Este repositorio contiene los ejemplos, ejercicios y proyectos desarrollados durante el curso de **Spring 7** y **Spring Boot 4**. El objetivo es proporcionar una guía práctica y estructurada para aprender los conceptos fundamentales y avanzados del desarrollo de aplicaciones empresariales con Java, utilizando las últimas versiones de Spring y Spring Boot.

## Estructura del repositorio

Cada carpeta corresponde a un módulo o sección del curso, abordando diferentes temáticas y características del ecosistema Spring. A continuación, se listan los módulos principales con sus respectivos enlaces:

- [01-spring-boot-quickstart](./01-spring-boot-quickstart/)
  - [01-spring-boot-demo](./01-spring-boot-quickstart/01-spring-boot-demo/): Introducción y primer proyecto con Spring Boot.
  - [02-dev-tools-demo](./01-spring-boot-quickstart/02-dev-tools-demo/): Uso de DevTools para mejorar la experiencia de desarrollo.
  - [03-actuator-demo](./01-spring-boot-quickstart/03-actuator-demo/): Monitorización y gestión con Spring Boot Actuator.
  - [04-actuator-security-demo](./01-spring-boot-quickstart/04-actuator-security-demo/): Seguridad en endpoints de Actuator.
  - [05-command-line-demo](./01-spring-boot-quickstart/05-command-line-demo/): Aplicaciones de línea de comandos con Spring Boot.
  - [06-properties-demo](./01-spring-boot-quickstart/06-properties-demo/): Gestión de propiedades y configuración.
- [02-spring-core](./02-spring-core/): Fundamentos del núcleo de Spring Framework.
  - [00-material-teorico](./02-spring-core/00-material-teorico/): Material teórico sobre conceptos clave de Spring Core.
    - [01-inversion-of-control.md](./02-spring-core/00-material-teorico/01-inversion-of-control.md): Inversión de control (IoC).
    - [02-dependency-injection.md](./02-spring-core/00-material-teorico/02-dependency-injection.md): Inyección de dependencias.
    - [03-component-scanning.md](./02-spring-core/00-material-teorico/03-component-scanning.md): Escaneo de componentes.
    - [04-qualifiers.md](./02-spring-core/00-material-teorico/04-qualifiers.md): Uso de qualifiers.
    - [05-primary-annotation.md](./02-spring-core/00-material-teorico/05-primary-annotation.md): Anotación @Primary.
    - [06-lazy-initialization.md](./02-spring-core/00-material-teorico/06-lazy-initialization.md): Inicialización perezosa.
    - [07-bean-scopes.md](./02-spring-core/00-material-teorico/07-bean-scopes.md): Alcances de los beans.
    - [08-bean-lifecycle.md](./02-spring-core/00-material-teorico/08-bean-lifecycle.md): Ciclo de vida de los beans.
    - [09-java-bean-config.md](./02-spring-core/00-material-teorico/09-java-bean-config.md): Configuración de beans con Java Config.
  - [01-constructor-injection](./02-spring-core/01-constructor-injection/): Inyección de dependencias por constructor.
  - [02-component-scanning](./02-spring-core/02-component-scanning/): Escaneo de componentes en Spring.
  - [03-setter-injection](./02-spring-core/03-setter-injection/): Inyección de dependencias por setter.
  - [04-qualifiers](./02-spring-core/04-qualifiers/): Uso de qualifiers en la inyección de dependencias.
  - [05-primary](./02-spring-core/05-primary/): Uso de la anotación @Primary.
  - [06-lazy-initialization](./02-spring-core/06-lazy-initialization/): Inicialización perezosa de beans.
  - [07-bean-scopes](./02-spring-core/07-bean-scopes/): Alcances de los beans en Spring.
  - [08-bean-lifecycle-methods](./02-spring-core/08-bean-lifecycle-methods/): Métodos de ciclo de vida de los beans.
  - [09-java-config-bean](./02-spring-core/09-java-config-bean/): Configuración de beans usando Java Config.
- [03-hibernate-jpa-crud](./03-hibernate-jpa-crud/): Persistencia con Hibernate y JPA, incluyendo operaciones CRUD.
  - [00-material-teorico](./03-hibernate-jpa-crud/00-material-teorico/): Material teórico sobre Hibernate, JPA y acceso a datos.
    - [01-hibernate-jpa.md](./03-hibernate-jpa-crud/00-material-teorico/01-hibernate-jpa.md): Introducción a Hibernate y JPA.
    - [02-command-line-runner.md](./03-hibernate-jpa-crud/00-material-teorico/02-command-line-runner.md): Uso de CommandLineRunner en aplicaciones Spring Boot.
    - [03-jpa-development-process.md](./03-hibernate-jpa-crud/00-material-teorico/03-jpa-development-process.md): Proceso de desarrollo con JPA.
    - [04-DAO.md](./03-hibernate-jpa-crud/00-material-teorico/04-DAO.md): Patrón DAO para encapsular el acceso a datos.
    - [05-jpa-entity-manager-and-introduction-to-jpa-repository.md](./03-hibernate-jpa-crud/00-material-teorico/05-jpa-entity-manager-and-introduction-to-jpa-repository.md): EntityManager e introducción a JPA Repository.
    - [06-jpa-entity-manager-crud-apps.md](./03-hibernate-jpa-crud/00-material-teorico/06-jpa-entity-manager-crud-apps.md): Aplicaciones CRUD con EntityManager.
  - [00-starter-sql-scripts](./03-hibernate-jpa-crud/00-starter-sql-scripts/): Scripts SQL iniciales para preparar usuarios y base de datos.
    - [01-create-user.sql](./03-hibernate-jpa-crud/00-starter-sql-scripts/01-create-user.sql): Script para crear usuario de base de datos.
    - [02-student-tracker.sql](./03-hibernate-jpa-crud/00-starter-sql-scripts/02-student-tracker.sql): Script para crear y poblar el esquema `student_tracker`.
  - [01-curddemo-student](./03-hibernate-jpa-crud/01-curddemo-student/): Ejemplo práctico de aplicación CRUD de estudiantes.
- [04-rest-crud-apis](./04-rest-crud-apis/): Desarrollo de APIs RESTful con Spring Boot y Spring MVC.
  - [00-material-teorico](./04-rest-crud-apis/00-material-teorico/): Material teórico sobre conceptos de APIs REST, JSON y arquitectura.
    - [01-general-concepts.md](./04-rest-crud-apis/00-material-teorico/01-general-concepts.md): Conceptos generales de API, REST y servicios web.
    - [01-general-concepts-bis.md](./04-rest-crud-apis/00-material-teorico/01-general-concepts-bis.md): Separación de capas y responsabilidades de clases en Spring Boot.
    - [02-JSON.md](./04-rest-crud-apis/00-material-teorico/02-JSON.md): Introducción y formato JSON.
    - [03-rest-http-basics.md](./04-rest-crud-apis/00-material-teorico/03-rest-http-basics.md): Fundamentos de REST sobre HTTP y métodos CRUD.
    - [04-json-jackson-data-binding.md](./04-rest-crud-apis/00-material-teorico/04-json-jackson-data-binding.md): Enlace de datos JSON con Jackson (Data Binding).
    - [05-path-variables.md](./04-rest-crud-apis/00-material-teorico/05-path-variables.md): Uso de Path Variables en endpoints REST.
    - [06-rest-exception-handling.md](./04-rest-crud-apis/00-material-teorico/06-rest-exception-handling.md): Manejo de excepciones en controladores REST.
    - [07-rest-global-exception-handling.md](./04-rest-crud-apis/00-material-teorico/07-rest-global-exception-handling.md): Manejo global de excepciones con @RestControllerAdvice.
    - [08-best-practices-for-springboot-architecture.md](./04-rest-crud-apis/00-material-teorico/08-best-practices-for-springboot-architecture.md): Buenas prácticas para la arquitectura en capas con Spring Boot.
    - [09-escalando-a-proyectos-reales.md](./04-rest-crud-apis/00-material-teorico/09-escalando-a-proyectos-reales.md): Implementación del patrón DTO en una arquitectura multicapa.
  - [01-spring-boot-rest-crud](./04-rest-crud-apis/01-spring-boot-rest-crud/): API REST básica con Spring Boot y manejo de excepciones con POJOs en memoria.
  - [02-spring-boot-employee-sql-script](./04-rest-crud-apis/02-spring-boot-employee-sql-script/): Scripts SQL para la base de datos `employee_directory`.
    - [employee-directory.sql](./04-rest-crud-apis/02-spring-boot-employee-sql-script/employee-directory.sql): Script de creación y población de la tabla `employee`.
  - [02-spring-boot-rest-crud-employee](./04-rest-crud-apis/02-spring-boot-rest-crud-employee/): API REST CRUD de empleados utilizando JPA EntityManager y DAO manual.
  - [03-spring-boot-rest-crud-employee-with-spring-data-jpa](./04-rest-crud-apis/03-spring-boot-rest-crud-employee-with-spring-data-jpa/): API REST CRUD de empleados refactorizada con Spring Data JPA.
  - [04-spring-boot-rest-crud-employee-with-spring-data-rest](./04-rest-crud-apis/04-spring-boot-rest-crud-employee-with-spring-data-rest/): Exposición automática de endpoints REST utilizando Spring Data REST.
  - [05-openapi-swagger-starter-projects-spring-data-jpa](./04-rest-crud-apis/05-openapi-swagger-starter-projects-spring-data-jpa/): Documentación de la API REST utilizando OpenAPI 3 y Swagger UI (Springdoc).

## Requisitos

- Java 25 o superior
- Maven

## Notas

- Cada módulo contiene su propio archivo `README.md` con instrucciones y detalles específicos.
- Se recomienda seguir el orden de los módulos para un mejor aprendizaje progresivo.

---

> **Autor:** Agustín Bollati
> 
> **Curso:** Spring 7 y Spring Boot 4 para principiantes
