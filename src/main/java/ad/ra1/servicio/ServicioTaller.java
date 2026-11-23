package ad.ra1.servicio;

import ad.ra1.modelo.Vehiculo;
import ad.ra1.xml.ConversorXml;
import ad.ra1.xml.EscritorXml;
import ad.ra1.xml.LectorXml;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.stream.XMLStreamException;
import javax.xml.transform.TransformerException;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactoryConfigurationException;
import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Capa de servicio del taller.
 * Coordina las operaciones de negocio y centraliza la traducción de cualquier
 * fallo técnico
 * a {@link TallerException} con mensajes claros sin revelar rutas completas ni
 * volcar trazas crudas al usuario.
 */
public class ServicioTaller {

    private static final Logger LOG = Logger.getLogger(ServicioTaller.class.getName());

    /** Técnica de lectura XML. */
    public enum Metodo {
        DOM, SAX, STAX
    }

    @FunctionalInterface
    private interface Operacion<T> {
        T ejecutar() throws Exception;
    }

    private final LectorXml lector = new LectorXml();
    private final EscritorXml escritor = new EscritorXml();
    private final ConversorXml conversor = new ConversorXml();

    // ================================================================ MÉTODOS DE
    // NEGOCIO

    /**
     * Carga el catálogo de vehículos desde un XML con la técnica deseada.
     *
     * @param xml    ruta del fichero
     * @param metodo técnica de lectura (DOM, SAX o STAX)
     * @return lista de vehículos cargados
     * @throws TallerException si ocurre cualquier fallo traducido
     */
    public List<Vehiculo> cargar(Path xml, Metodo metodo) throws TallerException {
        return ejecutar(xml, () -> switch (metodo) {
            case DOM -> lector.leerConDom(xml);
            case SAX -> lector.leerConSax(xml);
            case STAX -> lector.leerConStax(xml);
        });
    }

    /**
     * Guarda la lista de vehículos en formato XML.
     *
     * @param destino   ruta de guardado
     * @param fecha     fecha del documento
     * @param vehiculos lista de vehículos
     * @throws TallerException si falla la escritura
     */
    public void guardar(Path destino, LocalDate fecha, List<Vehiculo> vehiculos) throws TallerException {
        ejecutar(destino, () -> {
            escritor.escribirConStax(destino, fecha, vehiculos);
            return null;
        });
    }

    /**
     * Añade un vehículo a un XML existente.
     *
     * @param xml      ruta del fichero
     * @param vehiculo vehículo a insertar
     * @throws TallerException si el vehículo ya existe o falla el fichero
     */
    public void anadirVehiculo(Path xml, Vehiculo vehiculo) throws TallerException {
        ejecutar(xml, () -> {
            escritor.anadirVehiculo(xml, vehiculo);
            return null;
        });
    }

    /**
     * Modifica el kilometraje de un vehículo en el XML.
     *
     * @param xml      ruta del archivo
     * @param id       identificador del vehículo
     * @param nuevosKm nuevo kilometraje
     * @return {@code true} si se actualizó
     * @throws TallerException si no existe o falla la operación
     */
    public boolean actualizarKilometros(Path xml, int id, int nuevosKm) throws TallerException {
        return ejecutar(xml, () -> escritor.actualizarKilometros(xml, id, nuevosKm));
    }

    /**
     * Elimina un vehículo por ID del XML.
     *
     * @param xml ruta del fichero
     * @param id  identificador
     * @return {@code true} si se eliminó
     * @throws TallerException si falla la operación
     */
    public boolean eliminarVehiculo(Path xml, int id) throws TallerException {
        return ejecutar(xml, () -> escritor.eliminarVehiculo(xml, id));
    }

    /**
     * Exporta el XML mediante una plantilla XSLT (HTML o CSV).
     *
     * @param xml     fichero origen
     * @param hoja    plantilla XSLT
     * @param destino ruta del archivo generado
     * @throws TallerException si falla la transformación
     */
    public void exportar(Path xml, Path hoja, Path destino) throws TallerException {
        ejecutar(xml, () -> {
            conversor.transformar(xml, hoja, destino);
            return null;
        });
    }

    /**
     * Exporta el XML a formato JSON.
     *
     * @param xml     archivo origen
     * @param destino archivo JSON generado
     * @throws TallerException si falla la conversión
     */
    public void exportarJson(Path xml, Path destino) throws TallerException {
        ejecutar(xml, () -> {
            conversor.aJson(xml, destino);
            return null;
        });
    }

    // ================================================================ GESTIÓN
    // CENTRALIZADA DE EXCEPCIONES

    /**
     * Ejecuta una acción sensible a fallos técnicos y los captura de lo más
     * específico a lo más general.
     */
    private <T> T ejecutar(Path fichero, Operacion<T> operacion) throws TallerException {
        String nombre = fichero.getFileName().toString(); // Se muestra solo el nombre simple al usuario
        try {
            return operacion.ejecutar();

            // 1. Excepciones de ficheros: de la más concreta a la más general
        } catch (NoSuchFileException e) {
            throw error("No existe el fichero «" + nombre + "».", e);
        } catch (AccessDeniedException e) {
            throw error("No tienes permiso para acceder a «" + nombre + "».", e);
        } catch (FileAlreadyExistsException e) {
            throw error("El fichero «" + nombre + "» ya existe.", e);
        } catch (IOException e) {
            throw error("No se pudo leer o escribir «" + nombre + "».", e);

            // 2. Excepciones de XML
        } catch (SAXParseException e) {
            throw error("El XML de «" + nombre + "» no está bien formado o no está permitido "
                    + "(línea " + e.getLineNumber() + ", columna " + e.getColumnNumber() + ").", e);
        } catch (SAXException | XMLStreamException e) {
            throw error("El contenido XML de «" + nombre + "» no es válido o no está permitido.", e);
        } catch (TransformerException | ParserConfigurationException | XPathExpressionException
                | XPathFactoryConfigurationException e) {
            throw error("Error interno al procesar el XML de «" + nombre + "».", e);

            // 3. Excepciones de datos: NumberFormatException es subclase de
            // IllegalArgumentException
        } catch (NumberFormatException e) {
            throw error("Hay un número con formato incorrecto en «" + nombre + "».", e);
        } catch (IllegalArgumentException e) {
            throw error("Datos no válidos en «" + nombre + "»: " + e.getMessage(), e);

            // 4. Último recurso general
        } catch (Exception e) {
            throw error("Error inesperado al trabajar con «" + nombre + "».", e);
        }
    }

    private TallerException error(String mensajeUsuario, Exception causa) {
        LOG.log(Level.WARNING, "{0} | Causa técnica: {1}", new Object[] { mensajeUsuario, causa });
        LOG.log(Level.FINE, "Traza técnica detallada", causa);
        return new TallerException(mensajeUsuario, causa);
    }
}
