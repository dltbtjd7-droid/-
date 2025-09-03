package testr;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class ektl extends JFrame {
    private JTextField tagInputField;
    private JPanel tagButtonPanel;

    // 태그 정보 저장 클래스
    static class TagInfo {
        String name;
        Color color;
        String remark;

        TagInfo(String name, Color color, String remark) {
            this.name = name;
            this.color = color;
            this.remark = remark;
        }
    }

    private Map<String, JButton> tagButtons = new LinkedHashMap<>();
    private Map<String, TagInfo> tagInfos = new LinkedHashMap<>();

    public ektl() {
        setTitle("태그 버튼 생성기 (색상 및 설명 포함)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 입력 패널
        JPanel inputPanel = new JPanel(new BorderLayout());
        tagInputField = new JTextField();
        JButton addTagButton = new JButton("태그 추가");

        inputPanel.add(new JLabel("태그 입력: "), BorderLayout.WEST);
        inputPanel.add(tagInputField, BorderLayout.CENTER);
        inputPanel.add(addTagButton, BorderLayout.EAST);

        // 태그 패널
        tagButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tagButtonPanel.setBorder(BorderFactory.createTitledBorder("태그 목록"));
        JScrollPane scrollPane = new JScrollPane(tagButtonPanel);
        scrollPane.setPreferredSize(new Dimension(580, 400));

        // 태그 추가 버튼 이벤트
        addTagButton.addActionListener(e -> addNewTagDialog());

        // 기본 태그 추가
        addDefaultTags();

        // 배치 구성
        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void addNewTagDialog() {
        String tag = tagInputField.getText().trim();

        if (tag.isEmpty()) {
            JOptionPane.showMessageDialog(this, "태그를 입력하세요.");
            return;
        }

        if (tagButtons.containsKey(tag)) {
            JOptionPane.showMessageDialog(this, "이미 존재하는 태그입니다.");
            return;
        }

        // 색상 선택
        Color selectedColor = JColorChooser.showDialog(this, "태그 색상 선택", Color.LIGHT_GRAY);
        if (selectedColor == null) return;

        // 설명 입력
        String remark = JOptionPane.showInputDialog(this, "태그 설명을 입력하세요:", "");
        if (remark == null) remark = "";

        addTag(tag, selectedColor, remark);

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
        button.setToolTipText(tagInfo.remark);  // 설명 툴팁

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // 좌클릭 (수정)
                if (SwingUtilities.isLeftMouseButton(e)) {
                    editTagDialog(tagInfo);
                }
                // 우클릭 (삭제)
                else if (SwingUtilities.isRightMouseButton(e)) {
                    int confirm = JOptionPane.showConfirmDialog(
                            ektl.this,
                            "이 태그를 삭제하시겠습니까?",
                            "태그 삭제",
                            JOptionPane.YES_NO_OPTION
                    );

                    if (confirm == JOptionPane.YES_OPTION) {
                        tagButtons.remove(tagInfo.name);
                        tagInfos.remove(tagInfo.name);
                        tagButtonPanel.remove(button);
                        tagButtonPanel.revalidate();
                        tagButtonPanel.repaint();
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
        JTextField remarkField = new JTextField(oldTagInfo.remark);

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

        final Color[] selectedColor = {oldTagInfo.color};
        colorButton.addActionListener(e -> {
            Color chosen = JColorChooser.showDialog(ektl.this, "색상 선택", selectedColor[0]);
            if (chosen != null) {
                selectedColor[0] = chosen;
                colorPreview.setBackground(chosen);
            }
        });

        int result = JOptionPane.showConfirmDialog(this, panel, "태그 수정", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String newName = nameField.getText().trim();
            String newRemark = remarkField.getText().trim();

            if (newName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "태그명은 빈 칸일 수 없습니다.");
                return;
            }
            if (!newName.equals(oldTagInfo.name) && tagButtons.containsKey(newName)) {
                JOptionPane.showMessageDialog(this, "이미 존재하는 태그입니다.");
                return;
            }

            // 기존 태그 제거
            JButton oldButton = tagButtons.get(oldTagInfo.name);
            tagButtonPanel.remove(oldButton);
            tagButtons.remove(oldTagInfo.name);
            tagInfos.remove(oldTagInfo.name);

            // 새 태그 정보로 저장 및 버튼 생성
            TagInfo newTagInfo = new TagInfo(newName, selectedColor[0], newRemark);
            tagInfos.put(newName, newTagInfo);
            JButton newButton = createTagButton(newTagInfo);
            tagButtons.put(newName, newButton);
            tagButtonPanel.add(newButton);
            tagButtonPanel.revalidate();
            tagButtonPanel.repaint();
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

    private void addTag(String tag, Color color, String remark) {
        if (!tagButtons.containsKey(tag)) {
            TagInfo info = new TagInfo(tag, color, remark);
            tagInfos.put(tag, info);
            JButton button = createTagButton(info);
            tagButtons.put(tag, button);
            tagButtonPanel.add(button);
            tagButtonPanel.revalidate();
            tagButtonPanel.repaint();
        }
    }

    private void addDefaultTags() {
        addTag("Java", new Color(255, 179, 71), "자바 프로그래밍 언어");
        addTag("Spring", new Color(193, 225, 193), "스프링 프레임워크");
        addTag("Backend", new Color(173, 216, 230), "백엔드 개발");
        addTag("MySQL", new Color(255, 255, 204), "MySQL 데이터베이스");
        addTag("RESTAPI", new Color(255, 204, 204), "RESTful API");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ektl app = new ektl();
            app.setVisible(true);
        });
    }
}
