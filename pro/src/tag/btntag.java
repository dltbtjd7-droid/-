package tag;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class btntag extends JFrame {
    private JTextField tagInputField;
    private JPanel tagButtonPanel;

    // 태그 이름 → JButton
    private Map<String, JButton> tagButtons = new LinkedHashMap<>();

    public btntag() {
        setTitle("태그 버튼 생성기 (색 선택)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 입력 패널
        JPanel inputPanel = new JPanel(new BorderLayout());
        tagInputField = new JTextField();
        JButton addTagButton = new JButton("태그 추가");

        inputPanel.add(new JLabel("태그 입력: "), BorderLayout.WEST);
        inputPanel.add(tagInputField, BorderLayout.CENTER);
        inputPanel.add(addTagButton, BorderLayout.EAST);

        // 태그 버튼 패널
        tagButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tagButtonPanel.setBorder(BorderFactory.createTitledBorder("태그 목록"));

        JScrollPane scrollPane = new JScrollPane(tagButtonPanel);
        scrollPane.setPreferredSize(new Dimension(480, 300));

        // 태그 추가 이벤트
        addTagButton.addActionListener(e -> {
            String tag = tagInputField.getText().trim();

            if (tag.isEmpty()) {
                JOptionPane.showMessageDialog(this, "태그를 입력하세요.");
                return;
            }

            if (tagButtons.containsKey(tag)) {
                JOptionPane.showMessageDialog(this, "이미 존재하는 태그입니다.", "중복 태그", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // 사용자에게 색상 선택 다이얼로그 보여주기
            java.awt.Color selectedColor = JColorChooser.showDialog(this, "태그 색상 선택", Color.LIGHT_GRAY);
            if (selectedColor == null) {
                // 사용자가 취소한 경우
                return;
            }

            // 버튼 생성 및 추가
            JButton tagButton = createTagButton(tag, selectedColor);
            tagButtons.put(tag, tagButton);
            tagButtonPanel.add(tagButton);
            tagButtonPanel.revalidate();
            tagButtonPanel.repaint();

            tagInputField.setText("");
        });

        // 레이아웃 설정
        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JButton createTagButton(String tag, Color selectedColor) {
		// TODO Auto-generated method stub
		return null;
	}

	// 태그 버튼 생성
    private JButton createTagButton(String tag, java.awt.Color bgColor) {
        JButton button = new JButton("#" + tag);
        button.setFocusPainted(false);
        button.setForeground(Color.DARK_GRAY);
        button.setBackground(bgColor);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));

        // 삭제 기능 추가
        button.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(
                this,
                "이 태그를 삭제하시겠습니까?",
                "태그 삭제",
                JOptionPane.YES_NO_OPTION
            );

            if (result == JOptionPane.YES_OPTION) {
                tagButtons.remove(tag);
                tagButtonPanel.remove(button);
                tagButtonPanel.revalidate();
                tagButtonPanel.repaint();
            }
        });

        return button;
    }
    
    private void addDefaultTags() {
        addTag("Java", new Color(255, 179, 71));       // 주황
        addTag("Spring", new Color(193, 225, 193));     // 연녹
        addTag("Backend", new Color(173, 216, 230));    // 하늘
        addTag("MySQL", new Color(255, 255, 204));      // 연노랑
        addTag("RESTAPI", new Color(255, 204, 204));    // 연핑크
    }


    // 태그 추가 로직 재사용
    private void addTag(String tag, Color color) {
        if (!tagButtons.containsKey(tag)) {
            JButton button = createTagButton(tag, color);
            tagButtons.put(tag, button);
            tagButtonPanel.add(button);
        }
    }

	public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            btntag app = new btntag();
            app.setVisible(true);
        });
    }
}
