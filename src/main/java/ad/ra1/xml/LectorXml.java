package ad.ra1.xml;

import ad.ra1.modelo.Vehiculo;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactoryConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Recuperación de información desde ficheros XML.
 * Implementa lectura mediante las tres tecnologías principales de Java (DOM,
 * SAX y StAX)
 * y consultas estructuradas con XPath.
 */
public class LectorXml {

    // ================================================================ DOM

    /**
     * Lee todos los vehículos del taller cargando el árbol DOM en memoria.
     *
     * @param fichero ruta del XML
     * @return lista de vehículos cargados
     * @throws IOException                  error de lectura
     * @throws SAXException                 error de sintaxis XML
     * @throws ParserConfigurationException error de parser
     */
    public List<Vehiculo> leerConDom(Path fichero) throws IOException, SAXException, ParserConfigurationException {
        Document doc = XmlSeguro.parsearDom(fichero);
        NodeList nodos = doc.getElementsByTagName("vehiculo");
        List<Vehiculo> vehiculos = new ArrayList<>();
        for (int i = 0; i < nodos.getLength(); i++) {
            vehiculos.add(aVehiculo((Element) nodos.item(i)));
        }
        return vehiculos;
    }

    /** Mapea un elemento {@code <vehiculo>} del DOM al record {@link Vehiculo}. */
    static Vehiculo aVehiculo(Element e) {
        return new Vehiculo(
                Integer.parseInt(e.getAttribute("id").trim()),
                texto(e, "matricula"),
                texto(e, "modelo"),
                new BigDecimal(texto(e, "coste")),
                Integer.parseInt(texto(e, "kilometros")));
    }

    private static String texto(Element padre, String hijo) {
        NodeList lista = padre.getElementsByTagName(hijo);
        if (lista.getLength() == 0) {
            throw new IllegalArgumentException("Falta el elemento <" + hijo + "> en un vehículo");
        }
        Node nodo = lista.item(0);
        return nodo.getTextContent().trim();
    }

    // ================================================================ SAX

    /**
     * Lee el XML mediante eventos SAX de sólo lectura y bajo consumo de memoria.
     *
     * @param fichero ruta del archivo XML
     * @return lista de vehículos reconstruidos por eventos
     * @throws IOException                  error de lectura
     * @throws SAXException                 error de sintaxis XML
     * @throws ParserConfigurationException fallo de configuración
     */
    public List<Vehiculo> leerConSax(Path fichero) throws IOException, SAXException, ParserConfigurationException {
        SAXParser parser = XmlSeguro.fabricaSax().newSAXParser();
        ManejadorVehiculos manejador = new ManejadorVehiculos();
        try (InputStream entrada = Files.newInputStream(fichero)) {
            parser.parse(entrada, manejador);
        }
        return manejador.vehiculos;
    }

    private static final class ManejadorVehiculos extends DefaultHandler {
        private final List<Vehiculo> vehiculos = new ArrayList<>();
        private final StringBuilder texto = new StringBuilder();
        private int id;
        private String matricula;
        private String modelo;
        private BigDecimal coste;
        private int kilometros;

        @Override
        public void startElement(String uri, String localName, String qName, Attributes atributos) {
            texto.setLength(0);
            if (qName.equals("vehiculo")) {
                id = Integer.parseInt(atributos.getValue("id").trim());
                matricula = null;
                modelo = null;
                coste = null;
                kilometros = 0;
            }
        }

        @Override
        public void characters(char[] ch, int start, int length) {
            texto.append(ch, start, length);
        }

        @Override
        public void endElement(String uri, String localName, String qName) {
            String contenido = texto.toString().trim();
            switch (qName) {
                case "matricula" -> matricula = contenido;
                case "modelo" -> modelo = contenido;
                case "coste" -> coste = new BigDecimal(contenido);
                case "kilometros" -> kilometros = Integer.parseInt(contenido);
                case "vehiculo" -> vehiculos.add(new Vehiculo(id, matricula, modelo, coste, kilometros));
                default -> {
                    /* elementos de nivel superior se ignoran */ }
            }
        }
    }

    // ================================================================ StAX

    /**
     * Lee el XML mediante un cursor de eventos StAX ("pull parser").
     *
     * @param fichero ruta del XML
     * @return lista de vehículos parseados
     * @throws IOException        error de lectura
     * @throws XMLStreamException error de procesamiento de flujo XML
     */
    public List<Vehiculo> leerConStax(Path fichero) throws IOException, XMLStreamException {
        List<Vehiculo> vehiculos = new ArrayList<>();
        try (InputStream entrada = Files.newInputStream(fichero)) {
            XMLStreamReader lector = XmlSeguro.fabricaStax().createXMLStreamReader(entrada);
            try {
                int id = 0;
                String matricula = null;
                String modelo = null;
                BigDecimal coste = null;
                int km = 0;

                while (lector.hasNext()) {
                    int evento = lector.next();
                    if (evento == XMLStreamConstants.START_ELEMENT) {
                        switch (lector.getLocalName()) {
                            case "vehiculo" -> {
                                id = Integer.parseInt(lector.getAttributeValue(null, "id").trim());
                                matricula = null;
                                modelo = null;
                                coste = null;
                                km = 0;
                            }
                            case "matricula" -> matricula = lector.getElementText().trim();
                            case "modelo" -> modelo = lector.getElementText().trim();
                            case "coste" -> coste = new BigDecimal(lector.getElementText().trim());
                            case "kilometros" -> km = Integer.parseInt(lector.getElementText().trim());
                            default -> {
                            }
                        }
                    } else if (evento == XMLStreamConstants.END_ELEMENT && "vehiculo".equals(lector.getLocalName())) {
                        vehiculos.add(new Vehiculo(id, matricula, modelo, coste, km));
                    }
                }
            } finally {
                lector.close();
            }
        }
        return vehiculos;
    }

    // ================================================================ XPath

    /**
     * Extrae el atributo de fecha de la raíz del taller mediante XPath.
     *
     * @param fichero ruta del fichero
     * @return cadena con la fecha
     * @throws Exception si falla la consulta
     */
    public String obtenerFechaTaller(Path fichero) throws Exception {
        Document doc = XmlSeguro.parsearDom(fichero);
        XPath xpath = XmlSeguro.fabricaXPath().newXPath();
        return xpath.evaluate("/taller/@fecha", doc);
    }

    /**
     * Busca un vehículo por su atributo {@code id} usando una consulta XPath por
     * atributo.
     *
     * @param fichero ruta del archivo
     * @param id      identificador a buscar
     * @return el vehículo encontrado o null si no existe
     * @throws Exception si falla el parsing o XPath
     */
    public Vehiculo buscarPorIdXPath(Path fichero, int id) throws Exception {
        Document doc = XmlSeguro.parsearDom(fichero);
        XPath xpath = XmlSeguro.fabricaXPath().newXPath();
        String expresion = String.format("/taller/vehiculo[@id='%d']", id);
        Node nodo = (Node) xpath.evaluate(expresion, doc, XPathConstants.NODE);
        return nodo != null ? aVehiculo((Element) nodo) : null;
    }

    /**
     * Filtra vehículos cuyo coste de reparación supere un importe mínimo usando
     * variable XPath parametrizada ($min).
     *
     * @param fichero     archivo XML
     * @param costeMinimo valor mínimo de coste
     * @return lista de vehículos que cumplen la condición
     * @throws Exception si falla la ejecución XPath
     */
    public List<Vehiculo> filtrarPorCosteMinimo(Path fichero, BigDecimal costeMinimo) throws Exception {
        Document doc = XmlSeguro.parsearDom(fichero);
        XPath xpath = XmlSeguro.fabricaXPath().newXPath();
        xpath.setXPathVariableResolver(qName -> "min".equals(qName.getLocalPart()) ? costeMinimo.doubleValue() : null);

        NodeList nodos = (NodeList) xpath.evaluate("/taller/vehiculo[number(coste) > $min]", doc,
                XPathConstants.NODESET);
        List<Vehiculo> resultado = new ArrayList<>();
        for (int i = 0; i < nodos.getLength(); i++) {
            resultado.add(aVehiculo((Element) nodos.item(i)));
        }
        return resultado;
    }
}
