package com.unisphere.model.resources;

/**
 * Requête d'interrogation XPath ou de validation XML pour UniResources.
 */
public class XPathQueryRequest {

    private String xml;
    private String expression;

    public XPathQueryRequest() {
    }

    public String getXml() { return xml; }
    public void setXml(String xml) { this.xml = xml; }
    public String getExpression() { return expression; }
    public void setExpression(String expression) { this.expression = expression; }
}
