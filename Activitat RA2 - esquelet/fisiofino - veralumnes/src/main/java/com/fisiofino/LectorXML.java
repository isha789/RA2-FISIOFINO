
package com.fisiofino;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import com.fisiofino.model.MalaltiaPacient;
import com.fisiofino.model.Pacient;

public class LectorXML {

    static Pacient p;
    static MalaltiaPacient mp;

    // STEP 1: Read patients from XML
    public static List<Pacient> llegirPacients(Path entradaXML)
            throws IOException, ParserConfigurationException, SAXException {

        p = null;
        mp = null;

        Document doc = obtenirDocument(entradaXML);
        Element arrel = doc.getDocumentElement();

        List<Pacient> pacients = new ArrayList<>();

        recorrer(arrel, 0, pacients, new ArrayList<>());

        return pacients;
    }

    // STEP 2: Read patient diseases from XML
    public static List<MalaltiaPacient> llegirMalalties(Path entradaXML)
            throws IOException, ParserConfigurationException, SAXException {

        p = null;
        mp = null;

        Document doc = obtenirDocument(entradaXML);
        Element arrel = doc.getDocumentElement();

        List<MalaltiaPacient> malalties = new ArrayList<>();

        recorrer(arrel, 0, new ArrayList<>(), malalties);

        return malalties;
    }

    // STEP 3: Load the XML file
    public static Document obtenirDocument(Path entradaXML)
            throws IOException, ParserConfigurationException, SAXException {

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

        // Prevent external entities from being loaded
        factory.setFeature(
                "http://apache.org/xml/features/disallow-doctype-decl",
                true);

        factory.setFeature(
                "http://xml.org/sax/features/external-general-entities",
                false);

        factory.setFeature(
                "http://xml.org/sax/features/external-parameter-entities",
                false);

        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);

        DocumentBuilder builder = factory.newDocumentBuilder();

        try (InputStream is = Files.newInputStream(entradaXML)) {

            Document doc = builder.parse(is);
            doc.getDocumentElement().normalize();

            return doc;
        }
    }

    // STEP 4: Recursively read XML nodes
    public static void recorrer(
            Node node,
            int nivell,
            List<Pacient> pacients,
            List<MalaltiaPacient> malPacients) {

        // Ignore nodes that are not elements
        if (node.getNodeType() != Node.ELEMENT_NODE) {
            return;
        }

        String nodeName = node.getNodeName();

        // Each ClinicalDocument represents one patient
        if (nivell == 1 && nodeName.equals("ClinicalDocument")) {
            p = new Pacient();
        }

        // Each problem represents one patient disease
        if (nodeName.equals("problem")) {

            mp = new MalaltiaPacient();

            if (p != null) {
                mp.setNif(p.getNif());
                mp.setGivenName(p.getGivenName());
                mp.setFamilyName(p.getFamilyName());
            }
        }

        // STEP 5: READ XML ATTRIBUTES

        NamedNodeMap atributs = node.getAttributes();

        for (int i = 0; i < atributs.getLength(); i++) {

            Node at = atributs.item(i);

            String attributeName = at.getNodeName();
            String value = at.getNodeValue();

            // Telephone and email
            if (nodeName.equals("telecom")
                    && attributeName.equals("value")
                    && p != null) {

                if (value.startsWith("tel:")) {
                    p.setTelephone(value.substring(4));
                }

                if (value.startsWith("mailto:")) {
                    p.setEmail(value.substring(7));
                }
            }

            // Gender
            if (nodeName.equals("administrativeGenderCode")
                    && attributeName.equals("code")
                    && p != null) {

                p.setGender(value);
            }

            // Birth date
            if (nodeName.equals("birthTime")
                    && attributeName.equals("value")
                    && p != null) {

                LocalDate birthDate = LocalDate.parse(
                        value,
                        DateTimeFormatter.BASIC_ISO_DATE);

                p.setBirthDate(birthDate);
            }

            // SNOMED disease code
            if (nodeName.equals("code")
                    && attributeName.equals("code")
                    && node.getParentNode() != null
                    && node.getParentNode().getNodeName().equals("problem")
                    && mp != null) {

                mp.setSnomedCode(value);
            }
        }

        // STEP 6: READ ELEMENT TEXT

        if (esFulla(node)) {

            String text = node.getTextContent().trim();

            // Patient personal information
            if (p != null) {

                if (nodeName.equals("given")) {
                    p.setGivenName(text);
                }

                if (nodeName.equals("family")) {
                    p.setFamilyName(text);
                }

                if (nodeName.equals("dni")) {
                    p.setNif(text);
                }

                if (nodeName.equals("streetAddressLine")) {
                    p.setAddress(text);
                }

                if (nodeName.equals("city")) {
                    p.setCity(text);
                }

                if (nodeName.equals("postalCode")) {
                    p.setPostalCode(text);
                }

                if (nodeName.equals("country")) {
                    p.setCountry(text);
                }
            }

            // Disease information
            if (mp != null) {

                // Disease name
                if (nodeName.equals("code")
                        && node.getParentNode() != null
                        && node.getParentNode().getNodeName().equals("problem")) {

                    mp.setNameDisease(text);
                }

                // Disease status
                if (nodeName.equals("status")) {
                    mp.setStatus(text);
                }

                // Treatment / medication
                if (nodeName.equals("medication")) {

                    String previousTreatment = mp.getTreatment();

                    if (previousTreatment == null
                            || previousTreatment.isEmpty()) {

                        mp.setTreatment(text);

                    } else {

                        mp.setTreatment(
                                previousTreatment + ", " + text);
                    }
                }
            }

            return;
        }

        // STEP 7: RECURSIVELY VISIT CHILDREN

        NodeList fills = node.getChildNodes();

        for (int i = 0; i < fills.getLength(); i++) {

            recorrer(
                    fills.item(i),
                    nivell + 1,
                    pacients,
                    malPacients);
        }

        // STEP 8: SAVE THE COMPLETED DISEASE

        if (nodeName.equals("problem")) {

            if (mp != null) {
                malPacients.add(mp);
            }

            mp = null;
        }

        // STEP 9: SAVE THE COMPLETED PATIENT

        if (nivell == 1 && nodeName.equals("ClinicalDocument")) {

            if (p != null) {
                pacients.add(p);
            }

            p = null;
        }
    }

    // STEP 10: Check whether an element has child elements
    static boolean esFulla(Node node) {

        NodeList fills = node.getChildNodes();

        for (int i = 0; i < fills.getLength(); i++) {

            if (fills.item(i).getNodeType() == Node.ELEMENT_NODE) {
                return false;
            }
        }

        return true;
    }
}

