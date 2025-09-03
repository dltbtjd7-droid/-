package testr;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.util.Map;

import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import tag.last.TagInfo;

public class seconddd extends JFrame {

    public seconddd(Map<String, Map<String, TagInfo>> categorizedTagInfos) {
        setTitle("태그 결과");
        setSize(400, 400);
        setLocationRelativeTo(null);

        JTextArea resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setFont(new Font("SansSerif", Font.PLAIN, 14));

        StringBuilder sb = new StringBuilder();
        for (String category : categorizedTagInfos.keySet()) {
            sb.append(category).append(":\n");
            Map<String, TagInfo> tagMap = categorizedTagInfos.get(category);
            for (TagInfo tag : tagMap.values()) {
            	//컬러 코드
                String hexColor = String.format("#%06X", (tag.color.getRGB() & 0xFFFFFF));
                sb.append("- ").append(tag.name)
                  .append(" (색상: ").append(hexColor)
                  .append(") 설명: ").append(tag.remark).append("\n");
            }
            sb.append("\n");
        }
        resultArea.setText(sb.toString());

        JScrollPane scrollPane = new JScrollPane(resultArea);
        add(scrollPane, BorderLayout.CENTER);
    }
}
