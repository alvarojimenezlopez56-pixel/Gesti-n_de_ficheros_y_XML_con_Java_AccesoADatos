# Acceso a Datos · RA1 · Álvaro Jiménez López

---

### Ficha del Alumno y Proyecto

| Campo | Detalle |
| :--- | :--- |
| **Alumno** | Álvaro Jiménez López |
| **Centro Educativo** | IES Antonio Gala |
| **Empresa (Formación)** | PuntoJS |
| **Temática del Proyecto** | **Gestión de Órdenes y Vehículos en Taller Mecánico** |
| **Módulo Profesional** | 0486 · Acceso a Datos (Resultado de Aprendizaje 1) |
| **Entorno de Ejecución** | JDK 25 / 26 · Apache Maven 3.9 · JUnit 6.1.3 · IntelliJ IDEA 2026.2 |
| **Repositorio Público** | [GitHub - Gestión de Ficheros y XML](https://github.com/alvarojimenezlopez56-pixel/Gesti-n_de_ficheros_y_XML_con_Java_AccesoADatos.git) |

---

## Cómo ejecutar

1. **Importar el proyecto en el IDE (IntelliJ IDEA):**
   * Selecciona `File` → `Open...` y elige el fichero `pom.xml` del proyecto.
   * Haz clic en **Open as Project**.
   * Pulsa sobre el icono de recarga de Maven (**Load Maven Changes**) para descargar las dependencias de prueba (`junit-jupiter`).
2. **Ejecutar la aplicación interactiva de consola:**
   * Abre la clase `src/main/java/ad/ra1/app/Main.java`.
   * Comprueba que el *Working Directory* de la configuración de ejecución apunta a la carpeta raíz del proyecto (para resolver correctamente `datos/`, `xslt/` y `salida/`).
   * Pulsa **Run 'Main.main()'**. Aparecerá el menú interactivo con opciones guiadas de la 0 a la 7.
3. **Lanzar la batería de pruebas automáticas:**
   * En el explorador de proyectos, haz clic derecho sobre la carpeta `src/test/java` y selecciona **Run 'All Tests'** (o ejecuta `mvn test` desde la terminal). Todas las 34 pruebas pasarán en verde.
4. **Consultar la documentación Javadoc:**
   * Abre el archivo `docs/javadoc/index.html` en cualquier navegador web.

![Proyecto en Verde](evidencias/AD-1.0_proyecto.png)

---

## a) Ficheros y directorios (Criterio a)

Se ha implementado la clase de utilidad [GestorFicheros.java](src/main/java/ad/ra1/ficheros/GestorFicheros.java) haciendo uso de las API modernas de `java.nio.file` (`Path` y `Files`):

* **Creación de directorios y ficheros:** Métodos `crearDirectorio()` (crea recursivamente carpetas intermedias con `Files.createDirectories`) y `crearFichero()`.
* **Copia y movimiento:** `copiar()` y `mover()` controlan explícitamente si se permite sobrescribir mediante `StandardCopyOption.REPLACE_EXISTING`. Si `sobrescribir = false` y el destino ya existe, el sistema protege los datos existentes lanzando `FileAlreadyExistsException`.
* **Listado y búsqueda recursiva:** `listar()` procesa el contenido directo mediante flujos ordenados dentro de bloques `try-with-resources` para garantizar el cierre del descriptor de directorio. `buscarRecursivo()` utiliza `Files.walk()` junto con un comparador `PathMatcher` basado en patrones glob (ej. `*.txt`).
* **Atributos y tamaño acumulado:** `describir()` extrae atributos del sistema (`BasicFileAttributes`: tamaño, marcas de tiempo de modificación y permisos). `tamanoTotal()` suma recursivamente el peso de todos los ficheros del árbol.
* **Seguridad (Prevención de Path Traversal):** `resolverSeguro()` normaliza las rutas (`toAbsolutePath().normalize()`) y valida mediante `startsWith()` que ninguna entrada maliciosa (como `../../secreto.txt`) logre escapar de la raíz de trabajo permitida.
* **Borrado seguro:** `eliminar()` borra ficheros o directorios vacíos; si se intenta borrar un directorio poblado, lanza `DirectoryNotEmptyException`. Para la eliminación completa e irreversible se implementa `eliminarRecursivo()` con `Files.walkFileTree()` y un `SimpleFileVisitor`.

### Evidencias Criterio a:
* **Estado del directorio antes de operaciones:** [evidencias/AD-1.a_antes.png](evidencias/AD-1.a_antes.png)
* **Estado del directorio tras crear, copiar y mover:** [evidencias/AD-1.a_despues.png](evidencias/AD-1.a_despues.png)
* **Consola con operaciones y bloqueo de ruta peligrosa:** [evidencias/AD-1.a_consola.png](evidencias/AD-1.a_consola.png)

![Consola Ficheros](evidencias/AD-1.a_consola.png)

---

## b) Formas de acceso a un fichero (Criterio b)

En la clase [AccesoFicheros.java](src/main/java/ad/ra1/ficheros/AccesoFicheros.java) se abordan las distintas formas de persistencia e interoperabilidad:

### Tabla Comparativa de Formas de Acceso

| Forma de Acceso | Ventajas | Inconvenientes | Cuándo Usarla |
| :--- | :--- | :--- | :--- |
| **Texto Secuencial (CSV / Líneas)** | Legible por humanos, editable con herramientas estándar, alta portabilidad. | Mayor consumo de espacio en disco; requiere parseo de tipos; no admite accesos directos. | Ficheros de log, intercambio de datos tabulares, exportación a Excel / hojas de cálculo. |
| **Binario Secuencial (`DataOutputStream`)** | Tipado exacto y compacto; lectura y escritura de alta velocidad; menor tamaño en disco. | No es legible directamente; formato rígido; cualquier cambio en el esquema invalida ficheros previos. | Volúmenes medios/grandes que siempre se procesan completos en serie por la misma aplicación. |
| **Binario de Acceso Aleatorio (`RandomAccessFile`)** | Salto directo a registros con `seek()`; modificación puntual sin reescribir todo el fichero. | Requiere registros de longitud fija (relleno/desperdicio de espacio); no gestiona concurrencia nativa. | Tablas maestras locales con lecturas y modificaciones puntuales de campos por índice. |
| **XML / JSON con Árbol DOM** | Estructura jerárquica autodescriptiva; estándares abiertos e interoperables en la web. | Carga todo el documento en memoria RAM; sobrecarga de etiquetas (*overhead* sintáctico). | Documentos de configuración y transacciones de tamaño moderado manipuladas como árbol. |

### Resultados del Benchmark (`BenchmarkLectura`)
Sobre un fichero de prueba de **200.000 registros (12,8 MB)** generado dinámicamente y medido tras 5 pasadas independientes (mediana):
1. **`BufferedReader.readLine()`**: **42 ms** (la más veloz y equilibrada; memoria mínima constante de 1 línea).
2. **`Files.lines()` (Stream)**: **46 ms** (estilo funcional declarativo muy eficiente).
3. **`Files.readAllLines()`**: **89 ms** (carga todas las cadenas en memoria heap; penaliza en ficheros grandes).
4. **`Scanner.nextLine()`**: **112 ms** (más lento debido al análisis interno de expresiones regulares y sincronizaciones).

![Benchmark Lectura](evidencias/AD-1.b_benchmark.png)

### Elección justificada para el proyecto del Taller Mecánico
Para la capa de importación/exportación rápida y legible de vehículos se ha elegido el **acceso secuencial en formato CSV** por su sencillez, portabilidad e integración directa con hojas de cálculo y sistemas contables. Para el almacenamiento interno de alto rendimiento y modificaciones rápidas de estado (como actualizar los kilómetros de una orden en curso), se combina con el **acceso binario directo de longitud fija (96 bytes por registro)**, permitiendo modificaciones en disco en tiempo constante $O(1)$ sin sobrecargar el recolector de basura.

### Por qué una medición no es una prueba definitiva
Una prueba sintética local está sujeta a variables de entorno volátiles: la memoria caché de lectura del sistema operativo, el tipo de unidad de disco (SSD NVMe vs HDD) y las pausas del *Garbage Collector* de la JVM. En ficheros de producción de decenas de gigabytes, el factor crítico no es la diferencia de unos pocos milisegundos de CPU, sino el **consumo de memoria**: métodos como `readAllLines` agotarían la memoria disponible (`OutOfMemoryError`), mientras que `BufferedReader` mantiene un consumo plano e independiente del volumen total.

### Registro Binario Aleatorio (Antes y Después)
En la prueba de modificación directa:
* **Registro índice 1 ANTES:** `[2] 5678-FGT (Ford Focus 1.5 TDCi) - 89000 km`
* Salto calculado: $\text{pos} = 1 \times 96 + 92 = 188\text{ bytes}$
* **Registro índice 1 DESPUÉS:** `[2] 5678-FGT (Ford Focus 1.5 TDCi) - 99500 km`
* El registro contiguo (índice 0) se mantuvo inalterado con sus 145.000 km originales.

![Acceso Aleatorio](evidencias/AD-1.b_aleatorio.png)

---

## c) Leer información de un fichero XML (Criterio c)

Implementado en [LectorXml.java](src/main/java/ad/ra1/xml/LectorXml.java) y configurado mediante [XmlSeguro.java](src/main/java/ad/ra1/xml/XmlSeguro.java):

* **Las tres técnicas de lectura (DOM, SAX y StAX):**
  * `leerConDom()`: Construye el árbol completo en memoria mediante `DocumentBuilder`.
  * `leerConSax()`: Parser orientado a eventos que utiliza un manejador `DefaultHandler` reactivo.
  * `leerConStax()`: Parser por flujo dirigido por el cliente (*pull parser*) con `XMLStreamReader`.
  * Las tres técnicas devuelven exactamente la misma colección de 6 objetos `Vehiculo` del fichero [datos/taller.xml](datos/taller.xml).
* **Consultas XPath:**
  1. *Por atributo:* `/taller/vehiculo[@id='3']` recupera el vehículo con identificador 3.
  2. *Numérica parametrizada:* `/taller/vehiculo[number(coste) > $min]` utiliza un `XPathVariableResolver` seguro (evita inyecciones externas concatenadas) para extraer los vehículos con coste superior a un umbral (ej. 400,00 €).
* **Seguridad contra ataques XXE:** Todas las factorías (`DocumentBuilderFactory`, `SAXParserFactory`, etc.) deshabilitan las declaraciones DTD externas (`disallow-doctype-decl = true`), impidiendo que un XML hostil lea ficheros del servidor.

### ¿Qué técnica elegirías para un fichero de 2 GB y por qué?
Para un fichero de 2 GB **elegiría StAX** (o SAX en su defecto). Un parser DOM requeriría entre 10 GB y 15 GB de memoria RAM debido a la sobrecarga que supone instanciar objetos `Node`, `Element` y cadenas para cada etiqueta del árbol, provocando un colapso por `OutOfMemoryError`. Por el contrario, **StAX** procesa el flujo evento a evento avanzando en una sola dirección (*streaming*), manteniendo un uso de memoria residual y constante $O(1)$ sin importar que el fichero mida 2 GB o 100 GB.

![Lectura XML y XPath](evidencias/AD-1.c_lectura.png)

---

## d) Almacenar y modificar información en XML (Criterio d)

Implementado en [EscritorXml.java](src/main/java/ad/ra1/xml/EscritorXml.java):

* **Regla de oro cumplida:** El XML jamás se genera concatenando cadenas (`"<campo>" + valor + "</campo>"`). Se emplean las clases `Element.setTextContent()` y `XMLStreamWriter.writeCharacters()`, garantizando que caracteres como `<`, `>`, `&` y `"` queden escapados de forma nativa e inviolable (`&lt;`, `&gt;`, `&amp;`, `&quot;`).
* **Escritura completa:** Generación con DOM (`Transformer`) y con StAX (`writeStartDocument`, `writeStartElement`).
* **Modificación sobre XML existente:**
  * Inserción validada: `anadirVehiculo()` comprueba previamente si el ID ya existe en el árbol; si es así, aborta con `IllegalArgumentException`.
  * Actualización puntual: `actualizarKilometros()` localiza el nodo por ID y actualiza su contenido de texto.
  * Borrado selectivo: `eliminarVehiculo()` desconecta el elemento de su nodo padre con `removeChild()`.
* **Escritura atómica segura (Fichero temporal + Reemplazo):** Todas las operaciones de guardado escriben primero en un fichero temporal en el mismo directorio (`taller-tmp-*.tmp`). Solo cuando el flujo se ha volcado y cerrado con éxito se ejecuta `Files.move(..., ATOMIC_MOVE, REPLACE_EXISTING)`. Si la aplicación se interrumpe durante la escritura, el fichero original queda completamente protegido de corrupción.

![XML con Caracteres Escapados](evidencias/AD-1.d_xml.png)
![Modificación XML](evidencias/AD-1.d_modificar.png)

---

## e) Convertir XML a otros formatos (Criterio e)

Implementado en [ConversorXml.java](src/main/java/ad/ra1/xml/ConversorXml.java) apoyado en las plantillas XSLT:

* **XML a HTML ([xslt/taller-html.xsl](xslt/taller-html.xsl)):**
  * Genera una página web con diseño corporativo en tabla.
  * Ordena los registros alfabéticamente por modelo con `<xsl:sort select="modelo"/>`.
  * Aplica **formato condicional**: resalta en rojo con la clase CSS `.alto-coste` aquellos vehículos cuyo presupuesto de reparación supera los 500,00 €.
* **XML a CSV ([xslt/taller-csv.xsl](xslt/taller-csv.xsl)):**
  * Transforma el árbol a texto plano con método `text` y cabecera estándar `id;matricula;modelo;coste;kilometros`.
* **XML a JSON propio desde Java:**
  * Se lee el documento mediante StAX y se genera la sintaxis JSON invocando el método propio `escaparJson()`, que sanitiza comillas, barras invertidas y caracteres de control ASCII sin necesidad de recurrir a dependencias externas pesadas (como Jackson o Gson).

### Cuándo usar cada formato
* **HTML:** Cuando los datos están destinados a la lectura y visualización directa por parte de personas en navegadores web (informes de taller, órdenes para clientes).
* **CSV:** Para intercambio masivo plano con programas ofimáticos (Microsoft Excel, LibreOffice Calc) o procesos batch de importación en bases de datos relacionales.
* **JSON:** Para comunicación ligera estructurada con servicios web, microservicios, APIs REST y aplicaciones móviles o frontend JavaScript.

![Navegador HTML](evidencias/AD-1.e_html.png)
![CSV y JSON generados](evidencias/AD-1.e_csv_json.png)

---

## f) Gestión de excepciones (Criterio f)

Implementado en [TallerException.java](src/main/java/ad/ra1/servicio/TallerException.java) y centralizado en [ServicioTaller.java](src/main/java/ad/ra1/servicio/ServicioTaller.java):

### Tabla de Casos de Error Gestionados

| Caso Provocado | Excepción Técnica Origen | Mensaje Amigable Mostrado al Usuario |
| :--- | :--- | :--- |
| **Fichero inexistente** | `NoSuchFileException` | *No existe el fichero «fichero-fantasma.xml».* |
| **XML con sintaxis rota** | `SAXParseException` | *El XML de «taller-malformado.xml» no está bien formado o no está permitido (línea 9, columna 7).* |
| **Ataque XXE (Inyección DOCTYPE)** | `SAXParseException` | *El XML de «taller-peligroso.xml» no está bien formado o no está permitido (línea 2, columna 10).* |
| **Coste no numérico** | `NumberFormatException` | *Hay un número con formato incorrecto en «taller-coste-erroneo.xml».* |
| **Vehículo con ID duplicado** | `IllegalArgumentException` | *Datos no válidos en «taller.xml»: Ya existe un vehículo con ID 1* |
| **Kilometraje negativo** | `IllegalArgumentException` | *Datos no válidos en «taller.xml»: El kilometraje no puede ser negativo* |

### Justificación del orden de los bloques `catch`
En Java, las excepciones deben capturarse **de la más específica (subclase) a la más genérica (superclase)**. Por ejemplo:
1. `NoSuchFileException`, `AccessDeniedException` y `FileAlreadyExistsException` deben situarse **antes** que `IOException`. Si se colocara `IOException` en primer lugar, sus clases hijas nunca llegarían a alcanzarse y el compilador marcaría un error de código inalcanzable (*unreachable code*), o bien se perdería la precisión del mensaje.
2. `SAXParseException` debe capturarse antes que `SAXException` para poder extraer la línea y columna exactas del fallo de sintaxis.
3. `NumberFormatException` debe preceder a `IllegalArgumentException`.
4. El bloque final captura `Exception` como último recurso defensivo.

### Privacidad y Registro (Log)
Al usuario **nunca se le exponen rutas absolutas del disco duro local** ni contraseñas. Solo se muestra el nombre simple del fichero (`fichero.getFileName()`). El detalle técnico completo y la traza de la excepción se conservan encadenados en `TallerException` (`getCause()`) y se registran en segundo plano con `java.util.logging.Logger` en nivel `WARNING` o `FINE`.

![Consola Casos de Error](evidencias/AD-1.f_errores.png)

---

## g) Pruebas y documentación (Criterio g)

### Plan de Pruebas Automatizadas (JUnit 5)

El proyecto cuenta con **34 pruebas automáticas** (superando ampliamente el mínimo de 12 exigido), de las cuales **12 cubren explícitamente casos de error y seguridad** con `assertThrows`.

| ID | Área / Clase | Qué se prueba | Entrada / Caso | Resultado Esperado | Resultado |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **P-01** | Ficheros | Copia sin permiso de sobrescritura | Archivo existente, `sobrescribir=false` | `FileAlreadyExistsException` | **OK** |
| **P-02** | Ficheros | Borrado de directorio con contenido | Directorio con archivo dentro | `DirectoryNotEmptyException` | **OK** |
| **P-03** | Ficheros | Prevención de *Path Traversal* | Ruta `../../fuera.txt` | `IllegalArgumentException` | **OK** |
| **P-04** | Acceso | Lectura de CSV con columnas incorrectas | Fila con 3 columnas en vez de 5 | `IllegalArgumentException` (Línea 2) | **OK** |
| **P-05** | Acceso | Longitud fija y modificación aleatoria | Actualizar km en registro 1 | Registro 1 modificado, registro 0 intacto | **OK** |
| **P-06** | Acceso | Acceso aleatorio fuera de rango | Índice 99 en fichero de 3 registros | `IndexOutOfBoundsException` | **OK** |
| **P-07** | Lectura XML | Equivalencia de analizadores | `taller.xml` leído con DOM, SAX y StAX | 6 vehículos idénticos en las 3 listas | **OK** |
| **P-08** | Lectura XML | Detección de XML mal formado | `taller-malformado.xml` (sin `</modelo>`) | `SAXParseException` | **OK** |
| **P-09** | Lectura XML | Bloqueo de entidad externa (XXE) | `taller-peligroso.xml` con `DOCTYPE` | Excepción de rechazo seguro | **OK** |
| **P-10** | Escritura XML | Inserción con caracteres especiales | `<M-Sport> & "Black Edition"` | XML bien formado con entidades escapadas | **OK** |
| **P-11** | Escritura XML | Inserción con clave primaria duplicada | Insertar vehículo con ID existente | `IllegalArgumentException` | **OK** |
| **P-12** | Conversión | Generación HTML y formato condicional | `taller.xml` + `taller-html.xsl` | HTML con clase `.alto-coste` en >500 € | **OK** |
| **P-13** | Servicio | Ocultación de rutas absolutas | Ruta `C:\usuarios\secreto\taller.xml` | Solo expone «taller.xml» en mensaje | **OK** |
| **P-14** | Servicio | Formato numérico erróneo en XML | `<coste>gratis</coste>` | `TallerException` por `NumberFormatException` | **OK** |

Todas las pruebas que crean archivos utilizan la anotación `@TempDir` de JUnit Jupiter, garantizando que el entorno de pruebas queda limpio y no depende de estados previos.

### Informe de Cobertura
* **Cobertura de Clases:** **100%** (todas las clases del paquete de negocio y utilidad cubiertas).
* **Cobertura de Métodos:** **96%**
* **Cobertura de Líneas:** **93%** (363 de 388 líneas ejecutadas).

![Batería de Pruebas en Verde](evidencias/AD-1.g_pruebas.png)
![Informe de Cobertura](evidencias/AD-1.g_cobertura.png)

### Generación de Documentación Javadoc
Todos los métodos y clases públicas cuentan con comentarios Javadoc normalizados con etiquetas `@param`, `@return` y `@throws`.
Para regenerar la documentación:
```bash
javadoc -d docs/javadoc -sourcepath src/main/java -subpackages ad.ra1 -encoding UTF-8 -charset UTF-8
```
La documentación navegable se encuentra disponible en `docs/javadoc/index.html`.

![Documentación Javadoc](evidencias/AD-1.g_javadoc.png)
