package com.unisphere.xml;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class XsdSchemaSmokeTest {

    @Test
    void sampleStudentXmlShouldMatchStudentXsd() throws IOException {
        String xml = readClasspathResource("xsd/sample-student.xml");
        XmlValidator.validate(xml, "xsd/student-record.xsd");
    }

    @Test
    void invalidStudentXmlShouldFailXsdValidation() {
        String invalidXml = """
                <?xml version="1.0" encoding="UTF-8"?>
                <studentRecord xmlns="http://unisphere.com/xml/student">
                    <matricule>BAD-MATRICULE</matricule>
                    <firstName>A</firstName>
                    <lastName>Test</lastName>
                    <email>not-an-email</email>
                    <major>GL</major>
                    <academicLevel>ING3</academicLevel>
                    <semester>5</semester>
                </studentRecord>
                """;

        assertThrows(IllegalArgumentException.class,
                () -> XmlValidator.validate(invalidXml, "xsd/student-record.xsd"));
    }

    @Test
    void sampleResourcesXmlShouldMatchResourcesXsdAndSupportXPath() throws IOException {
        String xml = readClasspathResource("xsd/sample-resources.xml");
        XmlValidator.validate(xml, "xsd/resources-catalog.xsd");

        List<String> soaTitles = XPathHelper.evaluateTextValues(
                xml,
                "//r:resource[r:subject='SOA']/r:title",
                Map.of("r", "http://unisphere.com/xml/resources")
        );

        assertEquals(2, soaTitles.size());
        assertEquals("Support complet XML, XSD et XPath", soaTitles.get(0));
    }

    private String readClasspathResource(String path) throws IOException {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream(path)) {
            if (stream == null) {
                throw new IOException("Ressource introuvable : " + path);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
