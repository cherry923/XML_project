import java.io.IOException;
import java.util.*;

import javax.swing.SwingUtilities;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.FactoryConfigurationError;
import javax.xml.parsers.ParserConfigurationException;
import org.xml.sax.SAXException;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class Main {
    private static String uri;

    public static void main(String argv[]) {
        GUI gui = new GUI();
        gui.setVisible(true);
        
        int select = 0;
        String nodeName = "";
        String type;
        if (argv.length == 0) {
            System.err.println("Usage: java DOMTraverseuri ...");
            System.exit(1);
        }
        uri = argv[0];
        XMLvalidation_DTD DTD_validation = new XMLvalidation_DTD();

        if (argv.length == 2 && argv[1].equals("-v")) {
            // DTD유효성 검사
            DTD_validation.setValidate(true);

            if (DTD_validation.validate(uri)) {
                System.out.println("DTD 유효성 검사 성공");
            } else {
                System.out.println("DTD 유효성 검사 실패");
                return;
            }

        } else if (argv.length == 3 && argv[2].equals("-v")) { // XSD

            XMLvalidation_XSD.xmlFile = argv[0];
            XMLvalidation_XSD.xsdFile = argv[1];
            XMLvalidation_XSD.validationCheck = true;
            XMLvalidation_XSD XML_XSD = new XMLvalidation_XSD();

        } else if (argv.length == 1) { // 유효성검사 없이 실행
            DTD_validation.setValidate(false);
            DTD_validation.validate(uri);
        } else {
            System.out.println("잘못된 선언입니다.");
            return;
        }

        XMLManager xmlManager = new XMLManager();
        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.println("1.load 2.make 3.find 4.save 5.traverse 6.insert 7.update 8.delete 9.exit");
            System.out.println("메뉴를 선택해주세요:");
            String selectedMenu = sc.nextLine();
            String fileName = "";

            switch (selectedMenu) {

                case "1":
                    xmlManager.load(uri);
                    break;

                case "2":
                    if (xmlManager.getRoot() != null) {
                        System.out.println("기존 작업 중인 XML을 저장할 파일명을 입력해주세요");
                        String saveName = sc.nextLine();
                        xmlManager.save(saveName);
                    }

                    System.out.println("새로운 트리의 루트 노드 이름을 입력해주세요.");
                    String rootName = sc.nextLine();

                    xmlManager.make(rootName);
                    System.out.println("트리가 생성되었습니다.");

                    break;

                case "3":

                    System.out.println("검색할 노드의 타입을 선택해주세요. 1.ELEMENT 2.ATTRIBUTE 3.TEXT 4.COMMENT");
                    type = sc.nextLine();

                    System.out.println("검색할 노드이름을 입력해주세요");
                    String name = sc.nextLine();

                    Node root = xmlManager.getRoot();

                    xmlManager.getSelectedNodes().clear();
                    xmlManager.find(root, name, type);

                    if (xmlManager.getSelectedNodes().isEmpty()) {
                        System.out.println("검색된 노드가 없습니다.");
                        break;
                    }

                    break;

                case "4":

                    System.out.println("저장할 파일명을 입력해주세요.");
                    fileName = sc.nextLine();

                    xmlManager.save(fileName);
                    break;

                case "5":
                    System.out.println(xmlManager.traverse(xmlManager.getRoot(), " "));
                    break;

                case "6":
                    System.out.println("추가할 노드의 타입을 입력해주세요. 1.ELEMENT 2.ATTRIBUTE 3.TEXT 4.COMMENT");
                    type = sc.nextLine();

                    System.out.println("추가할 노드의 이름을 입력해주세요");
                    nodeName = sc.nextLine();

                    System.out.println("추가할 노드의 부모노드 이름을 입력해주세요");
                    String parentNodeName = sc.nextLine();

                    xmlManager.getSelectedNodes().clear();

                    root = xmlManager.getRoot();

                    if (root.getNodeName().equals(parentNodeName)) { // 루트노드는 따로처리 부모노드가 존재하지않아서
                        xmlManager.getSelectedNodes().add(root);
                        for (int i = 0; i < xmlManager.getSelectedNodes().size(); i++) {
                            System.out.println(i + 1 + "." + xmlManager.getSelectedNodes().get(i).getNodeName());
                        }
                    } else {
                        xmlManager.find(root, parentNodeName, "1");// 추가할 노드의 부모노드가 될 리스트를 출력
                    }

                    if (xmlManager.getSelectedNodes().isEmpty()) {
                        System.out.println("검색된 노드가 없습니다.");
                        break;
                    }
                    System.out.println("몇번째 노드에 추가하시겠습니까?");
                    int nodeIdx = Integer.parseInt(sc.nextLine());

                    System.out.println("추가할 노드의 값을 입력해주세요.");
                    String nodeValue = sc.nextLine();

                    List<Node> selectedNodes = xmlManager.getSelectedNodes();
                    Node selectedNode = selectedNodes.get(nodeIdx - 1);

                    NodeList children = selectedNode.getChildNodes();

                    if (children.getLength() == 0) {
                        System.out.println("해당 부모노드의 자식이 존재하지않아 첫 번째 자식으로 추가합니다.");
                        xmlManager.insert(parentNodeName, nodeIdx, type, nodeName, 0, nodeValue);
                    } else {
                        for (int i = 0; i < children.getLength(); i++) {
                            Node child = children.item(i);
                            System.out.println(i + 1 + "." + child.getNodeName());
                        }

                        System.out.println("위치를 입력해주세요(입력된 위치의 앞부분에 추가됩니다.)");
                        select = Integer.parseInt(sc.nextLine());

                        xmlManager.insert(parentNodeName, nodeIdx, type, nodeName, select - 1, nodeValue);
                    }
                    break;

                case "7":
                    System.out.print("수정할 노드의 타입일 입력해주세요. 1.ELEMENT 2.ATTRIBUTE 3.TEXT 4.COMMENT");
                    type = sc.nextLine();
                    System.out.println("수정할 노드의 이름을 입력해주세요");
                    nodeName = sc.nextLine();

                    xmlManager.getSelectedNodes().clear();
                    xmlManager.find(xmlManager.getRoot(), nodeName, type);

                    if (xmlManager.getSelectedNodes().isEmpty()) {
                        System.out.println("검색된 노드가 없습니다.");
                        break;
                    }

                    System.out.println("몇 번째 노드를 수정하시겠습니까?");
                    select = Integer.parseInt(sc.nextLine());

                    if (select < 1 || select > xmlManager.getSelectedNodes().size()) {
                        System.out.println("잘못된 노드 번호입니다.");
                        break;
                    }

                    String updateName = "";
                    String updateValue = "";

                    System.out.println("변경할 노드의 이름을 입력해주세요");
                    updateName = sc.nextLine();
                    System.out.println("변경할 노드의 값을 입력해주세요.");
                    updateValue = sc.nextLine();

                    xmlManager.update(select, type, updateName, updateValue);
                    break;

                case "8":
                    System.out.println("삭제할 노드의 타입을 입력해주세요. 1.ELEMENT 2.ATTRIBUTE 3.TEXT 4.COMMEENT");
                    type = sc.nextLine();
                    System.out.println("삭제할 노드의 이름을 입력해주세요");
                    nodeName = sc.nextLine();
                    xmlManager.getSelectedNodes().clear();
                    xmlManager.find(xmlManager.getRoot(), nodeName, type);

                    if (xmlManager.getSelectedNodes().isEmpty()) {
                        System.out.println("검색된 노드가 없습니다.");
                        break;
                    }
                    System.out.println("몇 번째 노드를 삭제하시겠습니까?");
                    select = Integer.parseInt(sc.nextLine());

                    if (select < 1 || select > xmlManager.getSelectedNodes().size()) {
                        System.out.println("잘못된 노드 번호입니다.");
                        return;
                    }

                    xmlManager.delete(select, type);
                    break;
                case "9":
                    return;

            }
        }
    }

}