package com.unisphere.xml;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class XPathHelperTest {

    private static final Map<String, String> RESOURCES_NS = Map.of("r", "http://unisphere.com/xml/resources");
    private static final Map<String, String> STUDENT_NS = Map.of("s", "http://unisphere.com/xml/student");

    @Test
    void shouldQueryResourcesByAttributesAndFunctions() throws IOException {
        String xml = readResource("xsd/sample-resources.xml");

        List<String> tpSem4 = XPathHelper.evaluateTextValues(
                xml, "//r:resource[@type='TP' and @semester='4']/r:title", RESOURCES_NS);
        assertEquals(List.of("TP2 - Développement Frontend React TypeScript"), tpSem4);

        List<String> authorIds = XPathHelper.evaluateTextValues(
                xml, "//r:resource[r:authorMatricule='UNI-2026-001']/@id", RESOURCES_NS);
        assertEquals(List.of("1", "2", "5"), authorIds);

        List<String> soapTitles = XPathHelper.evaluateTextValues(
                xml, "//r:resource[contains(r:title, 'SOAP')]/r:title", RESOURCES_NS);
        assertEquals(List.of("TD1 - Création d'un service SOAP avec JAX-WS"), soapTitles);

        assertEquals(5.0, XPathHelper.evaluateNumber(xml, "count(//r:resource)", RESOURCES_NS));
        assertEquals(3.0, XPathHelper.evaluateNumber(xml, "count(//r:resource[@semester='5'])", RESOURCES_NS));
        assertTrue(XPathHelper.evaluateBoolean(xml, "count(//r:resource[@type='EXAMEN']) > 0", RESOURCES_NS));
        assertFalse(XPathHelper.evaluateBoolean(xml, "count(//r:resource[@semester='1']) > 0", RESOURCES_NS));
        assertEquals("Jakarta EE",
                XPathHelper.evaluateString(xml, "string(//r:resource[@id='3']/r:subject)", RESOURCES_NS));
        assertEquals(List.of("5"),
                XPathHelper.evaluateFlexible(xml, "count(//r:resource)", RESOURCES_NS));
        assertEquals(List.of("3"),
                XPathHelper.evaluateFlexible(xml, "count(//r:resource[@semester='5'])", RESOURCES_NS));
        assertEquals(List.of("COURS"),
                XPathHelper.evaluateFlexible(xml, "string(//r:resource[@id='1']/@type)", RESOURCES_NS));
    }

    @Test
    void shouldQueryStudentsDirectoryWithXPath() throws IOException {
        String xml = readResource("xsd/sample-students-directory.xml");

        List<String> ing3 = XPathHelper.evaluateTextValues(
                xml, "//s:studentRecord[s:academicLevel='ING3']/s:matricule", STUDENT_NS);
        assertEquals(List.of("UNI-2026-001"), ing3);

        List<String> sem5Emails = XPathHelper.evaluateTextValues(
                xml, "//s:studentRecord[s:semester >= 5]/s:email", STUDENT_NS);
        assertEquals(List.of("salma.benali@unisphere.edu", "youssef.khelifi@unisphere.edu"), sem5Emails);

        List<String> inactive = XPathHelper.evaluateTextValues(
                xml, "//s:studentRecord[s:active='false']/s:matricule", STUDENT_NS);
        assertEquals(List.of("UNI-2026-003"), inactive);

        assertEquals(3.0, XPathHelper.evaluateNumber(
                xml, "count(//s:studentRecord[s:role='STUDENT'])", STUDENT_NS));
    }

    @Test
    void shouldRejectInvalidXPathAndDoctypeDeclarations() {
        assertThrows(IllegalArgumentException.class,
                () -> XPathHelper.evaluateTextValues("<root/>", "//*[invalid(", Map.of()));

        String xxePayload = """
                <?xml version="1.0" encoding="UTF-8"?>
                <!DOCTYPE foo [ <!ENTITY xxe "test"> ]>
                <root>&xxe;</root>
                """;
        assertThrows(IllegalArgumentException.class,
                () -> XPathHelper.evaluateTextValues(xxePayload, "/root", Map.of()));
    }

    private String readResource(String path) throws IOException {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream(path)) {
            if (stream == null) {
                throw new IOException("Ressource introuvable : " + path);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
