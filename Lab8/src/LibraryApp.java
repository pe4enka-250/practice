import org.w3c.dom.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import javax.xml.xpath.*;
import java.awt.*;
import java.io.File;

public class LibraryApp extends JFrame {

    private static final String XML_FILE = "library.xml";
    private static final String XSD_FILE = "library.xsd";

    private Document document;
    private JTable table;
    private DefaultTableModel tableModel;

    public LibraryApp() {
        super("Библиотека (XML + XSD + DOM + XPath)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        initMenu();
        initTable();

        if (validateAndLoadXML()) {
            loadAllBooksToTable();
        }
    }

    private void initMenu() {
        JMenuBar menuBar = new JMenuBar();
        JMenu operationsMenu = new JMenu("Операции");

        JMenuItem showAllItem = new JMenuItem("Показать все книги");
        JMenuItem addBookItem = new JMenuItem("Добавить новую книгу");
        JMenuItem searchItem = new JMenuItem("Поиск книги (автор / год / категория)");
        JMenuItem repriceItem = new JMenuItem("Переоценка книги (изменить цену)");
        JMenuItem issueItem = new JMenuItem("Выдать книгу читателю");

        showAllItem.addActionListener(e -> loadAllBooksToTable());
        addBookItem.addActionListener(e -> showAddBookDialog());
        searchItem.addActionListener(e -> showSearchDialog());
        repriceItem.addActionListener(e -> repriceSelectedBook());
        issueItem.addActionListener(e -> issueSelectedBook());

        operationsMenu.add(showAllItem);
        operationsMenu.add(addBookItem);
        operationsMenu.add(searchItem);
        operationsMenu.addSeparator();
        operationsMenu.add(repriceItem);
        operationsMenu.add(issueItem);

        menuBar.add(operationsMenu);
        setJMenuBar(menuBar);

        JPanel toolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAll = new JButton("Все книги");
        JButton btnAdd = new JButton("Добавить книгу");
        JButton btnSearch = new JButton("Поиск");
        JButton btnReprice = new JButton("Изменить цену");
        JButton btnIssue = new JButton("Выдать книгу");

        btnAll.addActionListener(e -> loadAllBooksToTable());
        btnAdd.addActionListener(e -> showAddBookDialog());
        btnSearch.addActionListener(e -> showSearchDialog());
        btnReprice.addActionListener(e -> repriceSelectedBook());
        btnIssue.addActionListener(e -> issueSelectedBook());

        toolPanel.add(btnAll);
        toolPanel.add(btnAdd);
        toolPanel.add(btnSearch);
        toolPanel.add(btnReprice);
        toolPanel.add(btnIssue);

        add(toolPanel, BorderLayout.NORTH);
    }

    private void initTable() {
        String[] columns = {"ID", "Название", "Автор", "Год", "Цена", "Категория", "Всего экз.", "В наличии"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(240);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private boolean validateAndLoadXML() {
        try {
            File xmlFile = new File(XML_FILE);
            File xsdFile = new File(XSD_FILE);

            SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Schema schema = schemaFactory.newSchema(xsdFile);
            Validator validator = schema.newValidator();
            validator.validate(new javax.xml.transform.stream.StreamSource(xmlFile));

            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            dbFactory.setNamespaceAware(true);
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            document = dBuilder.parse(xmlFile);
            document.getDocumentElement().normalize();

            JOptionPane.showMessageDialog(this,
                    "XML-документ успешно прошел проверку по XSD-схеме!",
                    "Валидация пройдена", JOptionPane.INFORMATION_MESSAGE);
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка валидации или загрузки XML:\n" + e.getMessage(),
                    "Ошибка XSD/XML", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void loadAllBooksToTable() {
        if (document == null) return;
        NodeList bookNodes = document.getElementsByTagName("book");
        fillTableFromNodeList(bookNodes);
    }

    private void fillTableFromNodeList(NodeList nodeList) {
        tableModel.setRowCount(0);
        for (int i = 0; i < nodeList.getLength(); i++) {
            Node node = nodeList.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element book = (Element) node;
                String id = book.getAttribute("id");
                String total = book.getAttribute("total");
                String available = book.getAttribute("available");
                String title = getTagValue("title", book);
                String author = getTagValue("author", book);
                String year = getTagValue("year", book);
                String price = getTagValue("price", book);
                String category = getTagValue("category", book);

                tableModel.addRow(new Object[]{id, title, author, year, price, category, total, available});
            }
        }
    }

    private String getTagValue(String tag, Element element) {
        NodeList list = element.getElementsByTagName(tag);
        if (list.getLength() > 0 && list.item(0).getFirstChild() != null) {
            return list.item(0).getTextContent().trim();
        }
        return "";
    }

    private void showAddBookDialog() {
        if (document == null) return;

        JTextField titleField = new JTextField();
        JTextField authorField = new JTextField();
        JTextField yearField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField categoryField = new JTextField();
        JTextField totalField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("Название:"));
        panel.add(titleField);
        panel.add(new JLabel("Автор:"));
        panel.add(authorField);
        panel.add(new JLabel("Год издания:"));
        panel.add(yearField);
        panel.add(new JLabel("Цена:"));
        panel.add(priceField);
        panel.add(new JLabel("Категория:"));
        panel.add(categoryField);
        panel.add(new JLabel("Количество экземпляров:"));
        panel.add(totalField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Добавление новой книги",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String title = titleField.getText().trim();
                String author = authorField.getText().trim();
                int year = Integer.parseInt(yearField.getText().trim());
                double price = Double.parseDouble(priceField.getText().trim().replace(",", "."));
                String category = categoryField.getText().trim();
                int total = Integer.parseInt(totalField.getText().trim());

                if (title.isEmpty() || author.isEmpty() || category.isEmpty() || year <= 0 || price < 0 || total < 0) {
                    throw new IllegalArgumentException("Некорректные данные в полях.");
                }

                int nextId = getMaxId() + 1;

                Element newBook = document.createElement("book");
                newBook.setAttribute("id", String.valueOf(nextId));
                newBook.setAttribute("total", String.valueOf(total));
                newBook.setAttribute("available", String.valueOf(total));

                appendChildElement(newBook, "title", title);
                appendChildElement(newBook, "author", author);
                appendChildElement(newBook, "year", String.valueOf(year));
                appendChildElement(newBook, "price", String.format(java.util.Locale.US, "%.2f", price));
                appendChildElement(newBook, "category", category);

                document.getDocumentElement().appendChild(newBook);
                saveXML();
                loadAllBooksToTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Ошибка ввода: " + ex.getMessage(),
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void appendChildElement(Element parent, String tagName, String text) {
        Element el = document.createElement(tagName);
        el.setTextContent(text);
        parent.appendChild(el);
    }

    private int getMaxId() {
        int maxId = 0;
        NodeList books = document.getElementsByTagName("book");
        for (int i = 0; i < books.getLength(); i++) {
            Element book = (Element) books.item(i);
            int id = Integer.parseInt(book.getAttribute("id"));
            if (id > maxId) maxId = id;
        }
        return maxId;
    }

