# SketchLog API

API REST para registrar, organizar y hacer seguimiento a proyectos de dibujo.
Proyecto trimestral - Ficha 3482404 - Armenia, Quindío.

## Tecnologías
- Java 17 + Spring Boot 3.3
- Spring Data JPA (Hibernate) para el mapeo objeto-relacional
- Spring Security + JWT (jjwt) para autenticación
- BCrypt para encriptar contraseñas
- Swagger (springdoc-openapi) para documentar la API
- H2 (por defecto) o MySQL

## Cómo ejecutarlo
1. Abrir la carpeta en IntelliJ (File > Open > seleccionar `pom.xml` > Open as Project).
2. Esperar a que Maven descargue las dependencias.
3. Ejecutar la clase `SketchlogApplication`.
4. La API queda en `http://localhost:8080`.

Por línea de comandos: `mvn spring-boot:run`

| Recurso | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Consola H2 | http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:file:./data/sketchlog`, usuario `sa`, sin contraseña) |

Para usar MySQL, cambia el bloque de base de datos en `src/main/resources/application.properties` (viene comentado).

## Estructura por capas
```
com.sketchlog
├── config        SecurityConfig (JWT, CORS, BCrypt) y OpenApiConfig (Swagger)
├── controller    Reciben las peticiones HTTP
├── service       Lógica de negocio
├── repository    Acceso a datos con JPA
├── entity        Usuario, Proyecto y EstadoProyecto
├── dto           Objetos de entrada y salida (con validaciones)
├── security      JwtService, JwtAuthFilter, CustomUserDetailsService
└── exception     Manejo global de errores
```

## Endpoints

| Método | Ruta | Descripción | ¿Token? | Requisito |
|---|---|---|---|---|
| POST | `/api/auth/register` | Registrar usuario | No | |
| POST | `/api/auth/login` | Iniciar sesión | No | |
| POST | `/api/proyectos` | Crear proyecto | Sí | RF01, RF05, RF06 |
| GET | `/api/proyectos` | Listar y filtrar | Sí | RF02, RF07 |
| GET | `/api/proyectos/{id}` | Ver detalle | Sí | RF02 |
| PUT | `/api/proyectos/{id}` | Editar / cambiar estado | Sí | RF03, RF06 |
| DELETE | `/api/proyectos/{id}` | Eliminar | Sí | RF04 |
| GET | `/api/estadisticas` | Estadísticas para gráficos | Sí | RF08, RF09 |

Filtros de `GET /api/proyectos` (todos opcionales y combinables):
`?categoria=Retrato&tecnica=Grafito&estado=TERMINADO&busqueda=gato`

Estados válidos: `PENDIENTE`, `EN_PROGRESO`, `TERMINADO`.

## Probar con Postman (o Talend API Tester)
1. Importar `postman/SketchLog.postman_collection.json`.
2. Ejecutar **Registro** y luego **Login**: el token se guarda solo en la variable `token`.
3. Las demás peticiones ya llevan el header `Authorization: Bearer {{token}}`.

En Swagger: hacer login, copiar el token, pulsar **Authorize** y pegarlo (sin escribir "Bearer").

### Ejemplo de proyecto
```json
{
  "nombre": "Retrato de mi gato",
  "categoria": "Retrato",
  "tecnica": "Grafito",
  "fecha": "2026-12-01",
  "estado": "EN_PROGRESO",
  "calificacion": 4,
  "descripcion": "Boceto inicial con sombreado suave"
}
```

## Cómo funciona la seguridad (para la sustentación)
1. **Registro:** la contraseña se encripta con BCrypt antes de guardarse; en la base de datos nunca queda en texto plano.
2. **Login:** `AuthenticationManager` compara la contraseña enviada con el hash guardado. Si coincide, `JwtService` genera un token firmado con HS256 que dura 24 horas.
3. **Peticiones protegidas:** el cliente envía `Authorization: Bearer <token>`. `JwtAuthFilter` lo valida y deja al usuario autenticado. Sin token válido, la API responde 401.
4. **Datos aislados:** cada proyecto pertenece a un usuario (`@ManyToOne`) y todas las consultas filtran por el usuario del token, así nadie ve proyectos ajenos.
5. **CORS:** configurado en `SecurityConfig` para que un frontend en otro origen pueda consumir la API.

## Mapeo JPA
- `Usuario` 1 ---- N `Proyecto` (`@ManyToOne` en Proyecto con `usuario_id`)
- El estado se guarda como texto con `@Enumerated(EnumType.STRING)`
- Las tablas se crean solas con `spring.jpa.hibernate.ddl-auto=update`
