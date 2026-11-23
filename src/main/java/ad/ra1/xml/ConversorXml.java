package ad.ra1.xml;

import ad.ra1.ficheros.GestorFicheros;
import ad.ra1.modelo.Vehiculo;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.stream.XMLStreamException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Conversión de ficheros XML a otros formatos habituales:
 * <ul>
 * <li><b>XML a HTML y XML a CSV:</b> aplicando hojas de transformación XSLT 1.0
 * del JDK.</li>
 * <li><b>XML a JSON:</b> leyendo el XML con StAX y generando la estructura JSON
 * directamente
 * en Java con escapado manual seguro de caracteres especiales sin requerir
 * dependencias externas.</li>
 * </ul>
 */
public class ConversorXml {

    private final GestorFicheros gestor = new GestorFicheros();

    /**
     * Transforma un archivo XML aplicando una hoja XSLT y guarda el resultado de
     * manera atómica.
     *
     * @param xml     ruta del XML de origen
     * @param hoja    ruta de la plantilla XSLT (.xsl)
     * @param destino ruta del fichero resultante
     * @throws IOException                  fallo de lectura o escritura
     * @throws SAXException                 error de parsing XML
     * @throws ParserConfigurationException error de configuración DOM
     * @throws TransformerException         error durante la transformación XSLT
     */
    public void transformar(Path xml, Path hoja, Path destino)
            throws IOException, SAXException, ParserConfigurationException, TransformerException {
        Document origen = XmlSeguro.parsearDom(xml);
        Transformer transformador = XmlSeguro.fabricaTransformer().newTransformer(new StreamSource(hoja.toFile()));

        Path temporal = gestor.crearTemporalJuntoA(destino);
        try {
            try (OutputStream salida = Files.newOutputStream(temporal)) {
                transformador.transform(new DOMSource(origen), new StreamResult(salida));
            }
            gestor.reemplazar(temporal, destino);
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    /**
     * Convierte el XML de vehículos a formato JSON usando StAX para leer los datos.
     *
     * @param xml     archivo XML de origen
     * @param destino archivo JSON resultante
     * @throws IOException        error de E/S
     * @throws XMLStreamException error de lectura StAX
     */
    public void aJson(Path xml, Path destino) throws IOException, XMLStreamException {
        List<Vehiculo> vehiculos = new LectorXml().leerConStax(xml);
        String json = construirJson(vehiculos);

        Path temporal = gestor.crearTemporalJuntoA(destino);
        try {
            Files.writeString(temporal, json, StandardCharsets.UTF_8);
            gestor.reemplazar(temporal, destino);
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    /**
     * Construye la representación textual JSON de la lista de vehículos.
     *
     * @param vehiculos lista de vehículos
     * @return cadena formateada en JSON
     */
    public static String construirJson(List<Vehiculo> vehiculos) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n  \"vehiculos\": [\n");
        for (int i = 0; i < vehiculos.size(); i++) {
            Vehiculo v = vehiculos.get(i);
            sb.append("    {")
                    .append("\"id\": ").append(v.id()).append(", ")
                    .append("\"matricula\": \"").append(escaparJson(v.matricula())).append("\", ")
                    .append("\"modelo\": \"").append(escaparJson(v.modelo())).append("\", ")
                    .append("\"coste\": ").append(v.coste().toPlainString()).append(", ")
                    .append("\"kilometros\": ").append(v.kilometros())
                    .append("}");
            sb.append(i < vehiculos.size() - 1 ? ",\n" : "\n");
        }
        sb.append("  ]\n}\n");
        return sb.toString();
    }

    /**
     * Escapa caracteres especiales (comillas, barras invertidas, saltos de línea y
     * control)
     * para asegurar que el JSON generado sea 100% válido sintácticamente.
     *
     * @param texto texto original
     * @return texto escapado
     */
    public static String escaparJson(String texto) {
        if (texto == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(texto.length() + 8);
        for (char c : texto.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }
}
