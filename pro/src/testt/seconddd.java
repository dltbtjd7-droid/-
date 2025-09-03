package testt;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.*;

public class seconddd extends JFrame {

    private JTextArea resultArea;
    private JTextField searchField;
    private Map<String, Map<String, testt.firs2.TagInfo>> originalData;

    public seconddd(Map<String, Map<String, testt.firs2.TagInfo>> categorizedTagInfos) {
        setTitle("태그 결과");
        setSize(500, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 데이터 보존용 복사
        this.originalData = categorizedTagInfos;

        // 검색 바 UI
        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchField = new JTextField();
        JButton searchButton = new JButton("검색");

        searchPanel.add(new JLabel("검색어: "), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        // 결과 텍스트 영역
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(resultArea);

        // 초기 전체 출력
        displayTags(originalData, "");

        // 검색 버튼 리스너
        searchButton.addActionListener(e -> {
            String keyword = searchField.getText().trim().toLowerCase();
            displayTags(originalData, keyword);
        });

        // 키보드에서 Enter 입력 시 검색
        searchField.addActionListener(e -> {
            String keyword = searchField.getText().trim().toLowerCase();
            displayTags(originalData, keyword);
        });

        // 프레임 구성
        add(searchPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void displayTags(Map<String, Map<String, testt.firs2.TagInfo>> data, String keyword) {
        StringBuilder sb = new StringBuilder();

        for (String category : data.keySet()) {
            Map<String, testt.firs2.TagInfo> tagMap = data.get(category);

            // 정렬된 태그 리스트 얻기
            List<testt.firs2.TagInfo> sortedTags = tagMap.values().stream()
                .sorted(Comparator.comparing(tag -> tag.name))
                .filter(tag -> keyword.isEmpty() ||
                        tag.name.toLowerCase().contains(keyword) ||
                        tag.remark.toLowerCase().contains(keyword))
                .collect(Collectors.toList());

            // 검색 결과가 있는 경우만 출력
            if (!sortedTags.isEmpty()) {
                sb.append("■ ").append(category).append("\n");
                for (testt.firs2.TagInfo tag : sortedTags) {
                    String hexColor = String.format("#%06X", (tag.color.getRGB() & 0xFFFFFF));
                    sb.append(" - ").append(tag.name)
                      .append(" (색상: ").append(hexColor)
                      .append(") 설명: ").append(tag.remark).append("\n");
                }
                sb.append("\n");
            }
        }

        // 결과 출력
        if (sb.length() == 0) {
            resultArea.setText("검색 결과가 없습니다.");
        } else {
            resultArea.setText(sb.toString());
        }
    }
}
