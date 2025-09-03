package testr;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class qweqd extends JFrame {
    private JTextField tagInputField;
    private JPanel category1Panel;
    private JPanel category2Panel;

    static class TagInfo {
        String name;
        Color color;
        String category;

        TagInfo(String name, Color color, String category) {
            this.name = name;
            this.color = color;
            this.category = category;
        }
    }

    private Map<String, JButton> category1Buttons = new LinkedHashMap<>();
    private Map<String, TagInfo> category1Infos = new LinkedHashMap<>();

    private Map<String, JButton> category2Buttons = new LinkedHashMap<>();
    private Map<String, TagInfo> category2Infos = new LinkedHashMap<>();

    public qweqd() {
        setTitle("태그 버튼 생성기 (2 카테고리)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 입력 패널
        JPanel inputPanel = new JPanel(new BorderLayout());
        tagInputField = new JTextField();
        JButton addTagButton = new JButton("태그 추가");

        inputPanel.add(new JLabel("태그 입력: "), BorderLayout.WEST);
        inputPanel.add(tagInputField, BorderLayout.CENTER);
        inputPanel.add(addTagButton, BorderLayout.EAST);

        // 카테고리 1 패널
        category1Panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        category1Panel.setBorder(BorderFactory.createTitledBorder("카테고리 1"));
        JScrollPane scrollPane1 = new JScrollPane(category1Panel);
        scrollPane1.setPreferredSize(new Dimension(340, 400));

        // 카테고리 2 패널
        category2Panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        category2Panel.setBorder(BorderFactory.createTitledBorder("카테고리 2"));
        JScrollPane scrollPane2 = new JScrollPane(category2Panel);
        scrollPane2.setPreferredSize(new Dimension(340, 400));

        // 중앙에 두 카테고리 패널 배치
        JPanel centerPanel = new JPanel(new GridLayout(1, 2));
        centerPanel.add(scrollPane1);
        centerPanel.add(scrollPane2);

        addTagButton.addActionListener(e -> addNewTagDialog());

        addDefaultTags();

        add(inputPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    private void addNewTagDialog() {
        String tag = tagInputField.getText().trim();

        if (tag.isEmpty()) {
            JOptionPane.showMessageDialog(this, "태그를 입력하세요.");
            return;
        }

        // 카테고리 선택 라디오 버튼
        JPanel panel = new JPanel(new GridLayout(3, 1));
        panel.add(new JLabel("태그 이름: " + tag));

        JRadioButton cat1Radio = new JRadioButton("카테고리 1");
        JRadioButton cat2Radio = new JRadioButton("카테고리 2");
        cat1Radio.setSelected(true);

        ButtonGroup group = new ButtonGroup();
        group.add(cat1Radio);
        group.add(cat2Radio);

        JPanel radioPanel = new JPanel();
        radioPanel.add(cat1Radio);
        radioPanel.add(cat2Radio);

        panel.add(new JLabel("카테고리 선택:"));
        panel.add(radioPanel);

        int result = JOptionPane.showConfirmDialog(this, panel, "카테고리 선택", JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) return;

        String selectedCategory = cat1Radio.isSelected() ? "Category1" : "Category2";

        Color selectedColor = JColorChooser.showDialog(this, "태그 색상 선택", Color.LIGHT_GRAY);
        if (selectedColor == null) return;

        addTag(tag, selectedColor, selectedCategory);

        tagInputField.setText("");
    }

    private JButton createTagButton(TagInfo tagInfo) {
        JButton button = new JButton("#" + tagInfo.name);
        button.setFocusPainted(false);
        button.setForeground(Color.DARK_GRAY);
        button.setBackground(tagInfo.color);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        button.setPreferredSize(calculateButtonSize(tagInfo.name));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // 좌클릭: 수정
                if (SwingUtilities.isLeftMouseButton(e)) {
                    editTagDialog(tagInfo);
                }
                // 우클릭: 삭제
                else if (SwingUtilities.isRightMouseButton(e)) {
                    int confirm = JOptionPane.showConfirmDialog(
                            qweqd.this,
                            "이 태그를 삭제하시겠습니까?",
                            "태그 삭제",
                            JOptionPane.YES_NO_OPTION
                    );

                    if (confirm == JOptionPane.YES_OPTION) {
                        removeTag(tagInfo);
                    }
                }
            }
        });

        return button;
    }

    private void editTagDialog(TagInfo oldTagInfo) {
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));

        JTextField nameField = new JTextField(oldTagInfo.name);
        JButton colorButton = new JButton("색상 선택");
        JLabel colorPreview = new JLabel("    ");
        colorPreview.setOpaque(true);
        colorPreview.setBackground(oldTagInfo.color);

        JRadioButton cat1Radio = new JRadioButton("카테고리 1");
        JRadioButton cat2Radio = new JRadioButton("카테고리 2");
        if ("Category1".equals(oldTagInfo.category)) {
            cat1Radio.setSelected(true);
        } else {
            cat2Radio.setSelected(true);
        }
        ButtonGroup group = new ButtonGroup();
        group.add(cat1Radio);
        group.add(cat2Radio);

        panel.add(new JLabel("태그명:"));
        panel.add(nameField);
        panel.add(new JLabel("색상:"));

        JPanel colorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        colorPanel.add(colorButton);
        colorPanel.add(Box.createHorizontalStrut(10));
        colorPanel.add(colorPreview);
        panel.add(colorPanel);

        panel.add(new JLabel("카테고리:"));
        JPanel catPanel = new JPanel();
        catPanel.add(cat1Radio);
        catPanel.add(cat2Radio);
        panel.add(catPanel);

        final Color[] selectedColor = {oldTagInfo.color};
        colorButton.addActionListener(e -> {
            Color chosen = JColorChooser.showDialog(qweqd.this, "색상 선택", selectedColor[0]);
            if (chosen != null) {
                selectedColor[0] = chosen;
                colorPreview.setBackground(chosen);
            }
        });

        int result = JOptionPane.showConfirmDialog(this, panel, "태그 수정", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String newName = nameField.getText().trim();
            String newCategory = cat1Radio.isSelected() ? "Category1" : "Category2";

            if (newName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "태그명은 빈 칸일 수 없습니다.");
                return;
            }

            // 이름 중복 검사 - 다른 카테고리에도 있으면 안됨
            if (!newName.equals(oldTagInfo.name) && (category1Buttons.containsKey(newName) || category2Buttons.containsKey(newName))) {
                JOptionPane.showMessageDialog(this, "이미 존재하는 태그입니다.");
                return;
            }

            // 기존 태그 제거
            removeTag(oldTagInfo);

            // 새 태그 생성
            addTag(newName, selectedColor[0], newCategory);
        }
    }

    private void removeTag(TagInfo tagInfo) {
        if ("Category1".equals(tagInfo.category)) {
            JButton btn = category1Buttons.remove(tagInfo.name);
            category1Infos.remove(tagInfo.name);
            if (btn != null) {
                category1Panel.remove(btn);
            }
        } else {
            JButton btn = category2Buttons.remove(tagInfo.name);
            category2Infos.remove(tagInfo.name);
            if (btn != null) {
                category2Panel.remove(btn);
            }
        }
        category1Panel.revalidate();
        category1Panel.repaint();
        category2Panel.revalidate();
        category2Panel.repaint();
    }

    private void addTag(String tag, Color color, String category) {
        if (category.equals("Category1")) {
            if (!category1Buttons.containsKey(tag)) {
                TagInfo info = new TagInfo(tag, color, category);
                category1Infos.put(tag, info);
                JButton button = createTagButton(info);
                category1Buttons.put(tag, button);
                category1Panel.add(button);
                category1Panel.revalidate();
                category1Panel.repaint();
            }
        } else {
            if (!category2Buttons.containsKey(tag)) {
                TagInfo info = new TagInfo(tag, color, category);
                category2Infos.put(tag, info);
                JButton button = createTagButton(info);
                category2Buttons.put(tag, button);
                category2Panel.add(button);
                category2Panel.revalidate();
                category2Panel.repaint();
            }
        }
    }

    private Dimension calculateButtonSize(String tag) {
        int fontSize = 14;
        Font font = new Font("SansSerif", Font.PLAIN, fontSize);
        FontMetrics metrics = getFontMetrics(font);
        int width = metrics.stringWidth("#" + tag) + 20;
        int height = metrics.getHeight() + 10;
        return new Dimension(width, height);
    }

    private void addDefaultTags() {
        addTag("Java", new Color(255, 179, 71), "Category1");
        addTag("Spring", new Color(193, 225, 193), "Category1");
        addTag("Backend", new Color(173, 216, 230), "Category2");
        addTag("MySQL", new Color(255, 255, 204), "Category2");
        addTag("RESTAPI", new Color(255, 204, 204), "Category1");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            qweqd app = new qweqd();
            app.setVisible(true);
        });
    }
}
