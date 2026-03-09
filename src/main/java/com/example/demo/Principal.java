package com.example.demo;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Principal {
    private Scanner teclado = new Scanner(System.in);
    private final String URL_BASE = "https://gutendex.com/books/?search=";

    // Conexión a la base de datos
    private LibroRepository libroRepository;
    private AutorRepository autorRepository;

    // Constructor
    public Principal(LibroRepository libroRepository, AutorRepository autorRepository) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
    }

    public void muestraElMenu() {
        var opcion = -1;
        while (opcion != 0) {
            var menu = """
                    \n***************************************************
                    📚 BIENVENIDO A LITERALURA 📚
                    
                    1 - Buscar libro por título (y guardar)
                    2 - Listar libros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos en un determinado año
                    5 - Listar libros por idioma
                    6 - Top 10 libros más descargados (Opcional)
                    7 - Estadísticas de la base de datos (Opcional)
                    0 - Salir
                    
                    Elija una opción:
                    ***************************************************
                    """;
            System.out.println(menu);
            try {
                opcion = Integer.parseInt(teclado.nextLine());
            } catch (NumberFormatException e) {
                opcion = -1;
            }

            switch (opcion) {
                case 1: buscarYGuardarLibro(); break;
                case 2: listarLibrosRegistrados(); break;
                case 3: listarAutoresRegistrados(); break;
                case 4: listarAutoresVivos(); break;
                case 5: listarLibrosPorIdioma(); break;
                case 6: top10Libros(); break; // ¡NUEVO!
                case 7: generarEstadisticas(); break; // ¡NUEVO!
                case 0: System.out.println("Cerrando la aplicación..."); break;
                default: System.out.println("Opción inválida.");
            }
        }
    }

    private void buscarYGuardarLibro() {
        System.out.println("Ingrese el nombre del libro que desea buscar:");
        var tituloLibro = teclado.nextLine();
        var json = consumoAPI(URL_BASE + tituloLibro.replace(" ", "+"));

        try {
            ObjectMapper mapper = new ObjectMapper();
            DatosResultados datos = mapper.readValue(json, DatosResultados.class);

            if (datos.resultados() != null && !datos.resultados().isEmpty()) {
                DatosLibro datosLibro = datos.resultados().get(0);

                // Verificamos si el autor ya existe en la Base de Datos
                DatosAutor datosAutor = datosLibro.autores().get(0);
                Autor autor = autorRepository.findByNombre(datosAutor.nombre())
                        .orElseGet(() -> {
                            Autor nuevoAutor = new Autor(datosAutor);
                            return autorRepository.save(nuevoAutor);
                        });

                // Creamos el libro y lo vinculamos al autor
                Libro libro = new Libro(datosLibro);
                libro.setAutor(autor);

                try {
                    libroRepository.save(libro);
                    System.out.println("\n✅ Libro guardado exitosamente: " + libro.getTitulo());
                } catch (Exception e) {
                    System.out.println("\n⚠️ El libro ya está registrado en la base de datos.");
                }

            } else {
                System.out.println("\nLibro no encontrado en la API.");
            }
        } catch (Exception e) {
            System.out.println("Error procesando los datos: " + e.getMessage());
        }
    }

    private void listarLibrosRegistrados() {
        List<Libro> libros = libroRepository.findAll();
        System.out.println("\n--- LIBROS REGISTRADOS ---");
        libros.forEach(l -> System.out.println("📖 " + l.getTitulo() + " (Idioma: " + l.getIdioma() + ")"));
    }

    private void listarAutoresRegistrados() {
        List<Autor> autores = autorRepository.findAll();
        System.out.println("\n--- AUTORES REGISTRADOS ---");
        autores.forEach(a -> System.out.println("✍️ " + a.getNombre() + " (" + a.getFechaDeNacimiento() + " - " + (a.getFechaDeFallecimiento() != null ? a.getFechaDeFallecimiento() : "Presente") + ")"));
    }

    private void listarAutoresVivos() {
        System.out.println("Ingrese el año que desea consultar:");
        try {
            // Agregamos el try-catch para manejar valores inválidos (Paso 11)
            int anio = Integer.parseInt(teclado.nextLine());
            List<Autor> vivos = autorRepository.autoresVivosEnUnDeterminadoAnio(anio);

            System.out.println("\n--- AUTORES VIVOS EN " + anio + " ---");
            if(vivos.isEmpty()) {
                System.out.println("No hay autores registrados vivos en ese año.");
            } else {
                vivos.forEach(a -> System.out.println("✍️ " + a.getNombre()));
            }
        } catch (NumberFormatException e) {
            System.out.println("⚠️ Error: Por favor, ingrese un año válido en formato numérico (ejemplo: 1850).");
        }
    }

    private void listarLibrosPorIdioma() {
        System.out.println("Ingrese el idioma (ej: 'en' para inglés, 'es' para español):");
        String idioma = teclado.nextLine();
        List<Libro> libros = libroRepository.findByIdioma(idioma);

        // Usamos Streams para calcular la cantidad exacta (Paso 10)
        long cantidadDeLibros = libros.stream().count();

        System.out.println("\n--- ESTADÍSTICAS DE IDIOMA ---");
        System.out.println("Cantidad de libros registrados en '" + idioma + "': " + cantidadDeLibros);

        if(cantidadDeLibros > 0) {
            System.out.println("Libros:");
            libros.forEach(l -> System.out.println("📖 " + l.getTitulo()));
        } else {
            System.out.println("No hay libros registrados en ese idioma.");
        }
    }

    private void top10Libros() {
        System.out.println("\n--- TOP 10 LIBROS MÁS DESCARGADOS ---");
        List<Libro> top10 = libroRepository.findTop10ByOrderByNumeroDeDescargasDesc();

        if (top10.isEmpty()) {
            System.out.println("Aún no hay libros en la base de datos.");
        } else {
            top10.forEach(l -> System.out.println("🥇 " + l.getTitulo() + " - Descargas: " + l.getNumeroDeDescargas()));
        }
    }

    private void generarEstadisticas() {
        System.out.println("\n--- ESTADÍSTICAS DE LA BASE DE DATOS ---");
        List<Libro> libros = libroRepository.findAll();

        if (libros.isEmpty()) {
            System.out.println("La base de datos está vacía. Busca algunos libros primero.");
            return;
        }

        // Usamos la clase DoubleSummaryStatistics que sugiere Alura
        java.util.DoubleSummaryStatistics est = libros.stream()
                .filter(l -> l.getNumeroDeDescargas() != null)
                .mapToDouble(Libro::getNumeroDeDescargas)
                .summaryStatistics();

        System.out.println("📊 Cantidad media de descargas: " + Math.round(est.getAverage()));
        System.out.println("📈 Mayor cantidad de descargas: " + est.getMax());
        System.out.println("📉 Menor cantidad de descargas: " + est.getMin());
        System.out.println("📚 Total de registros evaluados: " + est.getCount());
    }

    private String consumoAPI(String url) {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).build();
        try {
            return client.send(request, HttpResponse.BodyHandlers.ofString()).body();
        } catch (Exception e) {
            throw new RuntimeException("Error al conectar con la API", e);
        }
    }
}