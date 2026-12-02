import javax.swing.*;

import org.w3c.dom.Node;

import java.awt.*;

public class GUI extends JFrame {
    private JTextArea textArea;
    private XMLManager xmlManager = new XMLManager();

    private JButton loadButton;
    private JButton makeButton;
    private JButton findButton;
    private JButton saveButton;
    private JButton printButton;
    private JButton insertButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton exitButton;

    public GUI() {

        setTitle("XML-Final-Project");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        textArea = new JTextArea();
        textArea.setEditable(false);

        loadButton = new JButton("Load");
        makeButton = new JButton("Make");
        findButton = new JButton("Find");
        saveButton = new JButton("Save");
        printButton = new JButton("Print");
        insertButton = new JButton("Insert");
        updateButton = new JButton("Update");
        deleteButton = new JButton("Delete");
        exitButton = new JButton("Exit");

        JPanel menuPanel = new JPanel();

        menuPanel.add(loadButton);
        menuPanel.add(makeButton);
        menuPanel.add(findButton);
        menuPanel.add(saveButton);
        menuPanel.add(printButton);
        menuPanel.add(insertButton);
        menuPanel.add(updateButton);
        menuPanel.add(deleteButton);
        menuPanel.add(exitButton);

        textArea = new JTextArea();
        textArea.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(textArea);

        add(menuPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Load
        loadButton.addActionListener(e -> {

            JFileChooser fileChooser = new JFileChooser(".");

            if (fileChooser.showOpenDialog(GUI.this) == JFileChooser.APPROVE_OPTION) {

                String uri = fileChooser
                        .getSelectedFile()
                        .getAbsolutePath();

                xmlManager.load(uri);

            }
        });

        // Make
        makeButton.addActionListener(e -> {

            String rootName = JOptionPane.showInputDialog(
                    this, "루트 노드 이름을 입력해주세요.");

            if (rootName != null && !rootName.isEmpty()) {

                xmlManager.make(rootName);

            }
        });

        // Save
        saveButton.addActionListener(e -> {

            JFileChooser fileChooser = new JFileChooser();

            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {

                String fileName = fileChooser
                        .getSelectedFile()
                        .getAbsolutePath();

                xmlManager.save(fileName);

            }
        });

        // find
        findButton.addActionListener(e -> {
            String type = JOptionPane.showInputDialog(this,
                    "검색할 노드이름의 타입을 선택해주세요.(1.ELEMENT 2.ATTRIBUTE 3.TEXT 4.COMMENT");

            String targetNodeName = JOptionPane.showInputDialog(this, "검색할 노드이름을 입력해주세요.");

            Node root = xmlManager.getRoot();
            xmlManager.getSelectedNodes().clear();
            xmlManager.find(root, targetNodeName, type);

            if (xmlManager.getSelectedNodes().isEmpty()) {
                System.out.println("검색된 노드가 없습니다.");

            }
            textArea.setText("");
            String text = "";

            text = xmlManager.getText();

            textArea.setText(text);
        });
      
        // print(traverse)
        printButton.addActionListener(e -> {
            textArea.setText(xmlManager.traverse(xmlManager.getRoot(), " "));

        });

        // Insert
        insertButton.addActionListener(e -> {

            String parentNodeName = JOptionPane.showInputDialog(
                    this, "부모 노드의 이름을 입력해주세요.");

            if (parentNodeName == null)
                return;

            xmlManager.getSelectedNodes().clear();

            xmlManager.find(xmlManager.getRoot(), parentNodeName, "1");

            if (xmlManager.getSelectedNodes().isEmpty()) {
                textArea.setText("검색된 노드가 없습니다.");
                return;
            }

            textArea.setText(xmlManager.getText());

            int nodeIdx = Integer.parseInt(JOptionPane.showInputDialog(
                    this, "몇 번째 부모 노드에 삽입하시겠습니까?"));

            if (nodeIdx < 1 || nodeIdx > xmlManager.getSelectedNodes().size()) {
                textArea.setText("잘못된 노드 번호입니다.");
                return;
            }

            String type = JOptionPane.showInputDialog(this,
                    "추가할 노드의 타입을 입력해주세요. 1.ELEMENT 2.ATTRIBUTE 3.TEXT 4.COMMENT");

            if (type == null)
                return;

            String nodeName = "";
            int select = 0;

        
            if (type.equals("1") || type.equals("2")) {
                nodeName = JOptionPane.showInputDialog(
                        this, "추가할 노드의 이름을 입력해주세요.");
            }

            // Attribute
            if (!type.equals("2")) {

                Node parent = xmlManager.getSelectedNodes().get(nodeIdx - 1);

                textArea.setText(xmlManager.traverse(parent, " "));

                select = Integer.parseInt(JOptionPane.showInputDialog(
                        this, "추가할 자식 노드의 인덱스를 입력해주세요. 0부터"));

                if (select < 0 || select > parent.getChildNodes().getLength()) {
                    textArea.setText("잘못된 위치입니다.");
                    return;
                }
            }

            String nodeValue = JOptionPane.showInputDialog(
                    this, "추가할 노드의 값을 입력해주세요.");

            if (nodeValue == null)
                return;

            xmlManager.insert(parentNodeName, nodeIdx, type,
                    nodeName, select, nodeValue);

            textArea.setText(xmlManager.traverse(xmlManager.getRoot(), " "));
        });

        // Update

        // delete
        deleteButton.addActionListener(e -> {
            String type = JOptionPane.showInputDialog(this,
                    "삭제할 노드의 타입을 입력해주세요. 1.ELEMENT 2.ATTRIBUTE 3.TEXT 4.COMMENT");
            String targetNodeName = JOptionPane.showInputDialog(this, "삭제할 노드이름을 입력해주세요.");

            xmlManager.getSelectedNodes().clear();
            xmlManager.find(xmlManager.getRoot(), targetNodeName, type);

            if (xmlManager.getSelectedNodes().isEmpty()) {
                textArea.setText("검색된 노드가 없습니다.");
                return;
            }

            String text = xmlManager.getText();
            textArea.setText(text);
            int select = Integer.parseInt(JOptionPane.showInputDialog(this, "몇번쨰 노드를 삭제하시겠습니까?"));

            if (select < 1 || select > xmlManager.getSelectedNodes().size()) {
                System.out.println("잘못된 노드 번호입니다.");
                return;
            }
            xmlManager.delete(select, "");
            text = xmlManager.getText();

            textArea.setText(xmlManager.traverse(xmlManager.getRoot(), " "));

        });

        // Exit
        exitButton.addActionListener(e -> {
            System.exit(0);
        });

        setVisible(true);
    }
}