package ad.ra1.xml;

import org.w3c.dom.Document;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.stream.XMLInputFactory;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerFactory;
import javax.xml.xpath.XPathFactory;
import javax.xml.xpath.XPathFactoryConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Fábricas seguras de analizadores y transformadores XML.
 * Configuran las herramientas para deshabilitar declaraciones {@code DOCTYPE} y
 * entidades externas,
 * bloqueando de raíz vulnerabilidades de inyección XML y ataques <b>XXE</b>
 * (XML External Entity).
 */
public final class XmlSeguro {

    private XmlSeguro() {
    }

    /**
     * Construye una factoría DOM con mitigación integral de ataques XXE.
     *
     * @return fábrica segura de {@link DocumentBuilderFactory}
     * @throws ParserConfigurationException si falla la configuración de seguridad
     */
    public static DocumentBuilderFactory fabricaDom() throws ParserConfigurationException {
        DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
        f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        f.setXIncludeAware(false);
        f.setExpandEntityReferences(false);
        return f;
    }

    /**
     * Factoría SAX segura que desactiva DTD externos.
     *
     * @return factoría segura {@link SAXParserFactory}
     * @throws ParserConfigurationException error de configuración del parser
     * @throws SAXException                 error de configuración SAX
     */
    public static SAXParserFactory fabricaSax() throws ParserConfigurationException, SAXException {
        SAXParserFactory f = SAXParserFactory.newInstance();
        f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        return f;
    }

    /**
     * Factoría StAX segura que desactiva entidades externas.
     *
     * @return factoría de flujos {@link XMLInputFactory}
     */
    public static XMLInputFactory fabricaStax() {
        XMLInputFactory f = XMLInputFactory.newFactory();
        f.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        f.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        return f;
    }

    /**
     * Factoría de transformaciones XSLT sin acceso a hojas de estilo o DTD remotos.
     *
     * @return factoría {@link TransformerFactory}
     * @throws TransformerConfigurationException si no se pueden fijar los
     *                                           parámetros
     */
    public static TransformerFactory fabricaTransformer() throws TransformerConfigurationException {
        TransformerFactory f = TransformerFactory.newInstance();
        f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        f.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        f.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");
        return f;
    }

    /**
     * Factoría XPath con procesamiento seguro activo.
     *
     * @return factoría {@link XPathFactory}
     * @throws XPathFactoryConfigurationException error al crear la fábrica
     */
    public static XPathFactory fabricaXPath() throws XPathFactoryConfigurationException {
        XPathFactory f = XPathFactory.newInstance();
        f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        return f;
    }

    /**
     * Parsea un fichero XML y genera su árbol DOM completo aplicando validación
     * segura.
     *
     * @param fichero ruta del archivo XML a parsear
     * @return documento DOM parseado
     * @throws IOException                  error de lectura
     * @throws SAXException                 error de sintaxis XML o DTD no permitido
     * @throws ParserConfigurationException error de parser
     */
    public static Document parsearDom(Path fichero) throws IOException, SAXException, ParserConfigurationException {
        DocumentBuilder constructor = fabricaDom().newDocumentBuilder();
        constructor.setErrorHandler(new DefaultHandler());
        try (InputStream entrada = Files.newInputStream(fichero)) {
            return constructor.parse(entrada);
        }
    }
}
