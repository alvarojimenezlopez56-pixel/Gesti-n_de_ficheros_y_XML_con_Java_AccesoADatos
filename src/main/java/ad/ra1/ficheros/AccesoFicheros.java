package ad.ra1.ficheros;

import ad.ra1.modelo.Vehiculo;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Demuestra distintas formas de acceso a ficheros:
 * <ul>
 * <li><b>Texto secuencial:</b> BufferedReader, Files.readAllLines, Files.lines,
 * CSV.</li>
 * <li><b>Binario secuencial:</b> DataOutputStream / DataInputStream con
 * registro de longitud fija.</li>
 * <li><b>Binario aleatorio:</b> RandomAccessFile y cálculo de posición de salto
 * con {@code seek()}.</li>
 * </ul>
 */
public final class AccesoFicheros {

    /** Caracteres asignados a la matrícula en el registro binario fijo. */
    public static final int CARACTERES_MATRICULA = 10;

    /** Caracteres asignados al modelo en el registro binario fijo. */
    public static final int CARACTERES_MODELO = 30;

    /**
     * Tamaño en bytes de cada registro binario:
     * id (4) + matrícula (10*2=20) + modelo (30*2=60) + coste (8) + kilometros (4)
     * = 96 bytes.
     */
    public static final int TAM_REGISTRO = 4 + 2 * CARACTERES_MATRICULA + 2 * CARACTERES_MODELO + 8 + 4;

    /**
     * Desplazamiento en bytes del campo kilometros dentro de cada registro (últimos
     * 4 bytes).
     */
    public static final int OFFSET_KILOMETROS = TAM_REGISTRO - 4;

    // ================================================================ TEXTO
    // SECUENCIAL

    /**
     * Lee un fichero de texto línea por línea usando un BufferedReader.
     * Ideal para ficheros grandes ya que solo mantiene una línea a la vez en
     * memoria.
     *
     * @param fichero ruta del fichero de texto
     * @return lista de líneas leídas
     * @throws IOException si falla la lectura
     */
    public List<String> leerLineasBuffered(Path fichero) throws IOException {
        List<String> lineas = new ArrayList<>();
        try (BufferedReader lector = Files.newBufferedReader(fichero, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                lineas.add(linea);
            }
        }
        return lineas;
    }

    /**
     * Lee todo el contenido del fichero en memoria de una sola vez.
     *
     * @param fichero ruta del fichero
     * @return lista de líneas completas
     * @throws IOException si falla la lectura
     */
    public List<String> leerLineasEnMemoria(Path fichero) throws IOException {
        return Files.readAllLines(fichero, StandardCharsets.UTF_8);
    }

    /**
     * Cuenta el número de líneas mediante un Stream funcional perezoso.
     *
     * @param fichero ruta del fichero
     * @return número total de líneas
     * @throws IOException si ocurre un fallo al abrir el stream
     */
    public long contarLineas(Path fichero) throws IOException {
        try (Stream<String> flujo = Files.lines(fichero, StandardCharsets.UTF_8)) {
            return flujo.count();
        }
    }

    /**
     * Escribe líneas de texto en codificación UTF-8.
     *
     * @param fichero ruta destino
     * @param lineas  líneas a escribir
     * @param anadir  {@code true} para añadir al final (APPEND); {@code false} para
     *                sustituir
     * @throws IOException si falla la escritura
     */
    public void escribirLineas(Path fichero, List<String> lineas, boolean anadir) throws IOException {
        StandardOpenOption modo = anadir ? StandardOpenOption.APPEND : StandardOpenOption.TRUNCATE_EXISTING;
        Files.write(fichero, lineas, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.WRITE, modo);
    }

    /**
     * Lee un fichero CSV de vehículos con delimitador ';' y cabecera
     * {@code id;matricula;modelo;coste;kilometros}.
     *
     * @param fichero ruta del archivo CSV
     * @return lista de objetos {@link Vehiculo}
     * @throws IOException              si falla la lectura
     * @throws IllegalArgumentException si alguna línea tiene un número erróneo de
     *                                  columnas o formato numérico inválido
     */
    public List<Vehiculo> leerCsv(Path fichero) throws IOException {
        List<Vehiculo> vehiculos = new ArrayList<>();
        List<String> lineas = leerLineasBuffered(fichero);
        for (int i = 1; i < lineas.size(); i++) {
            String linea = lineas.get(i);
            if (linea.isBlank()) {
                continue;
            }
            String[] campos = linea.split(";", -1);
            if (campos.length != 5) {
                throw new IllegalArgumentException(
                        "Línea " + (i + 1) + ": se esperaban 5 columnas y hay " + campos.length);
            }
            try {
                int id = Integer.parseInt(campos[0].trim());
                String matricula = campos[1].trim();
                String modelo = campos[2].trim();
                BigDecimal coste = new BigDecimal(campos[3].trim());
                int km = Integer.parseInt(campos[4].trim());
                vehiculos.add(new Vehiculo(id, matricula, modelo, coste, km));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Línea " + (i + 1) + ": número con formato incorrecto", e);
            }
        }
        return vehiculos;
    }

    // ================================================================ BINARIO
    // SECUENCIAL

    /**
     * Vuelca la lista de vehículos a un fichero binario secuencial con registros de
     * longitud fija (96 bytes).
     *
     * @param fichero   ruta del fichero binario
     * @param vehiculos lista de vehículos a escribir
     * @throws IOException si ocurre un fallo de escritura
     */
    public void escribirBinario(Path fichero, List<Vehiculo> vehiculos) throws IOException {
        try (DataOutputStream salida = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(fichero)))) {
            for (Vehiculo v : vehiculos) {
                salida.writeInt(v.id());
                escribirTextoFijo(salida, v.matricula(), CARACTERES_MATRICULA);
                escribirTextoFijo(salida, v.modelo(), CARACTERES_MODELO);
                salida.writeDouble(v.coste().doubleValue());
                salida.writeInt(v.kilometros());
            }
        }
    }

    /**
     * Lee un fichero binario secuencial completo cargando los vehículos en una
     * lista.
     *
     * @param fichero ruta del fichero binario
     * @return lista de objetos {@link Vehiculo} leídos
     * @throws IOException si el archivo está corrupto o no se puede leer
     */
    public List<Vehiculo> leerBinario(Path fichero) throws IOException {
        List<Vehiculo> resultado = new ArrayList<>();
        try (DataInputStream entrada = new DataInputStream(new BufferedInputStream(Files.newInputStream(fichero)))) {
            while (true) {
                try {
                    int id = entrada.readInt();
                    String matricula = leerTextoFijo(entrada, CARACTERES_MATRICULA);
                    String modelo = leerTextoFijo(entrada, CARACTERES_MODELO);
                    double costeDbl = entrada.readDouble();
                    int km = entrada.readInt();
                    BigDecimal coste = BigDecimal.valueOf(costeDbl).setScale(2, RoundingMode.HALF_UP);
                    resultado.add(new Vehiculo(id, matricula, modelo, coste, km));
                } catch (EOFException e) {
                    break;
                }
            }
        }
        return resultado;
    }

    // ================================================================ BINARIO DE
    // ACCESO ALEATORIO

    /**
     * Cuenta cuántos registros completos contiene un fichero binario.
     *
     * @param fichero ruta del fichero binario
     * @return número de registros
     * @throws IOException si falla al obtener el tamaño del fichero
     */
    public long contarRegistros(Path fichero) throws IOException {
        return Files.size(fichero) / TAM_REGISTRO;
    }

    /**
     * Lee un registro concreto en la posición {@code indice} sin necesidad de leer
     * los anteriores.
     *
     * @param fichero ruta del fichero
     * @param indice  posición cero-indexada del registro
     * @return el objeto {@link Vehiculo} situado en esa posición
     * @throws IOException si ocurre un fallo al posicionar el puntero o leer
     */
    public Vehiculo leerRegistro(Path fichero, int indice) throws IOException {
        try (RandomAccessFile f = new RandomAccessFile(fichero.toFile(), "r")) {
            comprobarIndice(f, indice);
            f.seek((long) indice * TAM_REGISTRO);
            int id = f.readInt();
            String matricula = leerTextoFijo(f, CARACTERES_MATRICULA);
            String modelo = leerTextoFijo(f, CARACTERES_MODELO);
            double costeDbl = f.readDouble();
            int km = f.readInt();
            BigDecimal coste = BigDecimal.valueOf(costeDbl).setScale(2, RoundingMode.HALF_UP);
            return new Vehiculo(id, matricula, modelo, coste, km);
        }
    }

    /**
     * Modifica directamente en el disco el kilometraje de un vehículo mediante
     * acceso aleatorio con {@code seek()}.
     *
     * @param fichero  ruta del archivo binario
     * @param indice   posición del vehículo
     * @param nuevosKm nuevo valor de kilometraje
     * @throws IOException si falla el acceso
     */
    public void actualizarKilometros(Path fichero, int indice, int nuevosKm) throws IOException {
        if (nuevosKm < 0) {
            throw new IllegalArgumentException("El kilometraje no puede ser negativo");
        }
        try (RandomAccessFile f = new RandomAccessFile(fichero.toFile(), "rw")) {
            comprobarIndice(f, indice);
            f.seek((long) indice * TAM_REGISTRO + OFFSET_KILOMETROS);
            f.writeInt(nuevosKm);
        }
    }

    // ================================================================ HELPERS
    // LONGITUD FIJA

    private static void escribirTextoFijo(DataOutput salida, String texto, int maxChars) throws IOException {
        String t = texto == null ? "" : texto;
        if (t.length() > maxChars) {
            t = t.substring(0, maxChars);
        }
        salida.writeChars(t);
        for (int i = t.length(); i < maxChars; i++) {
            salida.writeChar(' '); // relleno con espacios
        }
    }

    private static String leerTextoFijo(DataInput entrada, int maxChars) throws IOException {
        char[] chars = new char[maxChars];
        for (int i = 0; i < maxChars; i++) {
            chars[i] = entrada.readChar();
        }
        return new String(chars).trim();
    }

    private static void comprobarIndice(RandomAccessFile f, int indice) throws IOException {
        long total = f.length() / TAM_REGISTRO;
        if (indice < 0 || indice >= total) {
            throw new IndexOutOfBoundsException(
                    "Índice " + indice + " fuera de rango (total registros: " + total + ")");
        }
    }
}
