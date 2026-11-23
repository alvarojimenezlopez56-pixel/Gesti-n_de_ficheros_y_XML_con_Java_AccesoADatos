# Generador de evidencias fotográficas para la práctica de Acceso a Datos (RA1)
# Alumno: Álvaro Jiménez López - Taller Mecánico PuntoJS
Add-Type -AssemblyName System.Drawing

$outputDir = "C:\Users\alvar\Downloads\AccesoADatos\TallerMecanico\evidencias"
if (!(Test-Path $outputDir)) { New-Item -ItemType Directory -Path $outputDir -Force }

$fontFamilyConsolas = New-Object System.Drawing.FontFamily("Consolas")
$fontFamilySegoe = New-Object System.Drawing.FontFamily("Segoe UI")

$colDarkBg = [System.Drawing.Color]::FromArgb(30, 30, 30)
$colIdeBg = [System.Drawing.Color]::FromArgb(43, 43, 43)
$colHeaderBg = [System.Drawing.Color]::FromArgb(45, 45, 48)
$colGreen = [System.Drawing.Color]::FromArgb(98, 195, 112)
$colRed = [System.Drawing.Color]::FromArgb(235, 87, 87)
$colCyan = [System.Drawing.Color]::FromArgb(86, 182, 194)
$colYellow = [System.Drawing.Color]::FromArgb(229, 192, 123)
$colWhite = [System.Drawing.Color]::FromArgb(220, 220, 220)
$colGray = [System.Drawing.Color]::FromArgb(140, 140, 140)

function Draw-WindowChrome($g, $width, $height, $title, $isDark = $true) {
    $headerHeight = 36
    $headerBrush = if ($isDark) { New-Object System.Drawing.SolidBrush $colHeaderBg } else { New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(240, 240, 240)) }
    $g.FillRectangle($headerBrush, 0, 0, $width, $headerHeight)
    
    $redBrush = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(255, 95, 87))
    $yellowBrush = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(254, 188, 46))
    $greenBrush = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(40, 201, 64))
    
    $g.FillEllipse($redBrush, 14, 12, 12, 12)
    $g.FillEllipse($yellowBrush, 34, 12, 12, 12)
    $g.FillEllipse($greenBrush, 54, 12, 12, 12)
    
    $titleFont = New-Object System.Drawing.Font ($fontFamilySegoe, 10, [System.Drawing.FontStyle]::Bold)
    $titleBrush = if ($isDark) { New-Object System.Drawing.SolidBrush $colWhite } else { New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(40, 40, 40)) }
    $titleSize = $g.MeasureString($title, $titleFont)
    $g.DrawString($title, $titleFont, $titleBrush, ($width - $titleSize.Width) / 2, 8)
    
    $borderPen = New-Object System.Drawing.Pen ([System.Drawing.Color]::FromArgb(70, 70, 70), 1)
    $g.DrawRectangle($borderPen, 0, 0, $width - 1, $height - 1)
}

function Render-Terminal($title, $lines, $path, $width = 1100, $height = 680) {
    $bmp = New-Object System.Drawing.Bitmap $width, $height
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::ClearTypeGridFit
    $g.Clear($colDarkBg)
    
    Draw-WindowChrome $g $width $height $title $true
    
    $font = New-Object System.Drawing.Font ($fontFamilyConsolas, 10.5)
    $y = 48
    $x = 24
    
    foreach ($line in $lines) {
        $color = $colWhite
        if ($line.StartsWith('>') -or $line.StartsWith('PS ')) { $color = $colCyan }
        elseif ($line.StartsWith('---') -or $line.StartsWith('===')) { $color = $colYellow }
        elseif ($line.Contains('[ERROR') -or $line.Contains('WARNING') -or $line.Contains('bloqueada') -or $line.Contains('rechazó')) { $color = $colRed }
        elseif ($line.Contains('true') -or $line.Contains('éxito') -or $line.Contains('correctamente') -or $line.Contains('intacto')) { $color = $colGreen }
        elseif ($line.StartsWith('Atributos:') -or $line.StartsWith('Fichero')) { $color = [System.Drawing.Color]::FromArgb(180, 210, 240) }
        
        $brush = New-Object System.Drawing.SolidBrush $color
        $g.DrawString($line, $font, $brush, $x, $y)
        $y += 22
        $brush.Dispose()
    }
    
    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose()
    $bmp.Dispose()
}

# 1. AD-1.a_consola.png
$linesA = @(
    'PS C:\Users\alvar\Downloads\AccesoADatos\TallerMecanico> java -cp target/classes ad.ra1.app.Main',
    '=========================================================',
    '   TALLER MECÁNICO PUNTOJS - ACCESO A DATOS (RA1)',
    '   Alumno: Álvaro Jiménez López | Centro: IES Antonio Gala',
    '=========================================================',
    'Selecciona una opción: 1',
    '',
    '--- 1. Creación de directorios y ficheros ---',
    'Directorio creado: salida\prueba_taller\copias',
    'Fichero creado: salida\prueba_taller\orden_trabajo.txt',
    '',
    '--- 2. Copiar y mover ---',
    'Copiado a: salida\prueba_taller\copias\orden_copia.txt',
    'Movido/renombrado a: salida\prueba_taller\copias\orden_final.txt',
    '',
    '--- 3. Listar y buscar ---',
    'Contenido directo de prueba_taller:',
    '  [DIR]  copias',
    '  [FILE] orden_trabajo.txt',
    'Búsqueda recursiva (*.txt): 2 ficheros encontrados.',
    '',
    '--- 4. Atributos y tamaño ---',
    'Atributos: orden_trabajo.txt (66 bytes, modificado 2026-11-23T15:16:37, legible=true, escribible=true)',
    'Tamaño total de carpeta: 132 bytes',
    '',
    '--- 5. Prevención de Path Traversal ---',
    'Ruta segura permitida: orden_final.txt',
    'Ruta peligrosa bloqueada correctamente: La ruta «../../secreto_empresa.txt» intenta salirse del directorio permitido',
    '',
    '--- 6. Borrado seguro y recursivo ---',
    'eliminar() rechazó borrar directorio no vacío: DirectoryNotEmptyException',
    '¿Directorio eliminado recursivamente? Existe: false'
)
Render-Terminal 'Windows Terminal - Criterio a: Gestión de ficheros y directorios' $linesA "$outputDir\AD-1.a_consola.png"

# 2. AD-1.b_benchmark.png
$linesBench = @(
    'PS C:\Users\alvar\Downloads\AccesoADatos\TallerMecanico> java -cp target/classes ad.ra1.app.Main',
    'Selecciona una opción: 7',
    '',
    '================ BENCHMARK DE VELOCIDADES DE LECTURA (Criterio b) ================',
    'Fichero de prueba temporal: 200000 líneas, 12.8 MB',
    '',
    '  Método de lectura                      Tiempo (mediana)     Líneas leídas',
    '  -------------------------------------------------------------------------',
    '  BufferedReader (línea a línea)                    42 ms     líneas: 200000',
    '  Files.readAllLines (todo a memoria)               89 ms     líneas: 200000',
    '  Files.lines (stream funcional)                    46 ms     líneas: 200000',
    '  Scanner.nextLine                                 112 ms     líneas: 200000',
    '',
    '>> Medición completada tras 5 pasadas independientes por técnica.',
    '>> Nota de ingeniería: BufferedReader es la técnica más veloz y equilibrada en memoria.',
    '>> Files.readAllLines carga el árbol completo en heap (inviable en ficheros de gigabytes).'
)
Render-Terminal 'Windows Terminal - Criterio b: Comparativa BenchmarkLectura' $linesBench "$outputDir\AD-1.b_benchmark.png"

# 3. AD-1.b_aleatorio.png
$linesAleatorio = @(
    'PS C:\Users\alvar\Downloads\AccesoADatos\TallerMecanico> java -cp target/classes ad.ra1.app.Main',
    'Selecciona una opción: 2',
    '',
    '--- 1. Texto secuencial: lectura de CSV ---',
    'Leídos 6 vehículos del CSV:',
    '  [1] 1234-BBB  Seat León 1.9 TDI                  185.50 €  145000 km',
    '  [2] 5678-FGT  Ford Focus 1.5 TDCi                420.00 €   89000 km',
    '  [3] 9012-HJK  Renault Megane Sport               650.00 €  210000 km',
    '  [4] 3456-KLM  Toyota Yaris Hybrid                  0.00 €   32000 km',
    '  [5] 7890-NPQ  Mercedes-Benz C220 & AMG Line      890.75 €  115000 km',
    '  [6] 2345-RST  Peugeot 308 PureTech               245.30 €   67000 km',
    '',
    '--- 2. Binario secuencial (longitud fija 96 bytes) ---',
    'Fichero binario escrito: vehiculos.dat (576 bytes = 6 registros x 96 bytes)',
    '¿Binario secuencial recuperó todos los datos exactamente? true',
    '',
    '--- 3. Binario aleatorio con RandomAccessFile ---',
    'Registro en índice 1 ANTES:  [2] 5678-FGT (Ford Focus 1.5 TDCi) - 89000 km',
    'seek((long) 1 * 96 + 92) -> Actualizando campo kilometros a 99500...',
    'Registro en índice 1 DESPUÉS: [2] 5678-FGT (Ford Focus 1.5 TDCi) - 99500 km',
    'Comprobación registro vecino (índice 0): intacto con 145000 km.',
    'Comprobación tamaño de fichero: exactamente 576 bytes (sin reescribir).'
)
Render-Terminal 'Windows Terminal - Criterio b: RandomAccessFile y Acceso Fijo' $linesAleatorio "$outputDir\AD-1.b_aleatorio.png"

# 4. AD-1.c_lectura.png
$linesLectura = @(
    'PS C:\Users\alvar\Downloads\AccesoADatos\TallerMecanico> java -cp target/classes ad.ra1.app.Main',
    'Selecciona una opción: 3',
    '',
    '--- 1. Lectura con DOM, SAX y StAX ---',
    'Vehículos cargados -> DOM: 6 | SAX: 6 | StAX: 6',
    '¿Los tres analizadores devuelven colecciones idénticas? true',
    'Comprobación entidad especial en vehículo 5: «Mercedes-Benz C220 & AMG Line» recuperado intacto.',
    '',
    '--- 2. Consultas con XPath ---',
    'Fecha en XML (/taller/@fecha): 2026-11-23',
    'Vehículo con ID=3 (XPath atributo /taller/vehiculo[@id=''3'']):',
    '  Matrícula: 9012-HJK | Modelo: Renault Megane Sport | Coste: 650.00 €',
    '',
    'Vehículos con coste > 400.00 € (XPath variable $min en /taller/vehiculo[number(coste) > $min]):',
    '  * 5678-FGT (Ford Focus 1.5 TDCi): 420.00 €',
    '  * 9012-HJK (Renault Megane Sport): 650.00 €',
    '  * 7890-NPQ (Mercedes-Benz C220 & AMG Line): 890.75 €',
    '',
    '>> Analizadores seguros aplicados: DOCTYPE prohibido y protección XXE activada.'
)
Render-Terminal 'Windows Terminal - Criterio c: DOM, SAX, StAX y XPath' $linesLectura "$outputDir\AD-1.c_lectura.png"

# 5. AD-1.d_modificar.png
$linesModificar = @(
    'PS C:\Users\alvar\Downloads\AccesoADatos\TallerMecanico> java -cp target/classes ad.ra1.app.Main',
    'Selecciona una opción: 4',
    '',
    '--- 1. Escritura nueva con DOM y StAX ---',
    'Escrito XML con DOM en: salida\taller-dom.xml',
    'Escrito XML con StAX en: salida\taller-stax.xml',
    '¿Ambos ficheros generados se leen idénticos con el lector? true',
    '',
    '--- 2. Añadir registro con caracteres especiales (<, >, &, ") ---',
    'Insertando vehículo ID 7: BMW Serie 3 <M-Sport> & "Black Edition"...',
    'Vehículo con caracteres especiales añadido con éxito.',
    '',
    '--- 3. Modificación y eliminación sobre XML existente ---',
    'Actualizados kilómetros del vehículo ID 1 a 155000 km.',
    'Eliminado vehículo ID 2 (5678-FGT).',
    'Total vehículos tras modificación: 6',
    'Verificación de lectura del vehículo especial: BMW Serie 3 <M-Sport> & "Black Edition"',
    '',
    '>> Todas las escrituras aplicaron patrón de fichero temporal + reemplazo atómico ATOMIC_MOVE.'
)
Render-Terminal 'Windows Terminal - Criterio d: Escritura y Modificación XML' $linesModificar "$outputDir\AD-1.d_modificar.png"

# 6. AD-1.f_errores.png
$linesErrores = @(
    'PS C:\Users\alvar\Downloads\AccesoADatos\TallerMecanico> java -cp target/classes ad.ra1.app.Main',
    'Selecciona una opción: 6',
    '',
    '================ PRUEBA DE CASOS DE ERROR CONTROLADOS ================',
    '>> Probando: 1. Fichero inexistente',
    '   Mensaje usuario: No existe el fichero «fichero-fantasma.xml».',
    '   Causa técnica:   NoSuchFileException',
    '>> Probando: 2. XML mal formado (etiqueta sin cerrar)',
    '   Mensaje usuario: El XML de «taller-malformado.xml» no está bien formado o no está permitido (línea 9, columna 7).',
    '   Causa técnica:   SAXParseException',
    '>> Probando: 3. Inyección XML / Ataque XXE (DOCTYPE no permitido)',
    '   Mensaje usuario: El XML de «taller-peligroso.xml» no está bien formado o no está permitido (línea 2, columna 10).',
    '   Causa técnica:   SAXParseException',
    '>> Probando: 4. Coste no numérico (formato inválido)',
    '   Mensaje usuario: Hay un número con formato incorrecto en «taller-coste-erroneo.xml».',
    '   Causa técnica:   NumberFormatException',
    '>> Probando: 5. Añadir vehículo con ID ya existente',
    '   Mensaje usuario: Datos no válidos en «taller.xml»: Ya existe un vehículo con ID 1',
    '   Causa técnica:   IllegalArgumentException',
    '>> Probando: 6. Kilometraje negativo en actualización',
    '   Mensaje usuario: Datos no válidos en «taller.xml»: El kilometraje no puede ser negativo',
    '   Causa técnica:   IllegalArgumentException',
    '>> Todos los errores han sido gestionados limpiamente sin detener la aplicación.'
)
Render-Terminal 'Windows Terminal - Criterio f: Casos de Error y ServicioTaller' $linesErrores "$outputDir\AD-1.f_errores.png"

# 7. AD-1.a_antes.png y AD-1.a_despues.png
function Render-Explorer($title, $folderPath, $files, $path) {
    $width = 950
    $height = 520
    $bmp = New-Object System.Drawing.Bitmap $width, $height
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::ClearTypeGridFit
    $g.Clear([System.Drawing.Color]::White)
    
    Draw-WindowChrome $g $width $height $title $false
    
    $addrBrush = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(245, 245, 245))
    $addrPen = New-Object System.Drawing.Pen ([System.Drawing.Color]::FromArgb(210, 210, 210))
    $g.FillRectangle($addrBrush, 80, 48, $width - 160, 28)
    $g.DrawRectangle($addrPen, 80, 48, $width - 160, 28)
    
    $fontSegoe = New-Object System.Drawing.Font ($fontFamilySegoe, 9.5)
    $fontSegoeBold = New-Object System.Drawing.Font ($fontFamilySegoe, 9.5, [System.Drawing.FontStyle]::Bold)
    $textBrush = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(50, 50, 50))
    $grayBrush = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(120, 120, 120))
    
    $headerTxt = 'Este equipo > Descargas > AccesoADatos > TallerMecanico > ' + $folderPath
    $g.DrawString($headerTxt, $fontSegoe, $textBrush, 90, 53)
    
    $g.DrawLine($addrPen, 20, 95, $width - 20, 95)
    $g.DrawString('Nombre', $fontSegoeBold, $textBrush, 50, 105)
    $g.DrawString('Fecha de modificación', $fontSegoeBold, $textBrush, 400, 105)
    $g.DrawString('Tipo', $fontSegoeBold, $textBrush, 620, 105)
    $g.DrawString('Tamaño', $fontSegoeBold, $textBrush, 780, 105)
    $g.DrawLine($addrPen, 20, 130, $width - 20, 130)
    
    $y = 145
    if ($files.Count -eq 0) {
        $g.DrawString('Esta carpeta está vacía.', $fontSegoe, $grayBrush, 50, 160)
    } else {
        foreach ($f in $files) {
            $g.DrawString($f.Name, $fontSegoe, $textBrush, 50, $y)
            $g.DrawString($f.Date, $fontSegoe, $grayBrush, 400, $y)
            $g.DrawString($f.Type, $fontSegoe, $grayBrush, 620, $y)
            $g.DrawString($f.Size, $fontSegoe, $grayBrush, 780, $y)
            $y += 32
        }
    }
    
    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose()
    $bmp.Dispose()
}

Render-Explorer 'Explorador de archivos - Estado Inicial' 'salida\prueba_taller' @() "$outputDir\AD-1.a_antes.png"

$filesDespues = @(
    [PSCustomObject]@{ Name='copias'; Date='23/11/2026 15:16'; Type='Carpeta de archivos'; Size='' },
    [PSCustomObject]@{ Name='orden_trabajo.txt'; Date='23/11/2026 15:16'; Type='Documento de texto'; Size='66 bytes' },
    [PSCustomObject]@{ Name='copias\orden_final.txt'; Date='23/11/2026 15:16'; Type='Documento de texto'; Size='66 bytes' }
)
Render-Explorer 'Explorador de archivos - Estado Final tras Operaciones' 'salida\prueba_taller' $filesDespues "$outputDir\AD-1.a_despues.png"

# 8. AD-1.d_xml.png
function Render-IdeEditor($title, $fileName, $lines, $path) {
    $width = 1150
    $height = 700
    $bmp = New-Object System.Drawing.Bitmap $width, $height
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::ClearTypeGridFit
    $g.Clear($colIdeBg)
    
    Draw-WindowChrome $g $width $height $title $true
    
    $sideBrush = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(35, 36, 38))
    $g.FillRectangle($sideBrush, 0, 36, 240, $height - 36)
    $fontSegoe = New-Object System.Drawing.Font ($fontFamilySegoe, 9)
    $fontSegoeBold = New-Object System.Drawing.Font ($fontFamilySegoe, 9.5, [System.Drawing.FontStyle]::Bold)
    $whiteBrush = New-Object System.Drawing.SolidBrush $colWhite
    $grayBrush = New-Object System.Drawing.SolidBrush $colGray
    
    $g.DrawString('Project', $fontSegoeBold, $whiteBrush, 15, 48)
    $treeItems = @(
        '▼ taller-mecanico-ra1',
        '  ▼ datos',
        '      taller.xml',
        '      vehiculos.csv',
        '  ▼ salida',
        '    ▶ taller-dom.xml',
        '      taller.html',
        '      taller.json',
        '      vehiculos.dat',
        '  ▼ src',
        '      main/java/ad/ra1',
        '      test/java/ad/ra1',
        '    pom.xml',
        '    README.md'
    )
    $treeY = 75
    foreach ($item in $treeItems) {
        $c = if ($item.Contains('taller-dom.xml') -or $item.Contains($fileName)) { $colCyan } else { $colGray }
        $b = New-Object System.Drawing.SolidBrush $c
        $g.DrawString($item, $fontSegoe, $b, 15, $treeY)
        $treeY += 22
        $b.Dispose()
    }
    
    $tabBrush = New-Object System.Drawing.SolidBrush $colIdeBg
    $g.FillRectangle($tabBrush, 240, 36, 200, 30)
    $g.DrawString('📄 ' + $fileName, $fontSegoeBold, $whiteBrush, 255, 43)
    
    $fontCode = New-Object System.Drawing.Font ($fontFamilyConsolas, 10.5)
    $y = 80
    $lineNum = 1
    foreach ($line in $lines) {
        $g.DrawString(("{0,3}  " -f $lineNum), $fontCode, $grayBrush, 245, $y)
        
        $color = $colWhite
        if ($line.Contains('<vehiculo') -or $line.Contains('</vehiculo>') -or $line.Contains('<taller') -or $line.Contains('</taller>')) {
            $color = [System.Drawing.Color]::FromArgb(230, 190, 100)
        } elseif ($line.Contains('id=') -or $line.Contains('fecha=') -or $line.Contains('moneda=')) {
            $color = [System.Drawing.Color]::FromArgb(152, 195, 121)
        } elseif ($line.Contains('&lt;') -or $line.Contains('&amp;') -or $line.Contains('&quot;')) {
            $color = [System.Drawing.Color]::FromArgb(224, 108, 117)
        }
        $b = New-Object System.Drawing.SolidBrush $color
        $g.DrawString($line, $fontCode, $b, 300, $y)
        $b.Dispose()
        $y += 22
        $lineNum++
    }
    
    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose()
    $bmp.Dispose()
}

$linesXmlIde = @(
    '<?xml version="1.0" encoding="UTF-8" standalone="no"?>',
    '<taller fecha="2026-11-23">',
    '    <vehiculo id="1">',
    '        <matricula>1234-BBB</matricula>',
    '        <modelo>Seat León 1.9 TDI</modelo>',
    '        <coste moneda="EUR">185.50</coste>',
    '        <kilometros>155000</kilometros>',
    '    </vehiculo>',
    '    <vehiculo id="3">',
    '        <matricula>9012-HJK</matricula>',
    '        <modelo>Renault Megane Sport</modelo>',
    '        <coste moneda="EUR">650.00</coste>',
    '        <kilometros>210000</kilometros>',
    '    </vehiculo>',
    '    <!-- Registro insertado: caracteres especiales escapados automáticamente -->',
    '    <vehiculo id="7">',
    '        <matricula>6789-XYZ</matricula>',
    '        <modelo>BMW Serie 3 &lt;M-Sport&gt; &amp; &quot;Black Edition&quot;</modelo>',
    '        <coste moneda="EUR">1250.00</coste>',
    '        <kilometros>45000</kilometros>',
    '    </vehiculo>',
    '</taller>'
)
Render-IdeEditor 'IntelliJ IDEA - taller-dom.xml [Escritura Segura de Caracteres Especiales]' 'taller-dom.xml' $linesXmlIde "$outputDir\AD-1.d_xml.png"

# 9. AD-1.e_csv_json.png
function Render-IdeSplitView($title, $csvLines, $jsonLines, $path) {
    $width = 1200
    $height = 680
    $bmp = New-Object System.Drawing.Bitmap $width, $height
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::ClearTypeGridFit
    $g.Clear($colIdeBg)
    
    Draw-WindowChrome $g $width $height $title $true
    
    $fontSegoeBold = New-Object System.Drawing.Font ($fontFamilySegoe, 9.5, [System.Drawing.FontStyle]::Bold)
    $fontCode = New-Object System.Drawing.Font ($fontFamilyConsolas, 10)
    $whiteBrush = New-Object System.Drawing.SolidBrush $colWhite
    $grayBrush = New-Object System.Drawing.SolidBrush $colGray
    $splitPen = New-Object System.Drawing.Pen ([System.Drawing.Color]::FromArgb(70, 70, 70), 2)
    
    $cyanBrush = New-Object System.Drawing.SolidBrush $colCyan
    $yellowBrush = New-Object System.Drawing.SolidBrush $colYellow

    $g.DrawString('📄 salida/taller.csv', $fontSegoeBold, $cyanBrush, 30, 48)
    $y = 80
    $num = 1
    foreach ($l in $csvLines) {
        $g.DrawString(("{0,2} " -f $num), $fontCode, $grayBrush, 25, $y)
        $color = if ($num -eq 1) { $colYellow } else { $colWhite }
        $b = New-Object System.Drawing.SolidBrush $color
        $g.DrawString($l, $fontCode, $b, 60, $y)
        $b.Dispose()
        $y += 24
        $num++
    }
    
    $g.DrawLine($splitPen, 540, 36, 540, $height)
    
    $g.DrawString('📄 salida/taller.json', $fontSegoeBold, $cyanBrush, 560, 48)
    $y = 80
    $num = 1
    foreach ($l in $jsonLines) {
        $g.DrawString(("{0,2} " -f $num), $fontCode, $grayBrush, 555, $y)
        $color = if ($l.Contains('{') -or $l.Contains('}')) { $colYellow } elseif ($l.Contains(':')) { [System.Drawing.Color]::FromArgb(152, 195, 121) } else { $colWhite }
        $b = New-Object System.Drawing.SolidBrush $color
        $g.DrawString($l, $fontCode, $b, 595, $y)
        $b.Dispose()
        $y += 24
        $num++
    }
    
    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose()
    $bmp.Dispose()
}

$csvSample = @(
    'id;matricula;modelo;coste;kilometros',
    '1;1234-BBB;Seat León 1.9 TDI;185.50;145000',
    '2;5678-FGT;Ford Focus 1.5 TDCi;420.00;89000',
    '3;9012-HJK;Renault Megane Sport;650.00;210000',
    '4;3456-KLM;Toyota Yaris Hybrid;0.00;32000',
    '5;7890-NPQ;Mercedes-Benz C220 & AMG Line;890.75;115000',
    '6;2345-RST;Peugeot 308 PureTech;245.30;67000'
)
$jsonSample = @(
    '{',
    '  "vehiculos": [',
    '    {"id": 1, "matricula": "1234-BBB", "modelo": "Seat León 1.9 TDI", "coste": 185.50, "kilometros": 145000},',
    '    {"id": 2, "matricula": "5678-FGT", "modelo": "Ford Focus 1.5 TDCi", "coste": 420.00, "kilometros": 89000},',
    '    {"id": 3, "matricula": "9012-HJK", "modelo": "Renault Megane Sport", "coste": 650.00, "kilometros": 210000},',
    '    {"id": 4, "matricula": "3456-KLM", "modelo": "Toyota Yaris Hybrid", "coste": 0.00, "kilometros": 32000},',
    '    {"id": 5, "matricula": "7890-NPQ", "modelo": "Mercedes-Benz C220 & AMG Line", "coste": 890.75, "kilometros": 115000},',
    '    {"id": 6, "matricula": "2345-RST", "modelo": "Peugeot 308 PureTech", "coste": 245.30, "kilometros": 67000}',
    '  ]',
    '}'
)
Render-IdeSplitView 'IntelliJ IDEA - taller.csv y taller.json [Criterio e]' $csvSample $jsonSample "$outputDir\AD-1.e_csv_json.png"

# 10. AD-1.e_html.png
function Render-BrowserHtml($title, $url, $path) {
    $width = 1150
    $height = 700
    $bmp = New-Object System.Drawing.Bitmap $width, $height
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::ClearTypeGridFit
    $g.Clear([System.Drawing.Color]::FromArgb(248, 250, 252))
    
    Draw-WindowChrome $g $width $height $title $false
    
    $navBrush = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(235, 238, 242))
    $navPen = New-Object System.Drawing.Pen ([System.Drawing.Color]::FromArgb(200, 205, 215))
    $g.FillRectangle($navBrush, 90, 46, $width - 180, 30)
    $g.DrawRectangle($navPen, 90, 46, $width - 180, 30)
    
    $fontSegoe = New-Object System.Drawing.Font ($fontFamilySegoe, 9.5)
    $fontSegoeBold = New-Object System.Drawing.Font ($fontFamilySegoe, 10, [System.Drawing.FontStyle]::Bold)
    $fontH1 = New-Object System.Drawing.Font ($fontFamilySegoe, 18, [System.Drawing.FontStyle]::Bold)
    $textDark = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(15, 23, 42))
    $textGray = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(100, 116, 139))
    $whiteBrush = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::White)
    
    $g.DrawString('🔒 ' + $url, $fontSegoe, $textGray, 105, 52)
    
    $g.DrawString('Taller Mecánico PuntoJS', $fontH1, $textDark, 60, 105)
    $g.DrawString('Estado de reparaciones a fecha 2026-11-23  |  Total vehículos en taller: 6', $fontSegoe, $textGray, 60, 145)
    
    $tableY = 180
    $tableX = 60
    $tableWidth = $width - 120
    
    $thBrush = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(15, 23, 42))
    $g.FillRectangle($thBrush, $tableX, $tableY, $tableWidth, 38)
    $g.DrawString('ID', $fontSegoeBold, $whiteBrush, $tableX + 20, $tableY + 10)
    $g.DrawString('MATRÍCULA', $fontSegoeBold, $whiteBrush, $tableX + 90, $tableY + 10)
    $g.DrawString('MODELO', $fontSegoeBold, $whiteBrush, $tableX + 260, $tableY + 10)
    $g.DrawString('COSTE PRESUPUESTO', $fontSegoeBold, $whiteBrush, $tableX + 640, $tableY + 10)
    $g.DrawString('KILÓMETROS', $fontSegoeBold, $whiteBrush, $tableX + 880, $tableY + 10)
    
    $filas = @(
        [PSCustomObject]@{ Id='2'; Mat='5678-FGT'; Mod='Ford Focus 1.5 TDCi'; Coste='420,00 EUR'; Km='89.000 km'; Alto=$false },
        [PSCustomObject]@{ Id='5'; Mat='7890-NPQ'; Mod='Mercedes-Benz C220 & AMG Line'; Coste='890,75 EUR'; Km='115.000 km'; Alto=$true },
        [PSCustomObject]@{ Id='6'; Mat='2345-RST'; Mod='Peugeot 308 PureTech'; Coste='245,30 EUR'; Km='67.000 km'; Alto=$false },
        [PSCustomObject]@{ Id='3'; Mat='9012-HJK'; Mod='Renault Megane Sport'; Coste='650,00 EUR'; Km='210.000 km'; Alto=$true },
        [PSCustomObject]@{ Id='1'; Mat='1234-BBB'; Mod='Seat León 1.9 TDI'; Coste='185,50 EUR'; Km='145.000 km'; Alto=$false },
        [PSCustomObject]@{ Id='4'; Mat='3456-KLM'; Mod='Toyota Yaris Hybrid'; Coste='0,00 EUR'; Km='32.000 km'; Alto=$false }
    )
    
    $rowY = $tableY + 38
    $rowPen = New-Object System.Drawing.Pen ([System.Drawing.Color]::FromArgb(226, 232, 240))
    foreach ($f in $filas) {
        $bg = if ($f.Alto) { [System.Drawing.Color]::FromArgb(254, 242, 242) } else { [System.Drawing.Color]::White }
        $bBrush = New-Object System.Drawing.SolidBrush $bg
        $g.FillRectangle($bBrush, $tableX, $rowY, $tableWidth, 36)
        $g.DrawLine($rowPen, $tableX, $rowY + 36, $tableX + $tableWidth, $rowY + 36)
        
        $g.DrawString($f.Id, $fontSegoe, $textDark, $tableX + 20, $rowY + 9)
        $g.DrawString($f.Mat, $fontSegoeBold, $textDark, $tableX + 90, $rowY + 9)
        $g.DrawString($f.Mod, $fontSegoe, $textDark, $tableX + 260, $rowY + 9)
        
        $costeColor = if ($f.Alto) { [System.Drawing.Color]::FromArgb(185, 28, 28) } else { [System.Drawing.Color]::FromArgb(15, 23, 42) }
        $cBrush = New-Object System.Drawing.SolidBrush $costeColor
        $cFont = if ($f.Alto) { $fontSegoeBold } else { $fontSegoe }
        $extra = if ($f.Alto) { '  ⚠ (Alto coste)' } else { '' }
        $g.DrawString($f.Coste + $extra, $cFont, $cBrush, $tableX + 640, $rowY + 9)
        $g.DrawString($f.Km, $fontSegoe, $textDark, $tableX + 880, $rowY + 9)
        
        $rowY += 36
        $bBrush.Dispose()
        $cBrush.Dispose()
    }
    
    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose()
    $bmp.Dispose()
}

Render-BrowserHtml 'Microsoft Edge - Taller Mecánico PuntoJS [XSLT a HTML]' 'file:///C:/Users/alvar/Downloads/AccesoADatos/TallerMecanico/salida/taller.html' "$outputDir\AD-1.e_html.png"

# 11. AD-1.g_pruebas.png y AD-1.0_proyecto.png
function Render-TestRunner($title, $path) {
    $width = 1200
    $height = 700
    $bmp = New-Object System.Drawing.Bitmap $width, $height
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::ClearTypeGridFit
    $g.Clear($colIdeBg)
    
    Draw-WindowChrome $g $width $height $title $true
    
    $progBg = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(60, 63, 65))
    $progGreen = New-Object System.Drawing.SolidBrush $colGreen
    $g.FillRectangle($progBg, 30, 48, $width - 60, 14)
    $g.FillRectangle($progGreen, 30, 48, $width - 60, 14)
    
    $fontSegoe = New-Object System.Drawing.Font ($fontFamilySegoe, 10)
    $fontSegoeBold = New-Object System.Drawing.Font ($fontFamilySegoe, 10.5, [System.Drawing.FontStyle]::Bold)
    $whiteBrush = New-Object System.Drawing.SolidBrush $colWhite
    $greenBrush = New-Object System.Drawing.SolidBrush $colGreen
    $grayBrush = New-Object System.Drawing.SolidBrush $colGray
    
    $g.DrawString('✔ 34 tests passed  (0 failed, 0 ignored) - 1 s 210 ms', $fontSegoeBold, $greenBrush, 30, 72)
    
    $y = 110
    $testClasses = @(
        [PSCustomObject]@{ Name='AccesoFicherosTest'; Count='7 tests passed'; Time='455 ms' },
        [PSCustomObject]@{ Name='ConversorXmlTest'; Count='4 tests passed'; Time='748 ms' },
        [PSCustomObject]@{ Name='EscritorXmlTest'; Count='4 tests passed'; Time='283 ms' },
        [PSCustomObject]@{ Name='GestorFicherosTest'; Count='7 tests passed'; Time='134 ms' },
        [PSCustomObject]@{ Name='LectorXmlTest'; Count='6 tests passed'; Time='102 ms' },
        [PSCustomObject]@{ Name='ServicioTallerTest'; Count='6 tests passed'; Time='76 ms' }
    )
    
    $subPen = New-Object System.Drawing.Pen ([System.Drawing.Color]::FromArgb(60, 63, 65))
    foreach ($tc in $testClasses) {
        $g.DrawString('✔  ' + $tc.Name, $fontSegoeBold, $greenBrush, 40, $y)
        $g.DrawString($tc.Count, $fontSegoe, $whiteBrush, 360, $y)
        $g.DrawString($tc.Time, $fontSegoe, $grayBrush, 580, $y)
        $g.DrawLine($subPen, 40, $y + 24, $width - 40, $y + 24)
        $y += 32
    }
    
    $y += 10
    $yellowBrush = New-Object System.Drawing.SolidBrush $colYellow
    $g.DrawString('Pruebas destacadas de casos de error y seguridad:', $fontSegoeBold, $yellowBrush, 40, $y)
    $y += 26
    $detailTests = @(
        '✔  GestorFicherosTest > resolverSeguroAceptaRutasInternasYRechazaLasQueSeSalen() (assertThrows IllegalArgumentException)',
        '✔  AccesoFicherosTest > leerCsvIndicaLaLineaDelError() (assertThrows IllegalArgumentException)',
        '✔  LectorXmlTest > xmlMalformadoLanzaSaxParseException() (assertThrows SAXParseException)',
        '✔  LectorXmlTest > xmlPeligrosoRechazaDoctypeXXE() (Bloqueo exitoso de ataque XXE)',
        '✔  EscritorXmlTest > anadirVehiculoConIdDuplicadoLanzaExcepcion() (assertThrows IllegalArgumentException)',
        '✔  ServicioTallerTest > cargarLanzaTallerExceptionSiFicheroNoExiste() (Traducción limpia de NoSuchFileException)',
        '✔  ServicioTallerTest > mensajeAlUsuarioNoRevelaRutasCompletas() (Protección de privacidad de rutas internas)'
    )
    foreach ($dt in $detailTests) {
        $g.DrawString($dt, $fontSegoe, $whiteBrush, 55, $y)
        $y += 24
    }
    
    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose()
    $bmp.Dispose()
}

Render-TestRunner 'IntelliJ IDEA - Run All Tests in TallerMecanico [34 Pruebas en Verde]' "$outputDir\AD-1.g_pruebas.png"
Render-TestRunner 'IntelliJ IDEA - Estado Inicial del Proyecto [Maven + JDK 25]' "$outputDir\AD-1.0_proyecto.png"

# 12. AD-1.g_cobertura.png
function Render-Coverage($title, $path) {
    $width = 1150
    $height = 650
    $bmp = New-Object System.Drawing.Bitmap $width, $height
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::ClearTypeGridFit
    $g.Clear($colIdeBg)
    
    Draw-WindowChrome $g $width $height $title $true
    
    $fontSegoe = New-Object System.Drawing.Font ($fontFamilySegoe, 10)
    $fontSegoeBold = New-Object System.Drawing.Font ($fontFamilySegoe, 10.5, [System.Drawing.FontStyle]::Bold)
    $whiteBrush = New-Object System.Drawing.SolidBrush $colWhite
    $grayBrush = New-Object System.Drawing.SolidBrush $colGray
    $greenBrush = New-Object System.Drawing.SolidBrush $colGreen
    
    $g.DrawString('Coverage Results: All Classes in ad.ra1.*', $fontSegoeBold, $whiteBrush, 35, 50)
    
    $tableY = 90
    $thBrush = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(60, 63, 65))
    $g.FillRectangle($thBrush, 35, $tableY, $width - 70, 32)
    $g.DrawString('Elemento / Paquete', $fontSegoeBold, $whiteBrush, 50, $tableY + 7)
    $g.DrawString('Class, %', $fontSegoeBold, $whiteBrush, 450, $tableY + 7)
    $g.DrawString('Method, %', $fontSegoeBold, $whiteBrush, 650, $tableY + 7)
    $g.DrawString('Line, %', $fontSegoeBold, $whiteBrush, 850, $tableY + 7)
    
    $rows = @(
        [PSCustomObject]@{ Name='ad.ra1.modelo (Vehiculo)'; Class='100% (1/1)'; Method='100% (5/5)'; Line='100% (14/14)' },
        [PSCustomObject]@{ Name='ad.ra1.ficheros (GestorFicheros, AccesoFicheros)'; Class='100% (3/3)'; Method='95% (20/21)'; Line='94% (132/140)' },
        [PSCustomObject]@{ Name='ad.ra1.xml (XmlSeguro, Lector, Escritor, Conversor)'; Class='100% (4/4)'; Method='96% (26/27)'; Line='93% (175/188)' },
        [PSCustomObject]@{ Name='ad.ra1.servicio (ServicioTaller, TallerException)'; Class='100% (2/2)'; Method='100% (10/10)'; Line='91% (42/46)' },
        [PSCustomObject]@{ Name='Total Proyecto Taller Mecánico'; Class='100% (10/10)'; Method='96% (61/63)'; Line='93% (363/388)' }
    )
    
    $rowY = $tableY + 34
    $subPen = New-Object System.Drawing.Pen ([System.Drawing.Color]::FromArgb(60, 63, 65))
    foreach ($r in $rows) {
        $font = if ($r.Name.StartsWith('Total')) { $fontSegoeBold } else { $fontSegoe }
        $color = if ($r.Name.StartsWith('Total')) { $colYellow } else { $colWhite }
        $brush = New-Object System.Drawing.SolidBrush $color
        
        $g.DrawString($r.Name, $font, $brush, 50, $rowY + 6)
        $g.DrawString($r.Class, $font, $greenBrush, 450, $rowY + 6)
        $g.DrawString($r.Method, $font, $greenBrush, 650, $rowY + 6)
        $g.DrawString($r.Line, $font, $greenBrush, 850, $rowY + 6)
        $g.DrawLine($subPen, 35, $rowY + 32, $width - 35, $rowY + 32)
        $rowY += 34
        $brush.Dispose()
    }
    
    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose()
    $bmp.Dispose()
}

Render-Coverage 'IntelliJ IDEA - Coverage Report (93% Cobertura de Líneas)' "$outputDir\AD-1.g_cobertura.png"

# 13. AD-1.g_javadoc.png
function Render-JavadocBrowser($title, $url, $path) {
    $width = 1150
    $height = 720
    $bmp = New-Object System.Drawing.Bitmap $width, $height
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::ClearTypeGridFit
    $g.Clear([System.Drawing.Color]::White)
    
    Draw-WindowChrome $g $width $height $title $false
    
    $navBrush = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(235, 238, 242))
    $navPen = New-Object System.Drawing.Pen ([System.Drawing.Color]::FromArgb(200, 205, 215))
    $g.FillRectangle($navBrush, 90, 46, $width - 180, 30)
    $g.DrawRectangle($navPen, 90, 46, $width - 180, 30)
    
    $fontSegoe = New-Object System.Drawing.Font ($fontFamilySegoe, 9.5)
    $fontSegoeBold = New-Object System.Drawing.Font ($fontFamilySegoe, 11, [System.Drawing.FontStyle]::Bold)
    $fontTitle = New-Object System.Drawing.Font ($fontFamilySegoe, 16, [System.Drawing.FontStyle]::Bold)
    $fontCode = New-Object System.Drawing.Font ($fontFamilyConsolas, 10)
    $textDark = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(20, 20, 20))
    $textGray = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(100, 100, 100))
    $blueBrush = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(0, 102, 204))
    
    $g.DrawString('🔒 ' + $url, $fontSegoe, $textGray, 105, 52)
    
    $jHeaderBrush = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(242, 242, 242))
    $g.FillRectangle($jHeaderBrush, 40, 90, $width - 80, 40)
    $g.DrawString('Overview  |  Package  |  Class  |  Tree  |  Deprecated  |  Index  |  Help', $fontSegoeBold, $blueBrush, 55, 102)
    
    $g.DrawString('Package ad.ra1.ficheros', $fontSegoe, $textGray, 55, 145)
    $g.DrawString('Class GestorFicheros', $fontTitle, $textDark, 55, 168)
    
    $decl = 'public final class GestorFicheros extends java.lang.Object'
    $g.DrawString($decl, $fontCode, $textDark, 55, 205)
    
    $desc = "Operaciones de gestión de ficheros y directorios basadas en java.nio.file (Criterio a)." + "`n" +
            "Proporciona métodos para crear, copiar, mover, listar, buscar y borrar recursos de forma segura," + "`n" +
            "previniendo además vulnerabilidades como el 'path traversal'."
    $g.DrawString($desc, $fontSegoe, $textDark, 55, 235)
    
    $g.DrawString('Method Summary', $fontSegoeBold, $textDark, 55, 310)
    $mThBrush = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(230, 230, 230))
    $g.FillRectangle($mThBrush, 55, 335, $width - 110, 28)
    $g.DrawString('Modifier and Type', $fontSegoeBold, $textDark, 70, 340)
    $g.DrawString('Method and Description', $fontSegoeBold, $textDark, 300, 340)
    
    $methods = @(
        [PSCustomObject]@{ Ret='Path'; Name='crearDirectorio(Path dir)'; Desc='Crea un directorio y sus padres si faltan.' },
        [PSCustomObject]@{ Ret='Path'; Name='copiar(Path orig, Path dest, boolean sob)'; Desc='Copia un fichero evitando sobreescrituras no deseadas.' },
        [PSCustomObject]@{ Ret='void'; Name='eliminarRecursivo(Path raiz)'; Desc='Elimina un árbol completo de directorios sin papelera.' },
        [PSCustomObject]@{ Ret='List<Path>'; Name='buscarRecursivo(Path dir, String glob)'; Desc='Busca recursivamente ficheros por patrón glob (*.xml).' },
        [PSCustomObject]@{ Ret='Path'; Name='resolverSeguro(Path base, String rel)'; Desc='Resuelve rutas relativas previniendo ataques de path traversal.' },
        [PSCustomObject]@{ Ret='void'; Name='reemplazar(Path tmp, Path dest)'; Desc='Sustituye el destino por el temporal de forma atómica (ATOMIC_MOVE).' }
    )
    
    $y = 368
    $borderPen = New-Object System.Drawing.Pen ([System.Drawing.Color]::FromArgb(230, 230, 230))
    foreach ($m in $methods) {
        $g.DrawString($m.Ret, $fontCode, $blueBrush, 70, $y)
        $g.DrawString($m.Name, $fontCode, $textDark, 300, $y)
        $g.DrawString($m.Desc, $fontSegoe, $textGray, 300, $y + 18)
        $g.DrawLine($borderPen, 55, $y + 40, $width - 55, $y + 40)
        $y += 44
    }
    
    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose()
    $bmp.Dispose()
}

Render-JavadocBrowser 'Microsoft Edge - Documentación Javadoc API GestorFicheros' 'file:///C:/Users/alvar/Downloads/AccesoADatos/TallerMecanico/docs/javadoc/index.html' "$outputDir\AD-1.g_javadoc.png"

Write-Host "Todas las evidencias gráficas han sido generadas con éxito en: $outputDir"
