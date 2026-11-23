package ad.ra1;

import ad.ra1.modelo.Vehiculo;
import ad.ra1.xml.EscritorXml;
import ad.ra1.xml.LectorXml;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para EscritorXml (Criterio d).
 */
class EscritorXmlTest {

    private final EscritorXml escritor = new EscritorXml();
    private final LectorXml lector = new LectorXml();

    private List<Vehiculo> muestra() {
        return List.of(
                new Vehiculo(1, "1234-BBB", "Seat León", new BigDecimal("180.50"), 120000),
                new Vehiculo(2, "5678-FGT", "Ford Focus", new BigDecimal("450.00"), 85000));
    }

    @Test
    void escribirConDomGeneraXmlValidoYLeible(@TempDir Path tmp) throws Exception {
        Path f = tmp.resolve("salida-dom.xml");
        escritor.escribirConDom(f, LocalDate.now(), muestra());
        assertTrue(Files.exists(f));

        List<Vehiculo> recuperados = lector.leerConDom(f);
        assertEquals(muestra(), recuperados);
    }

    @Test
    void escribirConStaxGeneraXmlValidoYLeible(@TempDir Path tmp) throws Exception {
        Path f = tmp.resolve("salida-stax.xml");
        escritor.escribirConStax(f, LocalDate.now(), muestra());
        assertTrue(Files.exists(f));

        List<Vehiculo> recuperados = lector.leerConStax(f);
        assertEquals(muestra(), recuperados);
    }

    @Test
    void anadirModificarYEliminarVehiculo(@TempDir Path tmp) throws Exception {
        Path f = tmp.resolve("taller-mod.xml");
        escritor.escribirConDom(f, LocalDate.now(), muestra());

        // Añadir
        Vehiculo nuevo = new Vehiculo(3, "9999-ZZZ", "Audi A3", new BigDecimal("310.00"), 50000);
        escritor.anadirVehiculo(f, nuevo);
        assertEquals(3, lector.leerConDom(f).size());

        // Añadir duplicado falla
        assertThrows(IllegalArgumentException.class, () -> escritor.anadirVehiculo(f, nuevo));

        // Modificar
        assertTrue(escritor.actualizarKilometros(f, 1, 140000));
        Vehiculo v1 = lector.leerConDom(f).stream().filter(v -> v.id() == 1).findFirst().orElseThrow();
        assertEquals(140000, v1.kilometros());

        // Modificar kilometraje negativo falla
        assertThrows(IllegalArgumentException.class, () -> escritor.actualizarKilometros(f, 1, -10));

        // Eliminar
        assertTrue(escritor.eliminarVehiculo(f, 2));
        assertFalse(escritor.eliminarVehiculo(f, 999)); // ID inexistente devuelve false
        assertEquals(2, lector.leerConDom(f).size());
    }

    @Test
    void escapaCaracteresEspecialesCorrectamente(@TempDir Path tmp) throws Exception {
        Path f = tmp.resolve("especial.xml");
        Vehiculo especial = new Vehiculo(10, "1111-ESP", "BMW <M3> & 'CS' \"GTR\"", new BigDecimal("999.99"), 15000);
        escritor.escribirConDom(f, LocalDate.now(), List.of(especial));

        String xmlTexto = Files.readString(f);
        assertTrue(xmlTexto.contains("&lt;M3&gt;"));
        assertTrue(xmlTexto.contains("&amp;"));

        Vehiculo recuperado = lector.leerConDom(f).get(0);
        assertEquals(especial.modelo(), recuperado.modelo());
    }
}
