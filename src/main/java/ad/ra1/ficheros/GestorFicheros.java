package ad.ra1.ficheros;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileSystems;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Stream;

/**
 * Operaciones de gestión de ficheros y directorios basadas en
 * {@code java.nio.file}.
 * Proporciona métodos para crear, copiar, mover, listar, buscar y borrar
 * recursos de forma segura,
 * previniendo además vulnerabilidades como el "path traversal".
 */
public final class GestorFicheros {

    /**
     * Crea un directorio y todos sus directorios padres si no existen.
     *
     * @param directorio ruta del directorio a crear
     * @return la ruta creada
     * @throws IOException si ocurre un fallo al crear el directorio
     */
    public Path crearDirectorio(Path directorio) throws IOException {
        return Files.createDirectories(directorio);
    }

    /**
     * Crea un fichero vacío, creando sus directorios superiores si no existieran.
     *
     * @param fichero ruta del fichero a crear
     * @return la ruta del fichero creado
     * @throws java.nio.file.FileAlreadyExistsException si el fichero ya existe
     * @throws IOException                              si ocurre un error de E/S
     */
    public Path crearFichero(Path fichero) throws IOException {
        Path padre = fichero.toAbsolutePath().getParent();
        if (padre != null) {
            Files.createDirectories(padre);
        }
        return Files.createFile(fichero);
    }

    /**
     * Copia un fichero desde el origen al destino.
     *
     * @param origen       ruta del fichero a copiar
     * @param destino      ruta donde se guardará la copia
     * @param sobrescribir si es {@code false} y el destino ya existe, no pisa el
     *                     fichero
     * @return la ruta de destino copiada
     * @throws java.nio.file.FileAlreadyExistsException si el destino existe y
     *                                                  sobrescribir es false
     * @throws IOException                              si ocurre un error de E/S
     */
    public Path copiar(Path origen, Path destino, boolean sobrescribir) throws IOException {
        if (sobrescribir) {
            return Files.copy(origen, destino, StandardCopyOption.REPLACE_EXISTING);
        }
        return Files.copy(origen, destino);
    }

    /**
     * Mueve o renombra un fichero o directorio.
     *
     * @param origen       ruta origen
     * @param destino      ruta destino
     * @param sobrescribir si debe reemplazar el destino existente
     * @return la ruta final resultante
     * @throws IOException si falla la operación de movimiento
     */
    public Path mover(Path origen, Path destino, boolean sobrescribir) throws IOException {
        if (sobrescribir) {
            return Files.move(origen, destino, StandardCopyOption.REPLACE_EXISTING);
        }
        return Files.move(origen, destino);
    }

    /**
     * Elimina un fichero o un directorio que esté vacío.
     *
     * @param ruta ruta a eliminar
     * @return {@code true} si existía y se eliminó, {@code false} si no existía
     * @throws java.nio.file.DirectoryNotEmptyException si es un directorio con
     *                                                  archivos dentro
     * @throws IOException                              si ocurre un fallo de acceso
     */
    public boolean eliminar(Path ruta) throws IOException {
        return Files.deleteIfExists(ruta);
    }

    /**
     * Elimina un árbol completo de directorios y ficheros recursivamente sin enviar
     * a papelera.
     *
     * @param raiz directorio base a eliminar
     * @throws IOException si ocurre algún fallo durante el recorrido
     */
    public void eliminarRecursivo(Path raiz) throws IOException {
        if (!Files.exists(raiz)) {
            return;
        }
        Files.walkFileTree(raiz, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                if (exc != null) {
                    throw exc;
                }
                Files.delete(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    /**
     * Lista los elementos contenidos directamente dentro de un directorio,
     * ordenados alfabéticamente.
     *
     * @param directorio ruta del directorio a listar
     * @return lista inmutable de rutas hijas
     * @throws IOException si el directorio no existe o no se puede leer
     */
    public List<Path> listar(Path directorio) throws IOException {
        try (Stream<Path> flujo = Files.list(directorio)) {
            return flujo.sorted().toList();
        }
    }

    /**
     * Busca ficheros de forma recursiva aplicando un patrón glob (por ejemplo,
     * "*.xml").
     *
     * @param directorio directorio donde iniciar la búsqueda
     * @param patronGlob patrón glob de coincidencia
     * @return lista de ficheros regulares que cumplen el patrón
     * @throws IOException si falla la lectura del árbol
     */
    public List<Path> buscarRecursivo(Path directorio, String patronGlob) throws IOException {
        PathMatcher comparador = FileSystems.getDefault().getPathMatcher("glob:" + patronGlob);
        try (Stream<Path> flujo = Files.walk(directorio)) {
            return flujo.filter(Files::isRegularFile)
                    .filter(p -> comparador.matches(p.getFileName()))
                    .sorted()
                    .toList();
        }
    }

    /**
     * Devuelve una descripción legible con los atributos clave de un fichero.
     *
     * @param ruta ruta del archivo a inspeccionar
     * @return cadena con nombre, tamaño, fecha de modificación y permisos
     * @throws IOException si no se pueden leer los atributos
     */
    public String describir(Path ruta) throws IOException {
        BasicFileAttributes attrs = Files.readAttributes(ruta, BasicFileAttributes.class);
        LocalDateTime modificacion = LocalDateTime.ofInstant(attrs.lastModifiedTime().toInstant(),
                ZoneId.systemDefault());
        return String.format("%s (%d bytes, modificado %s, legible=%b, escribible=%b)",
                ruta.getFileName(), attrs.size(), modificacion, Files.isReadable(ruta), Files.isWritable(ruta));
    }

    /**
     * Calcula el tamaño total en bytes de un directorio y todos sus subelementos.
     *
     * @param directorio carpeta a medir
     * @return total de bytes
     * @throws IOException si falla la lectura de algún archivo
     */
    public long tamanoTotal(Path directorio) throws IOException {
        if (!Files.exists(directorio)) {
            return 0L;
        }
        try (Stream<Path> flujo = Files.walk(directorio)) {
            return flujo.filter(Files::isRegularFile)
                    .mapToLong(p -> {
                        try {
                            return Files.size(p);
                        } catch (IOException e) {
                            return 0L;
                        }
                    })
                    .sum();
        }
    }

    /**
     * Resuelve una ruta relativa dentro de una base, impidiendo ataques de "path
     * traversal" (p. ej. "../../").
     *
     * @param base     carpeta base permitida
     * @param relativa ruta relativa aportada
     * @return ruta normalizada y validada
     * @throws IllegalArgumentException si la ruta calculada intenta salir del
     *                                  directorio base
     */
    public Path resolverSeguro(Path base, String relativa) {
        Path baseNormal = base.toAbsolutePath().normalize();
        Path resultado = baseNormal.resolve(relativa).normalize();
        if (!resultado.startsWith(baseNormal)) {
            throw new IllegalArgumentException("La ruta «" + relativa + "» intenta salirse del directorio permitido");
        }
        return resultado;
    }

    /**
     * Crea un fichero temporal en el mismo directorio donde se alojará el destino
     * final.
     *
     * @param destino ruta objetivo donde eventualmente se moverá
     * @return ruta del fichero temporal creado
     * @throws IOException si falla la creación del archivo temporal
     */
    public Path crearTemporalJuntoA(Path destino) throws IOException {
        Path dir = destino.toAbsolutePath().getParent();
        if (dir != null) {
            Files.createDirectories(dir);
        }
        return Files.createTempFile(dir, "taller-tmp-", ".tmp");
    }

    /**
     * Sustituye el fichero destino por el temporal de forma atómica para prevenir
     * corrupción de datos.
     *
     * @param temporal archivo temporal ya escrito
     * @param destino  archivo definitivo
     * @throws IOException si la sustitución no puede llevarse a cabo
     */
    public void reemplazar(Path temporal, Path destino) throws IOException {
        try {
            Files.move(temporal, destino, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
