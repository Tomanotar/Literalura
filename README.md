# 📚 LiterAlura - Catálogo de Libros

Bienvenido a **LiterAlura**, un catálogo de libros interactivo desarrollado en Java con Spring Boot. Este proyecto es la culminación del desafío final del programa Oracle Next Education (ONE) en colaboración con Alura Latam.

## 🚀 Descripción del Proyecto
LiterAlura es una robusta aplicación de consola que permite a los usuarios buscar libros a través de la API pública de **Gutendex**, analizar la respuesta JSON y guardar la información de manera persistente en una base de datos **PostgreSQL**. El sistema gestiona bases de datos relacionales, evita registros duplicados, vincula autores con sus respectivas obras y ofrece un menú interactivo para realizar diversas consultas estructuradas y análisis estadísticos.

## ✨ Funcionalidades
El menú interactivo permite al usuario:
1. **Buscar y guardar libros:** Integración web para buscar por título en Project Gutenberg.
2. **Listar libros registrados:** Muestra la biblioteca local completa.
3. **Listar autores registrados:** Muestra todos los autores guardados en la base de datos.
4. **Filtrar autores vivos:** Búsqueda dinámica ingresando un año específico.
5. **Filtrar libros por idioma:** Estadísticas y listado basado en el idioma original (ej: 'es', 'en').
6. **Top 10 Libros (Opcional):** Muestra los títulos más descargados usando *Derived Queries* de JPA.
7. **Estadísticas (Opcional):** Cálculos de promedios, máximos y mínimos de descargas utilizando `DoubleSummaryStatistics`.

## 🛠️ Tecnologías Utilizadas
* **Java 17+**
* **Spring Boot 3** (Spring Data JPA)
* **PostgreSQL** (Base de datos relacional)
* **Jackson** (Mapeo y deserialización de JSON a objetos Java)
* **HttpClient nativo de Java** (Para solicitudes web)
* **Maven** (Gestor de dependencias)

## ⚙️ Cómo ejecutar este proyecto localmente

1. **Clonar el repositorio:**
   ```bash
   git clone [https://github.com/TuUsuario/literalura.git](https://github.com/TuUsuario/literalura.git)

2. Configurar la base de datos:

Abre pgAdmin o tu cliente de PostgreSQL preferido.

Crea una base de datos vacía llamada literalura.

3. Configurar credenciales:

Abre el archivo src/main/resources/application.properties.

Actualiza el valor de spring.datasource.password con tu clave local de PostgreSQL.

4. Ejecutar la aplicación:

Abre el proyecto en tu IDE (recomendado IntelliJ IDEA).

Deja que Maven sincronice las dependencias automáticamente.

Ejecuta la clase principal DemoApplication (o LiteraluraApplication).

¡Interactúa con el menú directamente en la consola!