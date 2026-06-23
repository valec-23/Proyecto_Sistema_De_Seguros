# Proyecto Aseguradora - Excepciones y Validaciones

Proyecto académico desarrollado con **Spring Boot MVC** y **Thymeleaf** para gestionar información básica de una aseguradora.

## Descripción

El sistema permite registrar y consultar datos relacionados con clientes y pólizas de seguros, aplicando validaciones y manejo de excepciones de negocio.

## Funcionalidades principales

- Registro de clientes mediante formularios web.
- Visualización de clientes en tablas dinámicas con Thymeleaf.
- Registro de pólizas de seguros.
- Visualización de pólizas registradas.
- Validaciones de datos ingresados.
- Manejo de excepciones personalizadas.

## Tecnologías utilizadas

- Java 21
- Spring Boot
- Spring MVC
- Thymeleaf
- Maven
- HTML y CSS básico

## Estructura del proyecto

```text
src/main/java/com/ups/proyecto_seguros
├── controller   # Controladores MVC
├── exception    # Excepciones personalizadas
├── model        # Clases del dominio
├── service      # Lógica y almacenamiento temporal
└── ProyectoSegurosApplication.java

src/main/resources/templates
├── index.html
├── clientes.html
├── cliente-formulario.html
├── polizas.html
└── poliza-formulario.html
```

## Cómo ejecutar el proyecto

Desde la carpeta principal del proyecto:

```bash
./mvnw spring-boot:run
```

En Windows también se puede usar:

```bash
mvnw.cmd spring-boot:run
```

Luego abrir en el navegador:

```text
http://localhost:8080
```

## Autor

Proyecto académico para la materia de Programación Orientada a Objetos con Java.
