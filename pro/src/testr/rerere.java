package testr;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class rerere extends JFrame {
    private JTextField tagInputField;
    private JPanel tagButtonPanel;
    private JSlider fontSizeSlider;

    private Map<String, JButton> tagButtons = new LinkedHashMap<>();

    public rerere() {
        setTitle("태그 버튼 생성기 (크기 조절 가능)");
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
        scrollPane.setPreferredSize(new Dimension(580, 300));

        // 폰트 크기 슬라이더
        fontSizeSlider = new JSlider(JSlider.HORIZONTAL, 10, 30, 14); // min, max, default
        fontSizeSlider.setMajorTickSpacing(5);
        fontSizeSlider.setMinorTickSpacing(1);
        fontSizeSlider.setPaintTicks(true);
        fontSizeSlider.setPaintLabels(true);
        fontSizeSlider.setBorder(BorderFactory.createTitledBorder("태그 글자 크기 조절"));

        fontSizeSlider.addChangeListener(e -> updateAllTagSizes());

        // 태그 추가 버튼 이벤트
        addTagButton.addActionListener(e -> {
            String tag = tagInputField.getText().trim();

            if (tag.isEmpty()) {
                JOptionPane.showMessageDialog(this, "태그를 입력하세요.");
                return;
            }

            if (tagButtons.containsKey(tag)) {
                JOptionPane.showMessageDialog(this, "이미 존재하는 태그입니다.");
                return;
            }

            Color selectedColor = JColorChooser.showDialog(this, "태그 색상 선택", Color.LIGHT_GRAY);
            if (selectedColor == null) return;

            JButton tagButton = createTagButton(tag, selectedColor);
            tagButtons.put(tag, tagButton);
            tagButtonPanel.add(tagButton);
            tagButtonPanel.revalidate();
            tagButtonPanel.repaint();
            tagInputField.setText("");
        });

        // 기본 태그 추가
        addDefaultTags();

        // 배치 구성
        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(fontSizeSlider, BorderLayout.SOUTH);
    }

    private JButton createTagButton(String tag, Color bgColor) {
        JButton button = new JButton("#" + tag);
        button.setFocusPainted(false);
        button.setForeground(Color.DARK_GRAY);
        button.setBackground(bgColor);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        // 현재 폰트 크기로 설정
        int fontSize = fontSizeSlider.getValue();
        button.setFont(new Font("SansSerif", Font.PLAIN, fontSize));
        button.setPreferredSize(calculateButtonSize(tag, fontSize));

        button.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "이 태그를 삭제하시겠습니까?",
                "태그 삭제",
                JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                tagButtons.remove(tag);
                tagButtonPanel.remove(button);
                tagButtonPanel.revalidate();
                tagButtonPanel.repaint();
            }
        });

        return button;
    }

    // 태그 크기 일괄 적용
    private void updateAllTagSizes() {
        int fontSize = fontSizeSlider.getValue();
        for (Map.Entry<String, JButton> entry : tagButtons.entrySet()) {
            JButton btn = entry.getValue();
            btn.setFont(new Font("SansSerif", Font.PLAIN, fontSize));
            btn.setPreferredSize(calculateButtonSize(entry.getKey(), fontSize));
        }
        tagButtonPanel.revalidate();
        tagButtonPanel.repaint();
    }

    // 버튼 크기 계산 (글자 수에 따라 약간 여유 공간 포함)
    private Dimension calculateButtonSize(String tag, int fontSize) {
        int width = Math.max(70, tag.length() * fontSize + 20);
        int height = fontSize + 14;
        return new Dimension(width, height);
    }

    // 기본 태그 추가
    private void addDefaultTags() {
        addTag("Java", new Color(255, 179, 71));
        addTag("Spring", new Color(193, 225, 193));
        addTag("Backend", new Color(173, 216, 230));
        addTag("MySQL", new Color(255, 255, 204));
        addTag("RESTAPI", new Color(255, 204, 204));
    }

    private void addTag(String tag, Color color) {
        if (!tagButtons.containsKey(tag)) {
            JButton button = createTagButton(tag, color);
            tagButtons.put(tag, button);
            tagButtonPanel.add(button);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            rerere app = new rerere();
            app.setVisible(true);
        });
    }
}

