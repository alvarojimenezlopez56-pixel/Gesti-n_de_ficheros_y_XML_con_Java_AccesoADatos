package ad.ra1;

import ad.ra1.modelo.Vehiculo;
import ad.ra1.servicio.ServicioTaller;
import ad.ra1.servicio.ServicioTaller.Metodo;
import ad.ra1.servicio.TallerException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para ServicioTaller (Criterio f).
 */
class ServicioTallerTest {

    private final ServicioTaller servicio = new ServicioTaller();

    @Test
    void cargarLanzaTallerExceptionSiFicheroNoExiste() {
        TallerException e = assertThrows(TallerException.class, () ->
                servicio.cargar(Path.of("datos", "inexistente.xml"), Metodo.DOM));
        assertTrue(e.getMessage().contains("No existe el fichero"));
        assertNotNull(e.getCause());
    }

    @Test
    void cargarLanzaTallerExceptionSiXmlMalformado() {
        TallerException e = assertThrows(TallerException.class, () ->
                servicio.cargar(Path.of("datos", "taller-malformado.xml"), Metodo.DOM));
        assertTrue(e.getMessage().contains("no está bien formado"));
        assertNotNull(e.getCause());
    }

    @Test
    void cargarLanzaTallerExceptionSiDoctypePresente() {
        TallerException e = assertThrows(TallerException.class, () ->
                servicio.cargar(Path.of("datos", "taller-peligroso.xml"), Metodo.DOM));
        assertTrue(e.getMessage().contains("no está permitido"));
    }

    @Test
    void cargarLanzaTallerExceptionSiCosteErroneo() {
        TallerException e = assertThrows(TallerException.class, () ->
                servicio.cargar(Path.of("datos", "taller-coste-erroneo.xml"), Metodo.DOM));
        assertTrue(e.getMessage().contains("número con formato incorrecto"));
    }

    @Test
    void mensajeAlUsuarioNoRevelaRutasCompletas() {
        Path rutaLarga = Path.of("C:", "usuarios", "secreto", "carpeta", "taller.xml");
        TallerException e = assertThrows(TallerException.class, () ->
                servicio.cargar(rutaLarga, Metodo.DOM));
        // Debe contener solo «taller.xml», nunca «secreto» o la ruta completa
        assertTrue(e.getMessage().contains("«taller.xml»"));
        assertFalse(e.getMessage().contains("secreto"));
    }

    @Test
    void operacionesExitosasFluyenSinErrores() throws TallerException {
        List<Vehiculo> v = servicio.cargar(Path.of("datos", "taller.xml"), Metodo.DOM);
        assertEquals(6, v.size());
    }
}
