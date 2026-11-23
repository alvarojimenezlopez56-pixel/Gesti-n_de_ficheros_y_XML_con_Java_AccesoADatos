package ad.ra1;

import ad.ra1.modelo.Vehiculo;
import ad.ra1.xml.ConversorXml;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para ConversorXml (Criterio e).
 */
class ConversorXmlTest {

    private final ConversorXml conversor = new ConversorXml();
    private final Path tallerXml = Path.of("datos", "taller.xml");

    @Test
    void transformarAHtmlGeneraTablaYEstiloCondicional(@TempDir Path tmp) throws Exception {
        Path destinoHtml = tmp.resolve("taller.html");
        conversor.transformar(tallerXml, Path.of("xslt", "taller-html.xsl"), destinoHtml);

        assertTrue(Files.exists(destinoHtml));
        String html = Files.readString(destinoHtml);
        assertTrue(html.contains("<table>"));
        assertTrue(html.contains("alto-coste"));
        assertTrue(html.contains("Mercedes-Benz C220 &amp; AMG Line"));
    }

    @Test
    void transformarACsvGeneraCabeceraYFilas(@TempDir Path tmp) throws Exception {
        Path destinoCsv = tmp.resolve("taller.csv");
        conversor.transformar(tallerXml, Path.of("xslt", "taller-csv.xsl"), destinoCsv);

        assertTrue(Files.exists(destinoCsv));
        List<String> lineas = Files.readAllLines(destinoCsv);
        assertTrue(lineas.get(0).startsWith("id;matricula;modelo;coste;kilometros"));
        assertEquals(7, lineas.size()); // cabecera + 6 vehículos
    }

    @Test
    void aJsonGeneraEstructuraCorrecta(@TempDir Path tmp) throws Exception {
        Path destinoJson = tmp.resolve("taller.json");
        conversor.aJson(tallerXml, destinoJson);

        assertTrue(Files.exists(destinoJson));
        String json = Files.readString(destinoJson);
        assertTrue(json.contains("\"vehiculos\": ["));
        assertTrue(json.contains("\"matricula\": \"1234-BBB\""));
        assertTrue(json.contains("\"coste\": 185.50"));
    }

    @Test
    void escaparJsonTrataCaracteresEspeciales() {
        String original = "Modelo con \"comillas\", barra \\ y salto \n de línea";
        String escapado = ConversorXml.escaparJson(original);
        assertTrue(escapado.contains("\\\"comillas\\\""));
        assertTrue(escapado.contains("\\\\"));
        assertTrue(escapado.contains("\\n"));
    }
}
