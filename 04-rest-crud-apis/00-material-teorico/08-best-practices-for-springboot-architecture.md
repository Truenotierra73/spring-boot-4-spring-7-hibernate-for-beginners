# Buenas prácticas para la arquitectura en capas con Spring Boot

Una forma sencilla y mantenible de organizar una API en Spring Boot es separar las responsabilidades en capas. En una aplicación típica, la petición atraviesa la capa de presentación, la capa de servicio y la capa de acceso a datos; la respuesta vuelve en sentido contrario.

```text
Cliente HTTP → Controlador (@RestController) → Servicio (@Service) → Repositorio/DAO (@Repository) → Base de datos
```

Cada capa debe depender de las abstracciones de la capa inmediatamente inferior, no de detalles internos de capas más profundas. Esta separación facilita las pruebas, el mantenimiento y la evolución del sistema.

## 1. Capa de presentación: `@RestController`

La capa de presentación recibe las solicitudes HTTP y expone los recursos de la API. En Spring, `@RestController` identifica una clase como componente web cuyos métodos procesan solicitudes y cuyos valores de retorno se escriben directamente en el cuerpo de la respuesta, normalmente serializados como JSON.

`@RestController` combina `@Controller` y `@ResponseBody`. Spring detecta la clase mediante el escaneo de componentes y registra sus métodos anotados con mappings como `@GetMapping`, `@PostMapping`, `@PutMapping` y `@DeleteMapping` como manejadores de rutas.

### Responsabilidades principales

- Definir rutas y métodos HTTP, y traducir la entrada HTTP a parámetros o DTO (objetos de transferencia de datos).
- Validar la forma de la entrada, por ejemplo con `@Valid` y restricciones de Bean Validation.
- Delegar los casos de uso a la capa de servicio.
- Devolver DTO y códigos de estado HTTP adecuados, sin exponer entidades de persistencia como contrato de la API.
- Traducir errores a respuestas HTTP coherentes, preferentemente mediante un manejador global con `@RestControllerAdvice`.

### De lo simple a lo complejo

En un endpoint sencillo, el controlador puede recibir un identificador, llamar a un método del servicio y devolver el resultado. A medida que crece la API, debe seguir siendo un adaptador del protocolo HTTP: no debe contener reglas de negocio, consultas a la base de datos ni coordinación compleja de operaciones.

Por ejemplo, decidir si un pedido puede cancelarse es una regla de negocio y corresponde al servicio. Convertir una petición JSON en un DTO, comprobar que sus campos tengan un formato aceptable y responder con `404 Not Found` o `201 Created` sí forma parte de la frontera HTTP.

## 2. Capa de servicio: `@Service`

La capa de servicio implementa y coordina los casos de uso de la aplicación. `@Service` es una especialización de `@Component`: marca una clase como componente gestionado por el contenedor de Spring y comunica que su propósito es ofrecer lógica de servicio.

La anotación permite que Spring detecte la clase durante el escaneo de componentes e inyecte sus dependencias. Por sí sola, `@Service` no añade automáticamente transacciones ni lógica de negocio; esas conductas deben implementarse o configurarse explícitamente. Por ejemplo, `@Transactional` puede definir límites transaccionales cuando corresponde.

### Responsabilidades principales

- Aplicar las reglas de negocio y proteger las invariantes del dominio.
- Coordinar las operaciones necesarias para completar un caso de uso, colaborando con uno o varios repositorios y, cuando proceda, con otros servicios.
- Definir límites de transacción de acuerdo con la operación, habitualmente en el método de servicio que representa el caso de uso.
- Aplicar decisiones de negocio, como comprobar permisos de dominio, disponibilidad, límites o transiciones válidas de estado.
- Devolver resultados apropiados a la capa de presentación sin acoplar la lógica al protocolo HTTP.

### De lo simple a lo complejo

En un caso sencillo, un servicio puede delegar una búsqueda a un repositorio. En un caso más elaborado, puede validar una operación, cargar varias entidades, aplicar reglas, guardar cambios de forma transaccional y emitir un evento de dominio.

El servicio no debería convertirse en un contenedor de código sin cohesión. Conviene organizar las operaciones alrededor de casos de uso claros, mantener los métodos enfocados y extraer colaboradores cuando una responsabilidad tenga entidad propia. Evita trasladar al servicio detalles de presentación (por ejemplo, construir respuestas HTTP) o detalles de persistencia (por ejemplo, escribir consultas SQL directamente) que corresponden a otras capas.

## 3. Capa de acceso a datos: `@Repository`

La capa de acceso a datos encapsula la comunicación con la fuente de datos. En Spring, `@Repository` marca una clase como componente de persistencia gestionado por el contenedor y permite la traducción de excepciones de acceso a datos específicas de la tecnología a la jerarquía de excepciones de Spring (`DataAccessException`).

En aplicaciones con Spring Data, las interfaces de repositorio suelen extender interfaces como `JpaRepository`. Spring Data crea la implementación en tiempo de ejecución, por lo que normalmente no es necesario escribir una clase ni añadir `@Repository` a cada interfaz: la infraestructura registra esos repositorios automáticamente.

### Responsabilidades principales

- Consultar, insertar, actualizar y eliminar datos mediante el mecanismo de persistencia elegido (por ejemplo, JPA/Hibernate).
- Encapsular consultas y criterios de acceso a datos, proporcionando métodos con nombres claros o consultas explícitas cuando se necesiten.
- Mapear y recuperar entidades de persistencia, manteniendo el conocimiento de la base de datos en esta capa.
- Informar de resultados de persistencia y propagar excepciones; no decidir reglas de negocio ni construir respuestas HTTP.

### De lo simple a lo complejo

Para operaciones CRUD sencillas, un repositorio de Spring Data puede proporcionar métodos como `findById`, `save` y `delete`. Para búsquedas más complejas se pueden definir métodos derivados, consultas JPQL/SQL o implementaciones personalizadas, manteniendo las consultas encapsuladas en la capa de datos.

El repositorio no debería decidir, por ejemplo, si un usuario tiene permiso de negocio para borrar un registro ni orquestar un flujo completo. Esas decisiones pertenecen al servicio. Su propósito es expresar cómo se accede a los datos, no por qué una operación está permitida.

## Flujo completo de un caso de uso

En una solicitud para crear un recurso, el flujo puede ser:

1. El controlador recibe la solicitud HTTP, valida su estructura y convierte la entrada a un DTO.
2. El controlador invoca un método de servicio que representa el caso de uso.
3. El servicio aplica las reglas de negocio y coordina el trabajo necesario.
4. El servicio solicita al repositorio guardar o consultar entidades.
5. El repositorio interactúa con la base de datos y devuelve el resultado.
6. El servicio devuelve un resultado de aplicación; el controlador lo transforma en la respuesta HTTP apropiada.

## Ejemplo esquemático

```java
@RestController
@RequestMapping("/api/productos")
class ProductoController {
    private final ProductoService productoService;

    ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping("/{id}")
    ProductoDto obtenerPorId(@PathVariable Long id) {
        return productoService.obtenerPorId(id);
    }
}

@Service
class ProductoService {
    private final ProductoRepository productoRepository;

    ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    ProductoDto obtenerPorId(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ProductoNoEncontradoException(id));
        return ProductoDto.desde(producto);
    }
}

interface ProductoRepository extends JpaRepository<Producto, Long> {
}
```

El ejemplo es ilustrativo: los tipos de dominio, DTO y excepciones se definen según la aplicación. El servicio determina qué hacer cuando el producto no existe; el controlador mantiene el foco en HTTP, y el repositorio en persistencia.

## Reglas prácticas de diseño

- Mantén cada capa enfocada en su responsabilidad y evita saltarte capas (por ejemplo, que un controlador inyecte directamente un repositorio).
- Usa inyección por constructor para hacer explícitas las dependencias y facilitar las pruebas.
- Define contratos de API con DTO, en lugar de exponer entidades JPA directamente.
- Mantén las reglas de negocio en servicios o en el modelo de dominio, no en controladores ni consultas de repositorio.
- Delimita transacciones alrededor de operaciones de negocio coherentes; no añadas `@Transactional` indiscriminadamente.
- Prueba cada nivel en el alcance adecuado: controlador para el contrato HTTP, servicio para reglas y coordinación, repositorio para consultas y persistencia.
- No añadas capas, interfaces o abstracciones sin una necesidad concreta; la separación debe reducir acoplamiento, no crear complejidad accidental.

## Resumen de las anotaciones

| Anotación | Capa / propósito | Función principal |
|---|---|---|
| `@RestController` | Presentación | Registra un controlador web y escribe los valores de retorno en el cuerpo de la respuesta. |
| `@Service` | Servicio | Registra un componente de Spring que representa lógica o casos de uso de la aplicación. |
| `@Repository` | Acceso a datos | Registra un componente de persistencia y habilita la traducción de excepciones de datos. |

Estas anotaciones expresan el rol de una clase y permiten que Spring la gestione como bean; no sustituyen el diseño de responsabilidades ni implementan por sí solas todas las conductas asociadas a cada capa.
