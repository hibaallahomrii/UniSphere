package com.unisphere.xml;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.XMLConstants;
import javax.xml.namespace.NamespaceContext;
import javax.xml.namespace.QName;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathFactory;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Utilitaire d'interrogation de documents XML via XPath avec gestion des namespaces.
 * Supporte les requêtes retournant une liste de nœuds, une chaîne, un nombre ou un booléen.
 */
public final class XPathHelper {

    private XPathHelper() {
    }

    /**
     * Évalue une expression XPath retournant un ensemble de nœuds (NODESET) ou, à défaut,
     * une valeur scalaire (ex: count(...), sum(...), string(...), boolean(...)).
     */
    public static List<String> evaluateFlexible(String xmlContent, String expression, Map<String, String> namespaces) {
        if (xmlContent == null || xmlContent.isBlank()) {
            throw new IllegalArgumentException("Le contenu XML ne peut pas être vide.");
        }
        if (expression == null || expression.isBlank()) {
            throw new IllegalArgumentException("L'expression XPath ne peut pas être vide.");
        }

        try {
            Document document = parseSecureDom(xmlContent);
            XPathExpression compiled = createXPath(namespaces).compile(expression);
            try {
                NodeList nodes = (NodeList) compiled.evaluate(document, XPathConstants.NODESET);
                List<String> results = new ArrayList<>(nodes.getLength());
                for (int i = 0; i < nodes.getLength(); i++) {
                    String text = nodes.item(i).getTextContent();
                    if (text != null) {
                        results.add(text.trim());
                    }
                }
                return results;
            } catch (javax.xml.xpath.XPathExpressionException scalarFallback) {
                String scalar = (String) compiled.evaluate(document, XPathConstants.STRING);
                return scalar == null || scalar.isBlank() ? List.of() : List.of(scalar.trim());
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Erreur lors de l'évaluation XPath : " + e.getMessage(), e);
        }
    }

    /**
     * Évalue une expression XPath retournant un ensemble de nœuds (NODESET) et extrait leurs textes.
     */
    public static List<String> evaluateTextValues(String xmlContent, String expression, Map<String, String> namespaces) {
        NodeList nodes = (NodeList) evaluateRaw(xmlContent, expression, namespaces, XPathConstants.NODESET);
        List<String> results = new ArrayList<>(nodes.getLength());
        for (int i = 0; i < nodes.getLength(); i++) {
            String text = nodes.item(i).getTextContent();
            if (text != null) {
                results.add(text.trim());
            }
        }
        return results;
    }

    /**
     * Évalue une expression XPath retournant une chaîne unique (ex: string(...), nom d'élément).
     */
    public static String evaluateString(String xmlContent, String expression, Map<String, String> namespaces) {
        String value = (String) evaluateRaw(xmlContent, expression, namespaces, XPathConstants.STRING);
        return value == null ? "" : value.trim();
    }

    /**
     * Évalue une expression XPath numérique (ex: count(...), sum(...)).
     */
    public static double evaluateNumber(String xmlContent, String expression, Map<String, String> namespaces) {
        Number value = (Number) evaluateRaw(xmlContent, expression, namespaces, XPathConstants.NUMBER);
        return value == null ? Double.NaN : value.doubleValue();
    }

    /**
     * Évalue une expression XPath booléenne (ex: boolean(...), count(...) > 0).
     */
    public static boolean evaluateBoolean(String xmlContent, String expression, Map<String, String> namespaces) {
        Boolean value = (Boolean) evaluateRaw(xmlContent, expression, namespaces, XPathConstants.BOOLEAN);
        return Boolean.TRUE.equals(value);
    }

    private static Object evaluateRaw(String xmlContent, String expression, Map<String, String> namespaces, QName returnType) {
        if (xmlContent == null || xmlContent.isBlank()) {
            throw new IllegalArgumentException("Le contenu XML ne peut pas être vide.");
        }
        if (expression == null || expression.isBlank()) {
            throw new IllegalArgumentException("L'expression XPath ne peut pas être vide.");
        }

        try {
            Document document = parseSecureDom(xmlContent);
            XPath xpath = createXPath(namespaces);
            XPathExpression compiled = xpath.compile(expression);
            return compiled.evaluate(document, returnType);
        } catch (Exception e) {
            throw new IllegalArgumentException("Erreur lors de l'évaluation XPath : " + e.getMessage(), e);
        }
    }

    private static Document parseSecureDom(String xmlContent) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setExpandEntityReferences(false);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);

        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.parse(new InputSource(new StringReader(xmlContent)));
    }

    private static XPath createXPath(Map<String, String> namespaces) {
        XPath xpath = XPathFactory.newInstance().newXPath();
        if (namespaces != null && !namespaces.isEmpty()) {
            xpath.setNamespaceContext(new MapNamespaceContext(namespaces));
        }
        return xpath;
    }

    private static final class MapNamespaceContext implements NamespaceContext {
        private final Map<String, String> prefixToUri;

        private MapNamespaceContext(Map<String, String> prefixToUri) {
            this.prefixToUri = prefixToUri;
        }

        @Override
        public String getNamespaceURI(String prefix) {
            return prefixToUri.getOrDefault(prefix, XMLConstants.NULL_NS_URI);
        }

        @Override
        public String getPrefix(String namespaceURI) {
            return prefixToUri.entrySet().stream()
                    .filter(entry -> entry.getValue().equals(namespaceURI))
                    .map(Map.Entry::getKey)
                    .findFirst()
                    .orElse(null);
        }

        @Override
        public Iterator<String> getPrefixes(String namespaceURI) {
            String prefix = getPrefix(namespaceURI);
            return prefix == null ? Collections.emptyIterator() : List.of(prefix).iterator();
        }
    }
}
