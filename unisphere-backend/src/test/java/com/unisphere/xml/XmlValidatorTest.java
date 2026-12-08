package com.unisphere.xml;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class XmlValidatorTest {

    private static final String STUDENT_XSD = "xsd/student-record.xsd";
    private static final String RESOURCES_XSD = "xsd/resources-catalog.xsd";

    @Test
    void validStudentDirectoryShouldPassXsdValidation() throws IOException {
        String xml = readResource("xsd/sample-students-directory.xml");
        assertTrue(XmlValidator.isValid(xml, STUDENT_XSD));
        assertTrue(XmlValidator.validateAllErrors(xml, STUDENT_XSD).isEmpty());
    }

    @Test
    void validResourcesCatalogShouldPassXsdValidation() throws IOException {
        String xml = readResource("xsd/sample-resources.xml");
        assertTrue(XmlValidator.isValid(xml, RESOURCES_XSD));
        assertTrue(XmlValidator.validateAllErrors(xml, RESOURCES_XSD).isEmpty());
    }

    @Test
    void invalidStudentMultipleFieldsShouldCollectAllErrorsWithLineNumbers() {
        String invalidXml = """
                <?xml version="1.0" encoding="UTF-8"?>
                <studentRecord xmlns="http://unisphere.com/xml/student">
                    <matricule>WRONG-01</matricule>
                    <firstName>S</firstName>
                    <lastName>Benali</lastName>
                    <email>invalid-email</email>
                    <major>GL</major>
                    <academicLevel>DOCTORAT</academicLevel>
                    <semester>12</semester>
                    <role>STUDENT</role>
                    <active>true</active>
                </studentRecord>
                """;

        List<String> errors = XmlValidator.validateAllErrors(invalidXml, STUDENT_XSD);
        assertFalse(XmlValidator.isValid(invalidXml, STUDENT_XSD));
        assertTrue(errors.size() >= 4, "Plusieurs erreurs XSD attendues, reçu : " + errors);
        assertTrue(errors.get(0).contains("Ligne"), "Le numéro de ligne doit apparaître : " + errors.get(0));
    }

    @Test
    void invalidResourceTypeAndMissingAttributeShouldFailValidation() {
        String invalidResourcesXml = """
                <?xml version="1.0" encoding="UTF-8"?>
                <resourcesCatalog xmlns="http://unisphere.com/xml/resources">
                    <resource id="10" type="VIDEO" semester="15">
                        <title>Cours Vidéo</title>
                        <subject>SOA</subject>
                        <resourceUrl>https://unisphere.edu/video</resourceUrl>
                        <authorMatricule>UNI-2026-001</authorMatricule>
                    </resource>
                </resourcesCatalog>
                """;

        assertFalse(XmlValidator.isValid(invalidResourcesXml, RESOURCES_XSD));
        assertThrows(IllegalArgumentException.class,
                () -> XmlValidator.validate(invalidResourcesXml, RESOURCES_XSD));
    }

    @Test
    void wrongElementSequenceOrderInResourcesShouldFailValidation() {
        String outOfOrderXml = """
                <?xml version="1.0" encoding="UTF-8"?>
                <resourcesCatalog xmlns="http://unisphere.com/xml/resources">
                    <resource id="1" type="COURS" semester="5">
                        <subject>SOA</subject>
                        <title>Ordre inversé</title>
                        <resourceUrl>https://unisphere.edu/doc.pdf</resourceUrl>
                        <authorMatricule>UNI-2026-001</authorMatricule>
                    </resource>
                </resourcesCatalog>
                """;

        List<String> errors = XmlValidator.validateAllErrors(outOfOrderXml, RESOURCES_XSD);
        assertEquals(false, errors.isEmpty());
    }

    @Test
    void emptyXmlOrMissingSchemaShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> XmlValidator.validate("   ", STUDENT_XSD));
        assertThrows(IllegalArgumentException.class,
                () -> XmlValidator.validate("<studentRecord/>", "xsd/inexistant.xsd"));
    }

    @Test
    void xxeDoctypePayloadShouldBeRejectedDuringValidation() {
        String xxeXml = """
                <?xml version="1.0" encoding="UTF-8"?>
                <!DOCTYPE resourcesCatalog [ <!ENTITY ext SYSTEM "file:///etc/passwd"> ]>
                <resourcesCatalog xmlns="http://unisphere.com/xml/resources">
                    <resource id="1" type="COURS" semester="5">
                        <title>&ext;</title>
                        <subject>SOA</subject>
                        <resourceUrl>https://unisphere.edu/doc.pdf</resourceUrl>
                        <authorMatricule>UNI-2026-001</authorMatricule>
                    </resource>
                </resourcesCatalog>
                """;
        assertFalse(XmlValidator.isValid(xxeXml, RESOURCES_XSD));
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
