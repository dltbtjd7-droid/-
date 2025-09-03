package testr;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;
import javax.swing.*;

import tag.last.TagInfo;

public class firs extends JFrame {

    private JPanel categoryPanelA; // 카테고리 S
    private JPanel categoryPanelB; // 카테고리 O
    private JTextArea descriptionArea;

    private Map<String, Map<String, TagInfo>> categorizedTagInfos = new LinkedHashMap<>();
    private Map<String, Map<String, JButton>> categorizedTagButtons = new LinkedHashMap<>();

    public firs() {
        setTitle("태그 관리");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(550, 550);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addTagButton = new JButton("태그 추가");
        JButton showResultButton = new JButton("결과 보기");

        inputPanel.add(addTagButton);
        inputPanel.add(showResultButton);
        showResultButton.addActionListener(e -> showResultWindow());

        categorizedTagInfos.put("카테고리 S", new LinkedHashMap<>());
        categorizedTagInfos.put("카테고리 O", new LinkedHashMap<>());
        categorizedTagButtons.put("카테고리 S", new LinkedHashMap<>());
        categorizedTagButtons.put("카테고리 O", new LinkedHashMap<>());

        categoryPanelA = new JPanel(new FlowLayout(FlowLayout.LEFT));
        categoryPanelA.setBorder(BorderFactory.createTitledBorder("카테고리 S"));
        JScrollPane scrollPaneA = new JScrollPane(categoryPanelA);
        scrollPaneA.setPreferredSize(new Dimension(260, 350));

        categoryPanelB = new JPanel(new FlowLayout(FlowLayout.LEFT));
        categoryPanelB.setBorder(BorderFactory.createTitledBorder("카테고리 O"));
        JScrollPane scrollPaneB = new JScrollPane(categoryPanelB);
        scrollPaneB.setPreferredSize(new Dimension(260, 350));

        JPanel categoriesPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        categoriesPanel.add(scrollPaneA);
        categoriesPanel.add(scrollPaneB);

        descriptionArea = new JTextArea();
        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(BorderFactory.createTitledBorder("태그 설명"));
        descriptionArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        descriptionArea.setBackground(new Color(245, 245, 245));
        JScrollPane descScrollPane = new JScrollPane(descriptionArea);
        descScrollPane.setPreferredSize(new Dimension(550, 150));

        add(inputPanel, BorderLayout.NORTH);
        add(categoriesPanel, BorderLayout.CENTER);
        add(descScrollPane, BorderLayout.SOUTH);

        addTagButton.addActionListener(e -> addNewTagDialog());

        addDefaultTags();
    }

    private void addDefaultTags() {
        addTag("카테고리 S", "이놈", new Color(255, 179, 71), "ㅇㅇ", 1);
        addTag("카테고리 S", "저놈", new Color(193, 225, 193), "ㅈㅈ", 2);
        addTag("카테고리 O", "그놈", new Color(173, 216, 230), "ㄱㄱ", 3);
        addTag("카테고리 O", "좋은놈", new Color(255, 255, 204), "ㄴㄴ", 1);
        addTag("카테고리 O", "나쁜놈", new Color(255, 204, 204), "ㅎㅎ", 2);
    }

    private void addNewTagDialog() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        JTextField tagField = new JTextField();
        JTextField priorityField = new JTextField("0");
        String[] categories = { "카테고리 S", "카테고리 O" };
        JComboBox<String> categoryCombo = new JComboBox<>(categories);

        panel.add(new JLabel("태그명:"));
        panel.add(tagField);
        panel.add(new JLabel("카테고리:"));
        panel.add(categoryCombo);
        panel.add(new JLabel("우선순위 (숫자):"));
        panel.add(priorityField);

        int result = JOptionPane.showConfirmDialog(this, panel, "새 태그 추가", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        String tag = tagField.getText().trim();
        if (tag.isEmpty()) {
            JOptionPane.showMessageDialog(this, "태그명을 입력하세요.");
            return;
        }

        int priority;
        try {
            priority = Integer.parseInt(priorityField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "우선순위는 숫자로 입력하세요.");
            return;
        }

        String category = (String) categoryCombo.getSelectedItem();
        if (categorizedTagButtons.get(category).containsKey(tag)) {
            JOptionPane.showMessageDialog(this, "해당 카테고리에 이미 존재하는 태그입니다.");
            return;
        }

        Color selectedColor = JColorChooser.showDialog(this, "태그 색상 선택", Color.LIGHT_GRAY);
        if (selectedColor == null) return;

        String remark = JOptionPane.showInputDialog(this, "태그 설명을 입력하세요:", "");
        if (remark == null) remark = "";

        addTag(category, tag, selectedColor, remark, priority);
    }

    private void addTag(String category, String tag, Color color, String remark, int priority) {
        if (!categorizedTagButtons.get(category).containsKey(tag)) {
            TagInfo info = new TagInfo(tag, color, remark, priority);
            categorizedTagInfos.get(category).put(tag, info);
            JButton button = createTagButton(info, category);
            categorizedTagButtons.get(category).put(tag, button);
            refreshCategoryPanel(category);
        }
    }

    private JButton createTagButton(TagInfo tagInfo, String category) {
        JButton button = new JButton(tagInfo.name);
        button.setFocusPainted(false);
        button.setForeground(Color.DARK_GRAY);
        button.setBackground(tagInfo.color);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        button.setPreferredSize(calculateButtonSize(tagInfo.name));
        button.setToolTipText(tagInfo.remark);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    descriptionArea.setText(tagInfo.remark);
                    editTagDialog(category, tagInfo);
                } else if (SwingUtilities.isRightMouseButton(e)) {
                    int confirm = JOptionPane.showConfirmDialog(firs2.this, "이 태그를 삭제하시겠습니까?", "태그 삭제",
                            JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        categorizedTagButtons.get(category).remove(tagInfo.name);
                        categorizedTagInfos.get(category).remove(tagInfo.name);
                        refreshCategoryPanel(category);
                        descriptionArea.setText("");
                    }
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                descriptionArea.setText(tagInfo.remark);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                descriptionArea.setText("");
            }
        });

        return button;
    }

    private void refreshCategoryPanel(String category) {
        JPanel panel = "카테고리 S".equals(category) ? categoryPanelA : categoryPanelB;
        panel.removeAll();

        Map<String, TagInfo> tagInfos = categorizedTagInfos.get(category);
        Map<String, JButton> buttons = categorizedTagButtons.get(category);

        tagInfos.entrySet().stream()
            .sorted((e1, e2) -> Integer.compare(e1.getValue().priority, e2.getValue().priority))
            .forEach(entry -> panel.add(buttons.get(entry.getKey())));

        panel.revalidate();
        panel.repaint();
    }

    private void editTagDialog(String category, TagInfo oldTagInfo) {
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        JTextField nameField = new JTextField(oldTagInfo.name);
        JButton colorButton = new JButton("색상 선택");
        JLabel colorPreview = new JLabel("    ");
        colorPreview.setOpaque(true);
        colorPreview.setBackground(oldTagInfo.color);
        JTextField remarkField = new JTextField(oldTagInfo.remark);
        JTextField priorityField = new JTextField(String.valueOf(oldTagInfo.priority));

        panel.add(new JLabel("태그명:"));
        panel.add(nameField);
        panel.add(new JLabel("색상:"));
        JPanel colorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        colorPanel.add(colorButton);
        colorPanel.add(Box.createHorizontalStrut(10));
        colorPanel.add(colorPreview);
        panel.add(colorPanel);
        panel.add(new JLabel("설명:"));
        panel.add(remarkField);
        panel.add(new JLabel("우선순위:"));
        panel.add(priorityField);

        final Color[] selectedColor = { oldTagInfo.color };
        colorButton.addActionListener(e -> {
            Color chosen = JColorChooser.showDialog(firs2.this, "색상 선택", selectedColor[0]);
            if (chosen != null) {
                selectedColor[0] = chosen;
                colorPreview.setBackground(chosen);
            }
        });

        int result = JOptionPane.showConfirmDialog(this, panel, "태그 수정", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String newName = nameField.getText().trim();
            String newRemark = remarkField.getText().trim();
            int priority;

            try {
                priority = Integer.parseInt(priorityField.getText().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "우선순위는 숫자여야 합니다.");
                return;
            }

            if (newName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "태그명은 빈 칸일 수 없습니다.");
                return;
            }

            if (!newName.equals(oldTagInfo.name) && categorizedTagButtons.get(category).containsKey(newName)) {
                JOptionPane.showMessageDialog(this, "이미 존재하는 태그입니다.");
                return;
            }

            // 기존 태그 제거
            categorizedTagButtons.get(category).remove(oldTagInfo.name);
            categorizedTagInfos.get(category).remove(oldTagInfo.name);

            // 새 태그 추가
            TagInfo newTagInfo = new TagInfo(newName, selectedColor[0], newRemark, priority);
            categorizedTagInfos.get(category).put(newName, newTagInfo);
            JButton newButton = createTagButton(newTagInfo, category);
            categorizedTagButtons.get(category).put(newName, newButton);

            refreshCategoryPanel(category);
            descriptionArea.setText(newRemark);
        }
    }

    private Dimension calculateButtonSize(String tag) {
        int fontSize = 14;
        Font font = new Font("SansSerif", Font.PLAIN, fontSize);
        FontMetrics metrics = getFontMetrics(font);
        int width = metrics.stringWidth(tag) + 20;
        int height = metrics.getHeight() + 10;
        return new Dimension(width, height);
    }

    private void showResultWindow() {
        seconddd resultWindow = new seconddd(categorizedTagInfos);
        resultWindow.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new firs2().setVisible(true));
    }
}
