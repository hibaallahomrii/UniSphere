package com.unisphere.xml;

import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Utilitaire de validation de documents XML par rapport à un schéma XSD du classpath.
 */
public final class XmlValidator {

    private XmlValidator() {
    }

    /**
     * Valide un XML contre un XSD et lève une {@link IllegalArgumentException} en cas d'erreur.
     */
    public static void validate(String xmlContent, String xsdClasspathLocation) {
        List<String> errors = validateAllErrors(xmlContent, xsdClasspathLocation);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(
                    "Document XML invalide selon le schéma XSD : " + String.join(" | ", errors)
            );
        }
    }

    /**
     * Indique simplement si un document XML est conforme au schéma XSD donné.
     */
    public static boolean isValid(String xmlContent, String xsdClasspathLocation) {
        if (xmlContent == null || xmlContent.isBlank()) {
            return false;
        }
        return validateAllErrors(xmlContent, xsdClasspathLocation).isEmpty();
    }

    /**
     * Valide un document XML contre un schéma XSD et retourne toutes les erreurs détectées
     * avec leur position (ligne, colonne). Retourne une liste vide si le document est valide.
     */
    public static List<String> validateAllErrors(String xmlContent, String xsdClasspathLocation) {
        if (xmlContent == null || xmlContent.isBlank()) {
            throw new IllegalArgumentException("Le contenu XML ne peut pas être vide.");
        }
        if (xsdClasspathLocation == null || xsdClasspathLocation.isBlank()) {
            throw new IllegalArgumentException("Le chemin du schéma XSD ne peut pas être vide.");
        }

        try (InputStream xsdStream = XmlValidator.class.getClassLoader().getResourceAsStream(xsdClasspathLocation)) {
            if (xsdStream == null) {
                throw new IllegalArgumentException("Schéma XSD introuvable : " + xsdClasspathLocation);
            }

            SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            schemaFactory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

            Schema schema = schemaFactory.newSchema(new StreamSource(xsdStream));
            Validator validator = schema.newValidator();
            validator.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            validator.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            validator.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

            List<String> collectedErrors = new ArrayList<>();
            validator.setErrorHandler(new CollectingErrorHandler(collectedErrors));
            validator.validate(new StreamSource(new StringReader(xmlContent)));

            return Collections.unmodifiableList(collectedErrors);
        } catch (SAXException e) {
            return List.of(formatSaxMessage(e));
        } catch (IOException e) {
            throw new IllegalStateException("Erreur de lecture lors de la validation XML.", e);
        }
    }

    private static String formatSaxMessage(SAXException exception) {
        if (exception instanceof SAXParseException parseException) {
            return String.format("Ligne %d, colonne %d : %s",
                    parseException.getLineNumber(),
                    parseException.getColumnNumber(),
                    parseException.getMessage());
        }
        return exception.getMessage();
    }

    private static final class CollectingErrorHandler implements ErrorHandler {
        private final List<String> errors;

        private CollectingErrorHandler(List<String> errors) {
            this.errors = errors;
        }

        @Override
        public void warning(SAXParseException exception) {
            errors.add("Avertissement - " + formatSaxMessage(exception));
        }

        @Override
        public void error(SAXParseException exception) {
            errors.add(formatSaxMessage(exception));
        }

        @Override
        public void fatalError(SAXParseException exception) throws SAXException {
            errors.add("Erreur fatale - " + formatSaxMessage(exception));
            throw exception;
        }
    }
}
