package tag;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedHashSet;
import java.util.Set;

public class TagAppenderSwing extends JFrame {
    private Set<String> tags = new LinkedHashSet<>();

    private JTextField tagInputField;
    private JTextArea tagDisplayArea;
    private JTextArea contentInputArea;
    private JTextArea resultDisplayArea;

    public TagAppenderSwing() {
        setTitle("태그 추가하기");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 상단 패널 (태그 입력)
        JPanel topPanel = new JPanel(new BorderLayout());
        tagInputField = new JTextField();
        JButton addTagButton = new JButton("태그 추가");

        topPanel.add(new JLabel("태그 입력: "), BorderLayout.WEST);
        topPanel.add(tagInputField, BorderLayout.CENTER);
        topPanel.add(addTagButton, BorderLayout.EAST);

        // 태그 목록 출력
        tagDisplayArea = new JTextArea(5, 30);
        tagDisplayArea.setEditable(false);
        JScrollPane tagScrollPane = new JScrollPane(tagDisplayArea);
        tagScrollPane.setBorder(BorderFactory.createTitledBorder("현재 태그 목록"));

        // 본문 입력
        contentInputArea = new JTextArea(5, 30);
        JScrollPane contentScrollPane = new JScrollPane(contentInputArea);
        contentScrollPane.setBorder(BorderFactory.createTitledBorder("본문 입력"));

        // 결과 출력
        resultDisplayArea = new JTextArea(5, 30);
        resultDisplayArea.setEditable(false);
        JScrollPane resultScrollPane = new JScrollPane(resultDisplayArea);
        resultScrollPane.setBorder(BorderFactory.createTitledBorder("결과"));

        JButton generateButton = new JButton("결과 생성");

        // 이벤트: 태그 추가 버튼
        addTagButton.addActionListener(e -> {
            String tag = tagInputField.getText().trim();
            if (!tag.isEmpty()) {
                if (tags.contains(tag)) {
                    JOptionPane.showMessageDialog(this, "이미 존재하는 태그입니다.", "중복 태그", JOptionPane.WARNING_MESSAGE);
                } else {
                    tags.add(tag);
                    updateTagDisplay();
                    tagInputField.setText("");
                }
            }
        });

        // 이벤트: 결과 생성 버튼
        generateButton.addActionListener(e -> {
            String content = contentInputArea.getText().trim();
            if (content.isEmpty()) {
                JOptionPane.showMessageDialog(this, "본문을 입력하세요.", "입력 오류", JOptionPane.ERROR_MESSAGE);
                return;
            }

            StringBuilder result = new StringBuilder(content);
            for (String tag : tags) {
                result.append(" #").append(tag);
            }

            resultDisplayArea.setText(result.toString());
        });

        // 중앙 패널
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.add(tagScrollPane);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(contentScrollPane);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(generateButton);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(resultScrollPane);

        // 메인 프레임에 추가
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    private void updateTagDisplay() {
        StringBuilder builder = new StringBuilder();
        for (String tag : tags) {
            builder.append("#").append(tag).append(" ");
        }
        tagDisplayArea.setText(builder.toString().trim());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TagAppenderSwing app = new TagAppenderSwing();
            app.setVisible(true);
        });
    }
}
