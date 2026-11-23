package ad.ra1;

import ad.ra1.ficheros.GestorFicheros;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para GestorFicheros (Criterio a).
 */
class GestorFicherosTest {

    private final GestorFicheros gestor = new GestorFicheros();

    @Test
    void crearDirectorioYFichero(@TempDir Path tmp) throws IOException {
        Path dir = tmp.resolve("taller/informes");
        gestor.crearDirectorio(dir);
        assertTrue(Files.isDirectory(dir));

        Path f = dir.resolve("reporte.txt");
        gestor.crearFichero(f);
        assertTrue(Files.isRegularFile(f));
        assertThrows(FileAlreadyExistsException.class, () -> gestor.crearFichero(f));
    }

    @Test
    void copiarFicheroConYSinSobrescribir(@TempDir Path tmp) throws IOException {
        Path orig = tmp.resolve("origen.txt");
        Files.writeString(orig, "contenido inicial");
        Path dest = tmp.resolve("copia.txt");

        gestor.copiar(orig, dest, false);
        assertEquals("contenido inicial", Files.readString(dest));

        assertThrows(FileAlreadyExistsException.class, () -> gestor.copiar(orig, dest, false));

        Files.writeString(orig, "contenido modificado");
        gestor.copiar(orig, dest, true);
        assertEquals("contenido modificado", Files.readString(dest));
    }

    @Test
    void moverFichero(@TempDir Path tmp) throws IOException {
        Path f1 = tmp.resolve("a.txt");
        Files.writeString(f1, "mover");
        Path f2 = tmp.resolve("sub/b.txt");
        gestor.crearDirectorio(f2.getParent());

        gestor.mover(f1, f2, false);
        assertFalse(Files.exists(f1));
        assertTrue(Files.exists(f2));
    }

    @Test
    void eliminarDirectorioConContenidoFalla(@TempDir Path tmp) throws IOException {
        Path dir = tmp.resolve("con_contenido");
        gestor.crearDirectorio(dir);
        Files.writeString(dir.resolve("f.txt"), "hola");

        assertThrows(DirectoryNotEmptyException.class, () -> gestor.eliminar(dir));
        assertTrue(Files.exists(dir));
    }

    @Test
    void eliminarRecursivoLimpiaTodo(@TempDir Path tmp) throws IOException {
        Path dir = tmp.resolve("arbol");
        gestor.crearDirectorio(dir.resolve("sub1/sub2"));
        Files.writeString(dir.resolve("sub1/a.txt"), "1");
        Files.writeString(dir.resolve("sub1/sub2/b.txt"), "2");

        gestor.eliminarRecursivo(dir);
        assertFalse(Files.exists(dir));
    }

    @Test
    void resolverSeguroAceptaRutasInternasYRechazaLasQueSeSalen(@TempDir Path tmp) {
        Path ok = gestor.resolverSeguro(tmp, "ordenes/2026.txt");
        assertTrue(ok.startsWith(tmp.toAbsolutePath().normalize()));

        assertThrows(IllegalArgumentException.class, () -> gestor.resolverSeguro(tmp, "../fuera.txt"));
        assertThrows(IllegalArgumentException.class, () -> gestor.resolverSeguro(tmp, "a/../../hack.txt"));
    }

    @Test
    void listarYBuscarRecursivo(@TempDir Path tmp) throws IOException {
        Path carpeta = tmp.resolve("busqueda");
        gestor.crearDirectorio(carpeta.resolve("a"));
        gestor.crearDirectorio(carpeta.resolve("b"));
        Files.writeString(carpeta.resolve("a/doc1.txt"), "x");
        Files.writeString(carpeta.resolve("b/doc2.txt"), "y");
        Files.writeString(carpeta.resolve("b/imagen.png"), "z");

        List<Path> todosTxt = gestor.buscarRecursivo(carpeta, "*.txt");
        assertEquals(2, todosTxt.size());
        assertEquals("doc1.txt", todosTxt.get(0).getFileName().toString());
        assertEquals("doc2.txt", todosTxt.get(1).getFileName().toString());
    }
}
