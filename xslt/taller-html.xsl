<?xml version="1.0" encoding="UTF-8"?>
<!-- Transformación XML a HTML (XSLT 1.0 estándar del JDK) -->
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="html" encoding="UTF-8" indent="yes"/>

    <xsl:template match="/taller">
        <html>
            <head>
                <title>Taller Mecánico PuntoJS - Listado de Vehículos</title>
                <style>
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        margin: 2em;
                        background-color: #f8fafc;
                        color: #1e293b;
                    }
                    h1 {
                        color: #0f172a;
                        border-bottom: 3px solid #0284c7;
                        padding-bottom: 0.3em;
                    }
                    .info {
                        color: #64748b;
                        margin-bottom: 1.5em;
                    }
                    table {
                        border-collapse: collapse;
                        width: 100%;
                        max-width: 900px;
                        background: white;
                        box-shadow: 0 4px 6px -1px rgb(0 0 0 / 0.1);
                        border-radius: 8px;
                        overflow: hidden;
                    }
                    th, td {
                        padding: 10px 16px;
                        text-align: left;
                        border-bottom: 1px solid #e2e8f0;
                    }
                    th {
                        background-color: #0f172a;
                        color: #ffffff;
                        font-weight: 600;
                        text-transform: uppercase;
                        font-size: 0.85em;
                        letter-spacing: 0.05em;
                    }
                    tr:hover {
                        background-color: #f1f5f9;
                    }
                    /* Formato condicional: vehículos de alto coste o kilometraje elevado */
                    .alto-coste {
                        color: #b91c1c;
                        font-weight: bold;
                        background-color: #fef2f2;
                    }
                    .revisado {
                        color: #15803d;
                        font-weight: 600;
                    }
                </style>
            </head>
            <body>
                <h1>Taller Mecánico PuntoJS</h1>
                <p class="info">Estado de reparaciones a fecha <strong><xsl:value-of select="@fecha"/></strong> | Total vehículos: <strong><xsl:value-of select="count(vehiculo)"/></strong></p>
                <table>
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Matrícula</th>
                            <th>Modelo</th>
                            <th>Coste Presupuesto</th>
                            <th>Kilómetros</th>
                        </tr>
                    </thead>
                    <tbody>
                        <xsl:for-each select="vehiculo">
                            <xsl:sort select="modelo"/>
                            <tr>
                                <td><xsl:value-of select="@id"/></td>
                                <td><strong><xsl:value-of select="matricula"/></strong></td>
                                <td><xsl:value-of select="modelo"/></td>
                                <td>
                                    <xsl:if test="coste &gt; 500.00">
                                        <xsl:attribute name="class">alto-coste</xsl:attribute>
                                    </xsl:if>
                                    <xsl:value-of select="format-number(coste, '0.00')"/><xsl:text> </xsl:text><xsl:value-of select="coste/@moneda"/>
                                </td>
                                <td>
                                    <xsl:value-of select="format-number(kilometros, '#,##0')"/><xsl:text> km</xsl:text>
                                </td>
                            </tr>
                        </xsl:for-each>
                    </tbody>
                </table>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>
