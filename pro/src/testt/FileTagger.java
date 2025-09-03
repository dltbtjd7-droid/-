package testt;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class FileTagger extends JFrame {

    private Map<String, Set<String>> fileTags = new LinkedHashMap<>();
    private Map<String, Map<String, firs2.TagInfo>> categorizedTagInfos;
    private Map<String, firs2.TagInfo> allTagsFlatMap = new LinkedHashMap<>();

    private DefaultListModel<String> fileListModel;
    private JList<String> fileList;
    private JTextArea tagArea;

    private JComboBox<String> filterTagCombo;
    private DefaultComboBoxModel<String> filterModel;

    
    public FileTagger(Map<String, Map<String, firs2.TagInfo>> categorizedTagInfos) {
        this.categorizedTagInfos = categorizedTagInfos;
        flattenTags();

        setTitle("파일 태그 관리");
        setSize(650, 450);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        initDummyFiles();
        initTopPanel();
        initMainPanel();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void flattenTags() {
        for (Map<String, firs2.TagInfo> tagMap : categorizedTagInfos.values()) {
            for (firs2.TagInfo tag : tagMap.values()) {
                allTagsFlatMap.put(tag.name, tag);
            }
        }
    }

    private void initDummyFiles() {
        String[] dummyFiles = { "파일1.txt", "파일2.jpg", "문서3.docx", "보고서4.pdf", "메모5.md" };
        for (String file : dummyFiles) {
            fileTags.put(file, new HashSet<>());
        }
    }

    private void initTopPanel() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        filterModel = new DefaultComboBoxModel<>();
        filterModel.addElement("전체 보기");
        for (String tagName : allTagsFlatMap.keySet()) {
            filterModel.addElement(tagName);
        }

        filterTagCombo = new JComboBox<>(filterModel);
        topPanel.add(new JLabel("태그 필터:"));
        topPanel.add(filterTagCombo);

        filterTagCombo.addActionListener(e -> updateFileListWithFilter());

        add(topPanel, BorderLayout.NORTH);
    }

    private void initMainPanel() {
        // 파일 목록
        fileListModel = new DefaultListModel<>();
        for (String file : fileTags.keySet()) {
            fileListModel.addElement(file);
        }

        fileList = new JList<>(fileListModel);
        fileList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane fileScroll = new JScrollPane(fileList);
        fileScroll.setBorder(BorderFactory.createTitledBorder("파일 목록"));
        fileScroll.setPreferredSize(new Dimension(200, 300));

        // 태그 영역 및 버튼
        tagArea = new JTextArea();
        tagArea.setEditable(false);
        tagArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JScrollPane tagScroll = new JScrollPane(tagArea);
        tagScroll.setBorder(BorderFactory.createTitledBorder("선택된 파일의 태그"));

        JButton addTagButton = new JButton("태그 추가");
        JButton removeTagButton = new JButton("태그 제거");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addTagButton);
        buttonPanel.add(removeTagButton);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(tagScroll, BorderLayout.CENTER);
        rightPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(fileScroll, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);

        fileList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateTagArea();
            }
        });

        // 태그 추가
        addTagButton.addActionListener(e -> addTagToSelectedFile());

        // 태그 제거
        removeTagButton.addActionListener(e -> removeTagFromSelectedFile());
    }

    private void updateTagArea() {
        String selectedFile = fileList.getSelectedValue();
        if (selectedFile == null) {
            tagArea.setText("");
            return;
        }

        Set<String> tags = fileTags.get(selectedFile);
        StringBuilder sb = new StringBuilder();
        sb.append("📄 ").append(selectedFile).append("\n\n");

        if (tags.isEmpty()) {
            sb.append("태그 없음");
        } else {
            for (String tag : tags) {
                firs2.TagInfo info = allTagsFlatMap.get(tag);
                if (info != null) {
                    String hex = String.format("#%06X", (info.color.getRGB() & 0xFFFFFF));
                    sb.append("• ").append(info.name)
                      .append(" (").append(hex).append("): ")
                      .append(info.remark).append("\n");
                } else {
                    sb.append("• ").append(tag).append("\n");
                }
            }
        }

        tagArea.setText(sb.toString());
    }

    private void updateFileListWithFilter() {
        String selectedTag = (String) filterTagCombo.getSelectedItem();
        fileListModel.clear();

        for (String file : fileTags.keySet()) {
            Set<String> tags = fileTags.get(file);
            if ("전체 보기".equals(selectedTag) || tags.contains(selectedTag)) {
                fileListModel.addElement(file);
            }
        }

        updateTagArea();
    }

    private void addTagToSelectedFile() {
        String selectedFile = fileList.getSelectedValue();
        if (selectedFile == null) return;

        // 카테고리 선택
        Object[] categories = categorizedTagInfos.keySet().toArray();
        String selectedCategory = (String) JOptionPane.showInputDialog(this,
                "카테고리를 선택하세요:", "카테고리 선택",
                JOptionPane.PLAIN_MESSAGE, null,
                categories, null);

        if (selectedCategory == null) return;

        // 해당 카테고리의 태그 선택
        Map<String, firs2.TagInfo> tagMap = categorizedTagInfos.get(selectedCategory);
        if (tagMap == null || tagMap.isEmpty()) {
            JOptionPane.showMessageDialog(this, "이 카테고리에 태그가 없습니다.");
            return;
        }

        String[] tagOptions = tagMap.keySet().toArray(new String[0]);
        String selectedTag = (String) JOptionPane.showInputDialog(this,
                "추가할 태그 선택:", "태그 선택",
                JOptionPane.PLAIN_MESSAGE, null,
                tagOptions, null);

        if (selectedTag != null) {
            fileTags.get(selectedFile).add(selectedTag);
            updateTagArea();
            updateFileListWithFilter();
        }
    }

    private void removeTagFromSelectedFile() {
        String selectedFile = fileList.getSelectedValue();
        if (selectedFile == null) return;

        Set<String> tags = fileTags.get(selectedFile);
        if (tags.isEmpty()) {
            JOptionPane.showMessageDialog(this, "제거할 태그가 없습니다.");
            return;
        }

        String[] tagOptions = tags.toArray(new String[0]);
        String selectedTag = (String) JOptionPane.showInputDialog(this,
                "제거할 태그 선택:", "태그 제거",
                JOptionPane.PLAIN_MESSAGE, null,
                tagOptions, null);

        if (selectedTag != null) {
            tags.remove(selectedTag);
            updateTagArea();
            updateFileListWithFilter();
        }
    }
}
