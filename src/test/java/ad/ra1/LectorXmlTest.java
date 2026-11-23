package ad.ra1;

import ad.ra1.modelo.Vehiculo;
import ad.ra1.xml.LectorXml;
import org.junit.jupiter.api.Test;
import org.xml.sax.SAXParseException;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para LectorXml (Criterio c).
 */
class LectorXmlTest {

    private final LectorXml lector = new LectorXml();
    private final Path tallerXml = Path.of("datos", "taller.xml");

    @Test
    void lasTresTecnicasDevuelvenLoMismo() throws Exception {
        List<Vehiculo> dom = lector.leerConDom(tallerXml);
        List<Vehiculo> sax = lector.leerConSax(tallerXml);
        List<Vehiculo> stax = lector.leerConStax(tallerXml);

        assertEquals(6, dom.size());
        assertEquals(dom, sax);
        assertEquals(dom, stax);
    }

    @Test
    void lectorConservaCaracteresEspeciales() throws Exception {
        List<Vehiculo> vehiculos = lector.leerConDom(tallerXml);
        Vehiculo v5 = vehiculos.stream().filter(v -> v.id() == 5).findFirst().orElseThrow();
        assertEquals("Mercedes-Benz C220 & AMG Line", v5.modelo());
    }

    @Test
    void xpathExtraeFechaYFiltraPorAtributo() throws Exception {
        String fecha = lector.obtenerFechaTaller(tallerXml);
        assertEquals("2026-11-23", fecha);

        Vehiculo v = lector.buscarPorIdXPath(tallerXml, 3);
        assertNotNull(v);
        assertEquals("9012-HJK", v.matricula());
        assertEquals("Renault Megane Sport", v.modelo());
    }

    @Test
    void xpathFiltraPorCondicionNumericaConVariable() throws Exception {
        List<Vehiculo> caros = lector.filtrarPorCosteMinimo(tallerXml, new BigDecimal("400.00"));
        assertEquals(3, caros.size()); // id 2 (420.00), id 3 (650.00), id 5 (890.75)
    }

    @Test
    void xmlMalformadoLanzaSaxParseException() {
        Path malformado = Path.of("datos", "taller-malformado.xml");
        assertThrows(SAXParseException.class, () -> lector.leerConDom(malformado));
    }

    @Test
    void xmlPeligrosoRechazaDoctypeXXE() {
        Path peligroso = Path.of("datos", "taller-peligroso.xml");
        assertThrows(Exception.class, () -> lector.leerConDom(peligroso));
    }
}
