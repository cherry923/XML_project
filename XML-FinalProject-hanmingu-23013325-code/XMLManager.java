import org.xml.sax.SAXException;
import java.util.*;

import java.io.IOException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.FactoryConfigurationError;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Attr;
import org.w3c.dom.bootstrap.DOMImplementationRegistry;
import org.w3c.dom.ls.DOMImplementationLS;
import org.w3c.dom.ls.LSSerializer;
import org.w3c.dom.ls.LSOutput;
import java.io.FileOutputStream;

public class XMLManager {
    // private NodeList nodeList;
    private Document doc = null;
    private Node root;
    private List<Node> selectedNodes = new ArrayList<>();

    public void load(String uri) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            doc = builder.parse(uri);
            root = doc.getDocumentElement();

            System.out.println("load성공 하였습니다.");

        } catch (FactoryConfigurationError e) {
        } catch (ParserConfigurationException e) {
        } catch (SAXException e) {
            // parsing error
            e.printStackTrace(System.err);
        } catch (IOException e) {
            // i/o error
            e.printStackTrace(System.err);
        }
    }

    public void make(String rootName) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();

            doc = builder.newDocument();

            root = doc.createElement(rootName);
            doc.appendChild(root);

            selectedNodes.clear();

        } catch (Exception e) {

        }
    }

    public void find(Node node, String nodeName, String type) {
        if (node == null) {
            System.out.println("load된 xml파일이 존재하지 않습니다.");
            return;
        }
        if (type.equals("2")) { // Attribute 노드만 따로처리
            if (node.hasAttributes()) {
                NamedNodeMap attributes = node.getAttributes();
                for (int i = 0; i < attributes.getLength(); i++) {
                    Node attribute = attributes.item(i);
                    if (attribute.getNodeName().equals(nodeName)) {
                        selectedNodes.add(attribute);
                    }
                }
            }
        } else {
            if (node.getNodeName().equals(nodeName)) {

                selectedNodes.add(node);
            }
        }

        NodeList children = node.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            find(child, nodeName, type);
        }

    }

    public void save(String fileName) {
        if (getRoot() == null) {
            System.out.println("xml파일을 load해주세요.");
            return;
        }
        try {
            DOMImplementationRegistry registry = DOMImplementationRegistry.newInstance();

            DOMImplementationLS impl = (DOMImplementationLS) registry.getDOMImplementation("LS");

            LSSerializer serializer = impl.createLSSerializer();
            serializer.getDomConfig().setParameter("format-pretty-print", true);
            LSOutput output = impl.createLSOutput();

            FileOutputStream fos = new FileOutputStream(fileName);
            output.setByteStream(fos);

            serializer.write(doc, output);
            fos.close();

            System.out.println("XML 저장 완료");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String traverse(Node node, String indent) {
        if (getRoot() == null) {
            System.out.println("xml파일을 load해주세요.");
            return null;
        }
        String text = "";

        if (node == null)
            return text;

        int type = node.getNodeType();
        switch (type) {
            case Node.DOCUMENT_NODE:
                text += indent + "[Document] " + node.getNodeName();
                break;

            case Node.ELEMENT_NODE:
                text += indent + "[Element] " + node.getNodeName() + " ";
                if (node.hasAttributes()) {
                    NamedNodeMap childAttributes = node.getAttributes();
                    for (int j = 0; j < childAttributes.getLength(); j++) {
                        Node attribute = childAttributes.item(j);
                        text += "[ATTRIBUTE] ";
                        text += attribute.getNodeName() + ": " + attribute.getNodeValue()
                                + " ";
                    }
                }
                text += "\n"; // System.out.println();
                break;

            case Node.COMMENT_NODE:
                text += indent + "[COMMENT] ";
                text += node.getNodeName();
                text += "  " + node.getNodeValue();
                break;

            case Node.TEXT_NODE:
                text += indent + "[TEXT] ";
                text += node.getNodeName();
                text += "  " + node.getNodeValue();
                break;
        }

        NodeList children = node.getChildNodes();
        if (children != null) {
            int len = children.getLength();
            for (int i = 0; i < len; i++)
                text += traverse(children.item(i), indent + "   ");
        }

        return text;
    }

    public void insert(String parentNodeName, int nodeIdx, String type, String nodeName, int select, String nodeValue) {
        if (getRoot() == null) {
            System.out.println("xml파일을 load해주세요.");
            return;
        }
        Node parent = selectedNodes.get(nodeIdx - 1);

        NodeList children = parent.getChildNodes();
        Node newNode;

        Node reference = children.item(select);
        Node textNode = doc.createTextNode("\n ");

        switch (type) {

            case "1": // element 노드
                newNode = doc.createElement(nodeName);
                newNode.appendChild(doc.createTextNode(nodeValue));

                reference = children.item(select);
                textNode = doc.createTextNode("\n ");

                parent.insertBefore(textNode, reference);
                parent.insertBefore(newNode, reference);
                System.out.println();
                break;

            case "2": // attribute 노드 노드의 속성설정
                Element element = (Element) parent;
                element.setAttribute(nodeName, nodeValue);
                break;

            case "3": // text 노드
                newNode = doc.createTextNode(nodeValue);

                parent.insertBefore(textNode, reference);
                parent.insertBefore(newNode, reference);
                break;
            case "4": // comment 노드
                newNode = doc.createComment(nodeValue);
                parent.insertBefore(textNode, reference);
                parent.insertBefore(newNode, reference);
                break;

        }

        children = parent.getChildNodes();
        Node selectedNode = children.item(select);
        String outName = selectedNode.getNodeName();
        System.out.println("item(" + select + "):" + outName);

    }

    public void update(int select, String type, String name, String value) {
        if (getRoot() == null) {
            System.out.println("xml파일을 load해주세요.");
            return;
        }
        if (select < 1 || select > selectedNodes.size()) {
            System.out.println("잘못된 노드 번호입니다.");
            return;
        }

        Node selectedNode = selectedNodes.get(select - 1);
        Node parent;
        if (type.equals("2")) { // Attribute노드만 따로처리 getParentNode가 적용 안됨
            parent = (((Attr) selectedNode).getOwnerElement());
        } else {
            parent = selectedNode.getParentNode();
        }

        Element newNode = doc.createElement(name);
        switch (type) {

            case "1": // element 노드

                newNode.setTextContent(value); // 노드의 값 설정

                parent.replaceChild(newNode, selectedNode);

                break;

            case "2": // attribute 노드
                ((Element) parent).setAttribute(name, value);
                break;

            case "3": // text 노드
                newNode.setTextContent(value); // 노드의 값 설정

                parent.replaceChild(newNode, selectedNode);
                break;
            case "4": // comment 노드
                newNode.setTextContent(value); // 노드의 값 설정

                parent.replaceChild(newNode, selectedNode);
                break;

        }

        System.out.println("수정 완료");
    }

    public void delete(int select, String type) {
        if (getRoot() == null) {
            System.out.println("xml파일을 load해주세요.");
            return;
        }
        Node selectedNode = selectedNodes.get(select - 1);
        Node parent;

        if (type.equals("2")) { // Attribute노드만 따로처리 getParentNode가 적용 안됨
            parent = (((Attr) selectedNode).getOwnerElement());
            ((Element) parent).removeAttribute(selectedNode.getNodeName());
        } else {// 나머지 노드 처리부분
            parent = selectedNode.getParentNode();

            Node previousNode = selectedNode.getPreviousSibling();

            if (previousNode != null &&
                    previousNode.getNodeType() == Node.TEXT_NODE) {

                parent.removeChild(previousNode);
            } // #text 노드 삭제

            parent.removeChild(selectedNode);
            selectedNodes.remove(select - 1);
        }

        String outName = selectedNode.getNodeName();

        System.out.println("item(" + select + ")=" + outName + "가 삭제 되었습니다.");
    }

    public String getText() { // GUI 용 각 기능별 결과 print함수
        String text = "";

        for (Node node : getSelectedNodes()) {

            String value = node.getNodeValue();

            if (node.getNodeType() == Node.TEXT_NODE) {
                value = value.replace("\n", "\\n").replace(" ", "␣"); // 공백, 줄바꿈 화면상에 표시
            } else if (node.getNodeType() == Node.ATTRIBUTE_NODE) { // 해당 노드가 attribute일 경우 getOwnerElement사용(수업시간 외 기능)
                text += "[" + ((Attr) node).getOwnerElement().getNodeName() + ", "
                        + getSiblingIndex(node) + "] "
                        + node.getNodeName() + " : "
                        + value + "\n";
            } else {

                text += "[" + node.getParentNode().getNodeName() + ", "
                        + getSiblingIndex(node) + "] "
                        + node.getNodeName() + " : "
                        + value + "\n";
            }
        }

        return text;

    }

    // 따로 작성한 기능

    public int getDepth(Node node) {
        int index = 0;
        while ((node = node.getParentNode()) != null)
            index++;
        return index;
    }

    protected int getSiblingIndex(Node node) { // 9장 실습 dom3 실습코드 참고하였습니다.
        int index = 1;

        while ((node = node.getPreviousSibling()) != null)
            if (node.getNodeType() != Node.TEXT_NODE
                    && node.getNodeType() != Node.COMMENT_NODE)
                index++;

        return index;
    }

    public Node getRoot() {
        if (doc == null) {
            return null;
        }
        return doc.getDocumentElement();
    }

    public List<Node> getSelectedNodes() {
        return selectedNodes;
    }

    public Node addElement(Node parent, Node reference, String name, String value) {

        Element newElement = doc.createElement(name);
        newElement.setTextContent(value);

        parent.insertBefore(newElement, reference);

        return newElement;
    }

}