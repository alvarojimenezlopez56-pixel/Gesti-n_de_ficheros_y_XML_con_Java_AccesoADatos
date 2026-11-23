<?xml version="1.0" encoding="UTF-8"?>
<!-- Transformación XML a CSV (texto plano delimitado por punto y coma) -->
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="text" encoding="UTF-8"/>

    <xsl:template match="/taller">
        <xsl:text>id;matricula;modelo;coste;kilometros&#10;</xsl:text>
        <xsl:for-each select="vehiculo">
            <xsl:value-of select="@id"/><xsl:text>;</xsl:text>
            <xsl:value-of select="normalize-space(matricula)"/><xsl:text>;</xsl:text>
            <xsl:value-of select="normalize-space(modelo)"/><xsl:text>;</xsl:text>
            <xsl:value-of select="coste"/><xsl:text>;</xsl:text>
            <xsl:value-of select="kilometros"/><xsl:text>&#10;</xsl:text>
        </xsl:for-each>
    </xsl:template>
</xsl:stylesheet>
