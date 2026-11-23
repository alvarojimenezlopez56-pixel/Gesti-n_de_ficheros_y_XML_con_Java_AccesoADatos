package ad.ra1;

import ad.ra1.ficheros.AccesoFicheros;
import ad.ra1.modelo.Vehiculo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para AccesoFicheros (Criterio b).
 */
class AccesoFicherosTest {

    private final AccesoFicheros acceso = new AccesoFicheros();

    private List<Vehiculo> muestra() {
        return List.of(
                new Vehiculo(1, "1234-BBB", "Seat León", new BigDecimal("180.50"), 120000),
                new Vehiculo(2, "5678-FGT", "Ford Focus", new BigDecimal("450.00"), 85000),
                new Vehiculo(3, "9012-HJK", "Renault Megane", new BigDecimal("320.00"), 190000));
    }

    @Test
    void escribirLineasSustituyeOAnade(@TempDir Path tmp) throws IOException {
        Path f = tmp.resolve("lineas.txt");
        acceso.escribirLineas(f, List.of("linea1"), false);
        acceso.escribirLineas(f, List.of("linea2"), true);
        assertEquals(List.of("linea1", "linea2"), acceso.leerLineasEnMemoria(f));

        acceso.escribirLineas(f, List.of("sobreescrita"), false);
        assertEquals(List.of("sobreescrita"), acceso.leerLineasBuffered(f));
        assertEquals(1L, acceso.contarLineas(f));
    }

    @Test
    void leerCsvConvierteLasLineasEnVehiculos() throws IOException {
        List<Vehiculo> vehiculos = acceso.leerCsv(Path.of("datos", "vehiculos.csv"));
        assertEquals(6, vehiculos.size());
        assertEquals("1234-BBB", vehiculos.get(0).matricula());
        assertEquals(new BigDecimal("420.00"), vehiculos.get(1).coste());
        assertEquals(210000, vehiculos.get(2).kilometros());
    }

    @Test
    void leerCsvIndicaLaLineaDelError(@TempDir Path tmp) throws IOException {
        Path f = tmp.resolve("corrupto.csv");
        Files.write(f, List.of("id;matricula;modelo;coste;kilometros", "1;1234-BBB;SoloTresColumnas"));
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> acceso.leerCsv(f));
        assertTrue(e.getMessage().contains("Línea 2"));
    }

    @Test
    void binarioSecuencialGuardaYRecuperaTodo(@TempDir Path tmp) throws IOException {
        Path f = tmp.resolve("vehiculos.dat");
        acceso.escribirBinario(f, muestra());

        assertEquals(3L * AccesoFicheros.TAM_REGISTRO, Files.size(f));
        List<Vehiculo> leidos = acceso.leerBinario(f);
        assertEquals(muestra().size(), leidos.size());
        assertEquals(muestra().get(0).matricula(), leidos.get(0).matricula());
        assertEquals(muestra().get(1).modelo(), leidos.get(1).modelo());
        assertEquals(muestra().get(2).coste(), leidos.get(2).coste());
        assertEquals(muestra().get(2).kilometros(), leidos.get(2).kilometros());
    }

    @Test
    void binarioRecortaLosTextosLargos(@TempDir Path tmp) throws IOException {
        Path f = tmp.resolve("largo.dat");
        String modeloLargo = "Un modelo larguísimo que supera con creces el límite fijado";
        acceso.escribirBinario(f, List.of(new Vehiculo(9, "1234-BBB", modeloLargo, BigDecimal.TEN, 100)));
        Vehiculo leido = acceso.leerBinario(f).get(0);
        assertEquals(modeloLargo.substring(0, AccesoFicheros.CARACTERES_MODELO), leido.modelo());
    }

    @Test
    void accesoAleatorioLeeYModificaRegistro(@TempDir Path tmp) throws IOException {
        Path f = tmp.resolve("azar.dat");
        acceso.escribirBinario(f, muestra());
        long tamanoAntes = Files.size(f);

        assertEquals("Ford Focus", acceso.leerRegistro(f, 1).modelo());

        acceso.actualizarKilometros(f, 1, 99999);
        assertEquals(99999, acceso.leerRegistro(f, 1).kilometros());
        assertEquals(120000, acceso.leerRegistro(f, 0).kilometros()); // vecino no cambia
        assertEquals(tamanoAntes, Files.size(f)); // el tamaño no varía
    }

    @Test
    void accesoAleatorioIndiceInvalidoFalla(@TempDir Path tmp) throws IOException {
        Path f = tmp.resolve("vacio.dat");
        acceso.escribirBinario(f, muestra());
        assertThrows(IndexOutOfBoundsException.class, () -> acceso.leerRegistro(f, 99));
        assertThrows(IndexOutOfBoundsException.class, () -> acceso.actualizarKilometros(f, -1, 100));
    }
}
