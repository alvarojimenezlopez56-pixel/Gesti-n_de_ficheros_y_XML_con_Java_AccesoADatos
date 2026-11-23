package ad.ra1.xml;

import ad.ra1.ficheros.GestorFicheros;
import ad.ra1.modelo.Vehiculo;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/**
 * Almacenamiento y modificación de ficheros XML.
 * <p>
 * Regla de oro: <b>nunca construir XML concatenando cadenas</b>; se utilizan
 * las API del JDK
 * para que los caracteres especiales ({@code & < > "}) se escapen
 * automáticamente.
 * </p>
 * <p>
 * Todas las escrituras se realizan sobre un fichero temporal y luego se realiza
 * un reemplazo
 * atómico para evitar archivos a medio escribir.
 * </p>
 */
public class EscritorXml {

    private final GestorFicheros gestor = new GestorFicheros();

    // ================================================================ DOM

    /**
     * Escribe un documento XML completo a partir de una lista de vehículos usando
     * DOM y un Transformer.
     *
     * @param destino   ruta del fichero resultante
     * @param fecha     fecha del registro del taller
     * @param vehiculos lista de vehículos a guardar
     * @throws IOException                  error de E/S
     * @throws ParserConfigurationException fallo del constructor DOM
     * @throws TransformerException         error al volcar el árbol a fichero
     */
    public void escribirConDom(Path destino, LocalDate fecha, List<Vehiculo> vehiculos)
            throws IOException, ParserConfigurationException, TransformerException {
        Document doc = XmlSeguro.fabricaDom().newDocumentBuilder().newDocument();
        Element raiz = doc.createElement("taller");
        raiz.setAttribute("fecha", fecha.toString());
        doc.appendChild(raiz);

        for (Vehiculo v : vehiculos) {
            raiz.appendChild(crearElemento(doc, v));
        }
        guardar(doc, destino);
    }

    /**
     * Añade un nuevo vehículo a un XML ya existente mediante DOM.
     *
     * @param fichero archivo XML a modificar
     * @param nuevo   vehículo a añadir
     * @throws IOException                  fallo de lectura o escritura
     * @throws SAXException                 error de parseo
     * @throws ParserConfigurationException error de configuración
     * @throws TransformerException         error al guardar
     * @throws IllegalArgumentException     si ya existe un vehículo con el mismo ID
     */
    public void anadirVehiculo(Path fichero, Vehiculo nuevo)
            throws IOException, SAXException, ParserConfigurationException, TransformerException {
        Document doc = XmlSeguro.parsearDom(fichero);
        if (buscarElemento(doc, nuevo.id()) != null) {
            throw new IllegalArgumentException("Ya existe un vehículo con ID " + nuevo.id());
        }
        doc.getDocumentElement().appendChild(crearElemento(doc, nuevo));
        guardar(doc, fichero);
    }

    /**
     * Modifica el kilometraje de un vehículo existente.
     *
     * @param fichero  archivo XML
     * @param id       identificador del vehículo
     * @param nuevosKm nuevo valor de kilómetros
     * @return {@code true} si se actualizó, {@code false} si no se encontró el ID
     * @throws IOException                  fallo de E/S
     * @throws SAXException                 error XML
     * @throws ParserConfigurationException error DOM
     * @throws TransformerException         error de transformación
     */
    public boolean actualizarKilometros(Path fichero, int id, int nuevosKm)
            throws IOException, SAXException, ParserConfigurationException, TransformerException {
        if (nuevosKm < 0) {
            throw new IllegalArgumentException("El kilometraje no puede ser negativo");
        }
        Document doc = XmlSeguro.parsearDom(fichero);
        Element v = buscarElemento(doc, id);
        if (v == null) {
            return false;
        }
        v.getElementsByTagName("kilometros").item(0).setTextContent(Integer.toString(nuevosKm));
        guardar(doc, fichero);
        return true;
    }

    /**
     * Elimina un vehículo por ID del XML.
     *
     * @param fichero ruta del XML
     * @param id      identificador a borrar
     * @return {@code true} si existía y se eliminó, {@code false} si no existía
     * @throws IOException                  error de E/S
     * @throws SAXException                 error XML
     * @throws ParserConfigurationException error DOM
     * @throws TransformerException         error al guardar
     */
    public boolean eliminarVehiculo(Path fichero, int id)
            throws IOException, SAXException, ParserConfigurationException, TransformerException {
        Document doc = XmlSeguro.parsearDom(fichero);
        Element v = buscarElemento(doc, id);
        if (v == null) {
            return false;
        }
        v.getParentNode().removeChild(v);
        guardar(doc, fichero);
        return true;
    }

    // ================================================================ StAX

    /**
     * Genera un fichero XML escribiendo etiqueta a etiqueta con StAX ("pull/push
     * stream").
     *
     * @param destino   ruta del archivo a crear
     * @param fecha     fecha del taller
     * @param vehiculos lista de vehículos a escribir
     * @throws IOException        error al crear archivo
     * @throws XMLStreamException error de escritura de flujo XML
     */
    public void escribirConStax(Path destino, LocalDate fecha, List<Vehiculo> vehiculos)
            throws IOException, XMLStreamException {
        Path temporal = gestor.crearTemporalJuntoA(destino);
        XMLOutputFactory factoria = XMLOutputFactory.newFactory();
        try {
            try (OutputStream out = Files.newOutputStream(temporal)) {
                XMLStreamWriter w = factoria.createXMLStreamWriter(out, "UTF-8");
                w.writeStartDocument("UTF-8", "1.0");
                w.writeCharacters("\n");
                w.writeStartElement("taller");
                w.writeAttribute("fecha", fecha.toString());

                for (Vehiculo v : vehiculos) {
                    w.writeCharacters("\n    ");
                    w.writeStartElement("vehiculo");
                    w.writeAttribute("id", Integer.toString(v.id()));

                    escribirCampoStax(w, "matricula", v.matricula());
                    escribirCampoStax(w, "modelo", v.modelo());

                    w.writeCharacters("\n        ");
                    w.writeStartElement("coste");
                    w.writeAttribute("moneda", "EUR");
                    w.writeCharacters(v.coste().toPlainString());
                    w.writeEndElement();

                    escribirCampoStax(w, "kilometros", Integer.toString(v.kilometros()));

                    w.writeCharacters("\n    ");
                    w.writeEndElement();
                }

                w.writeCharacters("\n");
                w.writeEndElement();
                w.writeEndDocument();
                w.flush();
                w.close();
            }
            gestor.reemplazar(temporal, destino);
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    private void escribirCampoStax(XMLStreamWriter w, String nombre, String valor) throws XMLStreamException {
        w.writeCharacters("\n        ");
        w.writeStartElement(nombre);
        w.writeCharacters(valor); // StAX escapa &, <, > automáticamente
        w.writeEndElement();
    }

    // ================================================================ UTILIDADES
    // DOM

    private Element crearElemento(Document doc, Vehiculo v) {
        Element el = doc.createElement("vehiculo");
        el.setAttribute("id", Integer.toString(v.id()));

        Element matricula = doc.createElement("matricula");
        matricula.setTextContent(v.matricula());
        el.appendChild(matricula);

        Element modelo = doc.createElement("modelo");
        modelo.setTextContent(v.modelo()); // DOM escapa &, <, >, " automáticamente
        el.appendChild(modelo);

        Element coste = doc.createElement("coste");
        coste.setAttribute("moneda", "EUR");
        coste.setTextContent(v.coste().toPlainString());
        el.appendChild(coste);

        Element km = doc.createElement("kilometros");
        km.setTextContent(Integer.toString(v.kilometros()));
        el.appendChild(km);

        return el;
    }

    private Element buscarElemento(Document doc, int id) {
        NodeList lista = doc.getElementsByTagName("vehiculo");
        String idStr = Integer.toString(id);
        for (int i = 0; i < lista.getLength(); i++) {
            Element e = (Element) lista.item(i);
            if (e.getAttribute("id").trim().equals(idStr)) {
                return e;
            }
        }
        return null;
    }

    private void guardar(Document doc, Path destino) throws IOException, TransformerException {
        Path temporal = gestor.crearTemporalJuntoA(destino);
        try {
            Transformer t = XmlSeguro.fabricaTransformer().newTransformer();
            t.setOutputProperty(OutputKeys.INDENT, "yes");
            t.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            t.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

            try (OutputStream out = Files.newOutputStream(temporal)) {
                t.transform(new DOMSource(doc), new StreamResult(out));
            }
            gestor.reemplazar(temporal, destino);
        } finally {
            Files.deleteIfExists(temporal);
        }
    }
}
