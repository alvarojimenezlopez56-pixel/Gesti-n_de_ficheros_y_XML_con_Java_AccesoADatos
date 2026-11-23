package ad.ra1.app;

import ad.ra1.ficheros.AccesoFicheros;
import ad.ra1.ficheros.BenchmarkLectura;
import ad.ra1.ficheros.GestorFicheros;
import ad.ra1.modelo.Vehiculo;
import ad.ra1.servicio.ServicioTaller;
import ad.ra1.servicio.ServicioTaller.Metodo;
import ad.ra1.servicio.TallerException;
import ad.ra1.xml.EscritorXml;
import ad.ra1.xml.LectorXml;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Aplicación de consola y menú interactivo de demostración (Criterios a - f).
 * Permite ejecutar de forma guiada cada criterio del RA1 sobre el dominio del Taller Mecánico.
 */
public class Main {

    private static final Path DATOS = Path.of("datos");
    private static final Path SALIDA = Path.of("salida");
    private static final Path TALLER_XML = DATOS.resolve("taller.xml");

    private static final GestorFicheros gestor = new GestorFicheros();
    private static final AccesoFicheros acceso = new AccesoFicheros();
    private static final ServicioTaller servicio = new ServicioTaller();
    private static final LectorXml lectorXml = new LectorXml();
    private static final EscritorXml escritorXml = new EscritorXml();

    public static void main(String[] args) {
        Scanner teclado = new Scanner(System.in);
        boolean salir = false;

        while (!salir) {
            System.out.println();
            System.out.println("=========================================================");
            System.out.println("   TALLER MECÁNICO PUNTOJS - ACCESO A DATOS (RA1)");
            System.out.println("   Alumno: Álvaro Jiménez López | Centro: IES Antonio Gala");
            System.out.println("=========================================================");
            System.out.println("1. Gestión de ficheros y directorios         (Criterio a)");
            System.out.println("2. Formas de acceso: texto, binario, azar     (Criterio b)");
            System.out.println("3. Lectura XML: DOM, SAX, StAX y XPath       (Criterio c)");
            System.out.println("4. Escritura y modificación segura de XML    (Criterio d)");
            System.out.println("5. Conversión XML a HTML, CSV y JSON         (Criterio e)");
            System.out.println("6. Gestión de excepciones y casos de error   (Criterio f)");
            System.out.println("7. Medición de velocidades de lectura        (Criterio b)");
            System.out.println("0. Salir");
            System.out.println("---------------------------------------------------------");
            System.out.print("Selecciona una opción: ");

            String opcion = teclado.hasNextLine() ? teclado.nextLine().trim() : "0";
            try {
                switch (opcion) {
                    case "1" -> demoFicheros();
                    case "2" -> demoAcceso();
                    case "3" -> demoLecturaXml();
                    case "4" -> demoEscrituraXml();
                    case "5" -> demoConversion();
                    case "6" -> demoExcepciones();
                    case "7" -> BenchmarkLectura.ejecutar(200_000, System.out);
                    case "0" -> salir = true;
                    default -> System.out.println("Opción no reconocida. Introduce un número del 0 al 7.");
                }
            } catch (TallerException e) {
                System.out.println("[ERROR SERVICIO] " + e.getMessage());
            } catch (IOException | RuntimeException e) {
                System.out.println("[ERROR SISTEMA] " + e.getMessage());
            } catch (Exception e) {
                System.out.println("[ERROR INESPERADO] " + e.getMessage());
            }
        }
        System.out.println("Programa finalizado. ¡Buen trabajo!");
    }

    // ------------------------------------------------------------------ Criterio a
    private static void demoFicheros() throws IOException {
        Path base = SALIDA.resolve("prueba_taller");
        gestor.eliminarRecursivo(base);

        System.out.println("\n--- 1. Creación de directorios y ficheros ---");
        Path copias = base.resolve("copias");
        gestor.crearDirectorio(copias);
        Path orden = base.resolve("orden_trabajo.txt");
        Files.writeString(orden, "Vehículo: 1234-BBB\nTrabajo: Revisión general & cambio de aceite\n");
        System.out.println("Directorio creado: " + copias);
        System.out.println("Fichero creado: " + orden);

        System.out.println("\n--- 2. Copiar y mover ---");
        Path copiaDestino = copias.resolve("orden_copia.txt");
        Path movidoDestino = copias.resolve("orden_final.txt");
        gestor.copiar(orden, copiaDestino, false);
        System.out.println("Copiado a: " + copiaDestino);
        gestor.mover(copiaDestino, movidoDestino, false);
        System.out.println("Movido/renombrado a: " + movidoDestino);

        System.out.println("\n--- 3. Listar y buscar ---");
        System.out.println("Contenido directo de " + base.getFileName() + ":");
        for (Path p : gestor.listar(base)) {
            System.out.println("  " + (Files.isDirectory(p) ? "[DIR]  " : "[FILE] ") + p.getFileName());
        }
        List<Path> encontrados = gestor.buscarRecursivo(base, "*.txt");
        System.out.println("Búsqueda recursiva (*.txt): " + encontrados.size() + " ficheros encontrados.");

        System.out.println("\n--- 4. Atributos y tamaño ---");
        System.out.println("Atributos: " + gestor.describir(orden));
        System.out.println("Tamaño total de carpeta: " + gestor.tamanoTotal(base) + " bytes");

        System.out.println("\n--- 5. Prevención de Path Traversal ---");
        Path seguro = gestor.resolverSeguro(base, "copias/orden_final.txt");
        System.out.println("Ruta segura permitida: " + seguro.getFileName());
        try {
            gestor.resolverSeguro(base, "../../secreto_empresa.txt");
        } catch (IllegalArgumentException e) {
            System.out.println("Ruta peligrosa bloqueada correctamente: " + e.getMessage());
        }

        System.out.println("\n--- 6. Borrado seguro y recursivo ---");
        try {
            gestor.eliminar(base); // directorio no vacío lanza DirectoryNotEmptyException
        } catch (IOException e) {
            System.out.println("eliminar() rechazó borrar directorio no vacío: " + e.getClass().getSimpleName());
        }
        gestor.eliminarRecursivo(base);
        System.out.println("¿Directorio eliminado recursivamente? Existe: " + Files.exists(base));
    }

    // ------------------------------------------------------------------ Criterio b
    private static void demoAcceso() throws IOException {
        System.out.println("\n--- 1. Texto secuencial: lectura de CSV ---");
        List<Vehiculo> vehiculos = acceso.leerCsv(DATOS.resolve("vehiculos.csv"));
        System.out.println("Leídos " + vehiculos.size() + " vehículos del CSV:");
        vehiculos.forEach(v -> System.out.printf("  [%d] %-9s %-32s %8.2f €  %6d km%n",
                v.id(), v.matricula(), v.modelo(), v.coste(), v.kilometros()));

        System.out.println("\n--- 2. Binario secuencial (longitud fija 96 bytes) ---");
        gestor.crearDirectorio(SALIDA);
        Path binario = SALIDA.resolve("vehiculos.dat");
        acceso.escribirBinario(binario, vehiculos);
        long tamanoEsperado = (long) vehiculos.size() * AccesoFicheros.TAM_REGISTRO;
        System.out.printf("Fichero binario escrito: %s (%d bytes = %d registros x %d bytes)%n",
                binario.getFileName(), Files.size(binario), vehiculos.size(), AccesoFicheros.TAM_REGISTRO);
        List<Vehiculo> leidosBin = acceso.leerBinario(binario);
        System.out.println("¿Binario secuencial recuperó todos los datos exactamente? " + vehiculos.equals(leidosBin));

        System.out.println("\n--- 3. Binario aleatorio con RandomAccessFile ---");
        int indice = 1; // segundo vehículo
        Vehiculo original = acceso.leerRegistro(binario, indice);
        System.out.printf("Registro en índice %d ANTES:  [%d] %s (%s) - %d km%n",
                indice, original.id(), original.matricula(), original.modelo(), original.kilometros());

        int nuevosKm = 99500;
        acceso.actualizarKilometros(binario, indice, nuevosKm);
        Vehiculo modificado = acceso.leerRegistro(binario, indice);
        System.out.printf("Registro en índice %d DESPUÉS: [%d] %s (%s) - %d km%n",
                indice, modificado.id(), modificado.matricula(), modificado.modelo(), modificado.kilometros());

        // Comprobamos que el vecino no se alteró
        Vehiculo vecino = acceso.leerRegistro(binario, 0);
        System.out.println("Comprobación registro vecino (índice 0): intacto con " + vecino.kilometros() + " km.");
    }

    // ------------------------------------------------------------------ Criterio c
    private static void demoLecturaXml() throws Exception {
        System.out.println("\n--- 1. Lectura con DOM, SAX y StAX ---");
        List<Vehiculo> dom = lectorXml.leerConDom(TALLER_XML);
        List<Vehiculo> sax = lectorXml.leerConSax(TALLER_XML);
        List<Vehiculo> stax = lectorXml.leerConStax(TALLER_XML);

        System.out.printf("Vehículos cargados -> DOM: %d | SAX: %d | StAX: %d%n", dom.size(), sax.size(), stax.size());
        boolean coinciden = dom.equals(sax) && sax.equals(stax);
        System.out.println("¿Los tres analizadores devuelven colecciones idénticas? " + coinciden);

        System.out.println("\n--- 2. Consultas con XPath ---");
        String fecha = lectorXml.obtenerFechaTaller(TALLER_XML);
        System.out.println("Fecha en XML (/taller/@fecha): " + fecha);

        Vehiculo vId3 = lectorXml.buscarPorIdXPath(TALLER_XML, 3);
        System.out.println("Vehículo con ID=3 (XPath atributo): " + (vId3 != null ? vId3.matricula() + " - " + vId3.modelo() : "No hallado"));

        BigDecimal umbral = new BigDecimal("400.00");
        List<Vehiculo> costosos = lectorXml.filtrarPorCosteMinimo(TALLER_XML, umbral);
        System.out.println("Vehículos con coste > " + umbral + " € (XPath variable $min):");
        costosos.forEach(v -> System.out.printf("  * %s (%s): %.2f €%n", v.matricula(), v.modelo(), v.coste()));
    }

    // ------------------------------------------------------------------ Criterio d
    private static void demoEscrituraXml() throws Exception {
        gestor.crearDirectorio(SALIDA);
        Path salidaDom = SALIDA.resolve("taller-dom.xml");
        Path salidaStax = SALIDA.resolve("taller-stax.xml");

        List<Vehiculo> base = lectorXml.leerConDom(TALLER_XML);
        LocalDate hoy = LocalDate.now();

        System.out.println("\n--- 1. Escritura nueva con DOM y StAX ---");
        escritorXml.escribirConDom(salidaDom, hoy, base);
        escritorXml.escribirConStax(salidaStax, hoy, base);
        System.out.println("Escrito XML con DOM en: " + salidaDom);
        System.out.println("Escrito XML con StAX en: " + salidaStax);

        System.out.println("\n--- 2. Añadir registro con caracteres especiales (<, >, &, \") ---");
        Vehiculo especial = new Vehiculo(7, "6789-XYZ", "BMW Serie 3 <M-Sport> & \"Black Edition\"",
                new BigDecimal("1250.00"), 45000);
        escritorXml.anadirVehiculo(salidaDom, especial);
        System.out.println("Vehículo con caracteres especiales añadido con éxito: " + especial.modelo());

        System.out.println("\n--- 3. Modificación y eliminación sobre XML existente ---");
        escritorXml.actualizarKilometros(salidaDom, 1, 155000);
        System.out.println("Actualizados kilómetros del vehículo ID 1 a 155000 km.");

        escritorXml.eliminarVehiculo(salidaDom, 2);
        System.out.println("Eliminado vehículo ID 2.");

        List<Vehiculo> verificados = lectorXml.leerConDom(salidaDom);
        System.out.println("Total vehículos tras modificación: " + verificados.size());
        Vehiculo recuperado = verificados.stream().filter(v -> v.id() == 7).findFirst().orElse(null);
        if (recuperado != null) {
            System.out.println("Verificación de lectura del vehículo especial: " + recuperado.modelo());
        }
    }

    // ------------------------------------------------------------------ Criterio e
    private static void demoConversion() throws Exception {
        gestor.crearDirectorio(SALIDA);
        Path salidaHtml = SALIDA.resolve("taller.html");
        Path salidaCsv = SALIDA.resolve("taller.csv");
        Path salidaJson = SALIDA.resolve("taller.json");

        System.out.println("\n--- 1. Transformación XSLT -> HTML ---");
        servicio.exportar(TALLER_XML, Path.of("xslt", "taller-html.xsl"), salidaHtml);
        System.out.println("HTML generado: " + salidaHtml + " (" + Files.size(salidaHtml) + " bytes)");

        System.out.println("\n--- 2. Transformación XSLT -> CSV ---");
        servicio.exportar(TALLER_XML, Path.of("xslt", "taller-csv.xsl"), salidaCsv);
        System.out.println("CSV generado: " + salidaCsv + " (" + Files.size(salidaCsv) + " bytes)");

        System.out.println("\n--- 3. Conversión manual a JSON (StAX + escape) ---");
        servicio.exportarJson(TALLER_XML, salidaJson);
        System.out.println("JSON generado: " + salidaJson + " (" + Files.size(salidaJson) + " bytes)");
    }

    // ------------------------------------------------------------------ Criterio f
    private static void demoExcepciones() {
        System.out.println("\n================ PRUEBA DE CASOS DE ERROR CONTROLADOS ================");

        probarError("1. Fichero inexistente", () ->
                servicio.cargar(DATOS.resolve("fichero-fantasma.xml"), Metodo.DOM));

        probarError("2. XML mal formado (etiqueta sin cerrar)", () ->
                servicio.cargar(DATOS.resolve("taller-malformado.xml"), Metodo.DOM));

        probarError("3. Inyección XML / Ataque XXE (DOCTYPE no permitido)", () ->
                servicio.cargar(DATOS.resolve("taller-peligroso.xml"), Metodo.DOM));

        probarError("4. Coste no numérico (formato inválido)", () ->
                servicio.cargar(DATOS.resolve("taller-coste-erroneo.xml"), Metodo.DOM));

        probarError("5. Añadir vehículo con ID ya existente", () -> {
            Vehiculo repetido = new Vehiculo(1, "9999-ZZZ", "Seat Ibiza", BigDecimal.TEN, 100);
            servicio.anadirVehiculo(TALLER_XML, repetido);
        });

        probarError("6. Kilometraje negativo en actualización", () ->
            servicio.actualizarKilometros(TALLER_XML, 1, -500));

        System.out.println(">> Todos los errores han sido gestionados limpiamente sin detener la aplicación.");
    }

    private static void probarError(String titulo, AccionFallo accion) {
        System.out.println(">> Probando: " + titulo);
        try {
            accion.ejecutar();
            System.out.println("   [AVISO] No se lanzó excepción cuando se esperaba.");
        } catch (TallerException e) {
            System.out.println("   Mensaje usuario: " + e.getMessage());
            if (e.getCause() != null) {
                System.out.println("   Causa técnica:   " + e.getCause().getClass().getSimpleName());
            }
        } catch (Exception e) {
            System.out.println("   Error no previsto: " + e.getMessage());
        }
    }

    @FunctionalInterface
    private interface AccionFallo {
        void ejecutar() throws Exception;
    }
}
