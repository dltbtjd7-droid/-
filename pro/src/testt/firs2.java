package testt;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.*;



public class firs2 extends JFrame {
	
	// 1. 필드 선언부 (GUI 구성 요소 및 데이터 구조)
    // 2. 생성자 firs2() - UI 초기화 및 이벤트 등록
    // 3. 주요 메서드 - addTag, createTagButton 등
    // 4. Dialog 관련 - 태그 추가/수정용 다이얼로그
    // 5. 검색, 결과 보기, 파일 태깅 등 부가기능

    private JTextField tagInputField;  // 사용 안함, 삭제 가능
    private JPanel categoryPanelA;
    private JPanel categoryPanelB;
    private JTextArea descriptionArea;
    private BookmarkManager bookmarkManager;
    private JTextField searchField;  // 검색어 입력창

    
    private Map<String, Map<String, TagInfo>> categorizedTagInfos = new LinkedHashMap<>();
    private Map<String, Map<String, JButton>> categorizedTagButtons = new LinkedHashMap<>();
	private AbstractButton bookmarkToggleButton;//북마크
	
	//categorizedTagInfos: 태그 정보 저장 (색, 설명 포함)
	//categorizedTagButtons: 버튼과 태그 매핑 저장
	//bookmarkManager: 북마크 기능 처리 클래스 (별도 구현 가정)
	
    
    public class TagInfo {
        public String name;
        public Color color;
        public String remark;

        public TagInfo(String name, Color color, String remark) {
            this.name = name;
            this.color = color;
            this.remark = remark;
        }
    }
    
    public firs2() {
    	
    	//윈도우 창 기본 설정
        setTitle("태그 관리");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(650, 550);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        bookmarkManager = new BookmarkManager();//북마크 초기화
        

        // 상단 입력 패널      추가/검색/북마크
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addTagButton = new JButton("태그 추가");
        inputPanel.add(addTagButton);
     // 검색창 추가
        searchField = new JTextField(10);
        JButton searchButton = new JButton("검색");
        
        bookmarkToggleButton = new JToggleButton("북마크 보기");
        inputPanel.add(bookmarkToggleButton);

        // 북마크 토글 버튼 동작  shift 좌클릭
        bookmarkToggleButton.addActionListener(e -> {
            if (bookmarkToggleButton.isSelected()) {
                Map<String, JPanel> panels = Map.of(
                    "카테고리 S", categoryPanelA,
                    "카테고리 O", categoryPanelB
                );
                bookmarkManager.filterBookmarks(categorizedTagButtons, panels, categorizedTagInfos.get("카테고리 S"));
            } else {
                filterTagsBySearch(); // 북마크 해제 시 전체 목록 다시 표시
            }
        });

        
        inputPanel.add(new JLabel("검색:"));
        inputPanel.add(searchField);
        inputPanel.add(searchButton);

        //검색 버튼과 엔터키 추가
        searchButton.addActionListener(e -> filterTagsBySearch());
        searchField.addActionListener(e -> filterTagsBySearch());
        
       //태그관리 버튼 우선도 낮음
         JButton fileTagButton = new JButton("파일 태그 관리");
        inputPanel.add(fileTagButton);
        fileTagButton.addActionListener(e -> showFileTaggerWindow());
        

        
        //결과보기 버튼 
        JButton showResultButton = new JButton("결과 보기");
        inputPanel.add(showResultButton);

        showResultButton.addActionListener(e -> showResultWindow());


        // 카테고리별 태그 버튼 패널 초기화
        categorizedTagInfos.put("카테고리 S", new LinkedHashMap<>());
        categorizedTagInfos.put("카테고리 O", new LinkedHashMap<>());
        categorizedTagButtons.put("카테고리 S", new LinkedHashMap<>());
        categorizedTagButtons.put("카테고리 O", new LinkedHashMap<>());

        //S카테고리 패널구성
        categoryPanelA = new JPanel(new FlowLayout(FlowLayout.LEFT));
        categoryPanelA.setBorder(BorderFactory.createTitledBorder("카테고리 S"));
        JScrollPane scrollPaneA = new JScrollPane(categoryPanelA);
        scrollPaneA.setPreferredSize(new Dimension(260, 350));

        //O카테고리 패널구성
        categoryPanelB = new JPanel(new FlowLayout(FlowLayout.LEFT));
        categoryPanelB.setBorder(BorderFactory.createTitledBorder("카테고리 O"));
        JScrollPane scrollPaneB = new JScrollPane(categoryPanelB);
        scrollPaneB.setPreferredSize(new Dimension(260, 350));

        JPanel categoriesPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        categoriesPanel.add(scrollPaneA);
        categoriesPanel.add(scrollPaneB);

        // 설명 영역
        descriptionArea = new JTextArea();
        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(BorderFactory.createTitledBorder("태그 설명"));
        descriptionArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        descriptionArea.setBackground(new Color(245, 245, 245));
        JScrollPane descScrollPane = new JScrollPane(descriptionArea);
        descScrollPane.setPreferredSize(new Dimension(550, 150));

        //UI 구성 위치
        add(inputPanel, BorderLayout.NORTH);
        add(categoriesPanel, BorderLayout.CENTER);
        add(descScrollPane, BorderLayout.SOUTH);

        addTagButton.addActionListener(e -> addNewTagDialog());

        // 기본 태그 추가 (카테고리 지정)
        addDefaultTags();
    }
    
    //입력된 검색어로 태그 이름 또는 설명을 기준으로 검색
    private void filterTagsBySearch() {
        String keyword = searchField.getText().trim().toLowerCase();

        // 모든 버튼 숨김
        categoryPanelA.removeAll();
        categoryPanelB.removeAll();

        for (String category : categorizedTagButtons.keySet()) {
            Map<String, JButton> buttonMap = categorizedTagButtons.get(category);
            Map<String, TagInfo> tagInfoMap = categorizedTagInfos.get(category);

            for (String tagName : buttonMap.keySet()) {
                TagInfo info = tagInfoMap.get(tagName);
                JButton button = buttonMap.get(tagName);

                boolean matches = keyword.isEmpty()
                        || info.name.toLowerCase().contains(keyword)
                        || info.remark.toLowerCase().contains(keyword);

                if (matches) {
                    if ("카테고리 S".equals(category)) {
                        categoryPanelA.add(button);
                    } else {
                        categoryPanelB.add(button);
                    }
                }
            }
        }

        // UI 업데이트
        categoryPanelA.revalidate();
        categoryPanelA.repaint();
        categoryPanelB.revalidate();
        categoryPanelB.repaint();
    }

    //기본 카테고리 구성
    private void addDefaultTags() {
        addTag("카테고리 S", "이놈", new Color(255, 179, 71), "ㅇㅇ");
        addTag("카테고리 S", "저놈", new Color(193, 225, 193), "ㅈㅈ");
        addTag("카테고리 O", "그놈", new Color(173, 216, 230), "ㄱㄱ");
        addTag("카테고리 O", "좋은놈", new Color(255, 255, 204), "ㄴㄴ");
        addTag("카테고리 O", "나쁜놈", new Color(255, 204, 204), "ㅎㅎ");
    }

    
    //태그 추가시
    private void addNewTagDialog() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        JTextField tagField = new JTextField();
        String[] categories = { "카테고리 S", "카테고리 O" };
        JComboBox<String> categoryCombo = new JComboBox<>(categories);

        panel.add(new JLabel("태그명:"));
        panel.add(tagField);
        panel.add(new JLabel("카테고리:"));
        panel.add(categoryCombo);

        int result = JOptionPane.showConfirmDialog(this, panel, "새 태그 추가", JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION)
            return;

        String tag = tagField.getText().trim();
        if (tag.isEmpty()) {
            JOptionPane.showMessageDialog(this, "태그명을 입력하세요.");
            return;
        }

        String category = (String) categoryCombo.getSelectedItem();

        if (categorizedTagButtons.get(category).containsKey(tag)) {
            JOptionPane.showMessageDialog(this, "해당 카테고리에 이미 존재하는 태그입니다.");
            return;
        }

        Color selectedColor = JColorChooser.showDialog(this, "태그 색상 선택", Color.LIGHT_GRAY);
        if (selectedColor == null)
            return;

        String remark = JOptionPane.showInputDialog(this, "태그 설명을 입력하세요:", "");
        if (remark == null)
            remark = "";

        addTag(category, tag, selectedColor, remark);
    }

    //실제로 태그를 저장하고 버튼을 만들어 카테고리 패널에 추가  버튼 생성 후 패널에 부착 (S,O)
    private void addTag(String category, String tag, Color color, String remark) {
        if (!categorizedTagButtons.get(category).containsKey(tag)) {
            TagInfo info = new TagInfo(tag, color, remark);
            categorizedTagInfos.get(category).put(tag, info);
            JButton button = createTagButton(info, category);
            categorizedTagButtons.get(category).put(tag, button);

            if ("카테고리 S".equals(category)) {
                categoryPanelA.add(button);
                categoryPanelA.revalidate();
                categoryPanelA.repaint();
            } else if ("카테고리 O".equals(category)) {
                categoryPanelB.add(button);
                categoryPanelB.revalidate();
                categoryPanelB.repaint();
            }
        }
    }
    //마우스 리스너 등록: 클릭 → 수정 / Shift+클릭 → 북마크 / 우클릭 → 삭제  설명 표시 및 북마크 테두리 처리
    private JButton createTagButton(TagInfo tagInfo, String category) {
        JButton button = new JButton(tagInfo.name);
        button.setFocusPainted(false);
        button.setForeground(Color.DARK_GRAY);
        button.setBackground(tagInfo.color);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        button.setPreferredSize(calculateButtonSize(tagInfo.name));
        button.setToolTipText(tagInfo.remark);

        
        //북마크 기능 (빨간 테두리
        bookmarkManager.updateButtonBorder(tagInfo.name, button);
        button.addMouseListener(new java.awt.event.MouseAdapter() {
    	    @Override
    	    public void mouseClicked(java.awt.event.MouseEvent e) {
    	        if (javax.swing.SwingUtilities.isLeftMouseButton(e)) {
    	            if (e.isShiftDown()) {
    	                // 북마크 토글
    	                bookmarkManager.toggleBookmark(tagInfo.name);
    	                bookmarkManager.updateButtonBorder(tagInfo.name, button);
    	                if (bookmarkToggleButton.isSelected()) {
    	                    Map<String, javax.swing.JPanel> panels = Map.of(
    	                        "카테고리 S", categoryPanelA,
    	                        "카테고리 O", categoryPanelB
    	                    );
    	                    bookmarkManager.filterBookmarks(categorizedTagButtons, panels, categorizedTagInfos.get("카테고리 S"));
    	                }
    	            } else {
    	                // 기존 편집 다이얼로그
    	                descriptionArea.setText(tagInfo.remark);
    	                editTagDialog(category, tagInfo);
    	            }
                 } else if (SwingUtilities.isRightMouseButton(e)) {//우클릭 했을때 삭제
                     int confirm = JOptionPane.showConfirmDialog(firs2.this, "이 태그를 삭제하시겠습니까?", "태그 삭제",
                             JOptionPane.YES_NO_OPTION);

                     if (confirm == JOptionPane.YES_OPTION) {
                         categorizedTagButtons.get(category).remove(tagInfo.name);
                         categorizedTagInfos.get(category).remove(tagInfo.name);

                         if ("카테고리 S".equals(category)) {
                             categoryPanelA.remove(button);
                             categoryPanelA.revalidate();
                             categoryPanelA.repaint();
                         } else {
                             categoryPanelB.remove(button);
                             categoryPanelB.revalidate();
                             categoryPanelB.repaint();
                         }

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
    

    private void editTagDialog(String category, TagInfo oldTagInfo) {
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
        colorPanel.add(Box.createHorizontalStrut(10)); //수평 여백
        colorPanel.add(colorPreview);
        panel.add(colorPanel);
        panel.add(new JLabel("설명:"));
        panel.add(remarkField);

        final Color[] selectedColor = { oldTagInfo.color };// 색 선택 /색 다이얼로그
        colorButton.addActionListener(e -> {
            Color chosen = JColorChooser.showDialog(firs2.this, "색상 선택", selectedColor[0]);
            if (chosen != null) {
                selectedColor[0] = chosen;
                colorPreview.setBackground(chosen);//배경색이 바뀜
            }
        });

        int result = JOptionPane.showConfirmDialog(this, panel, "태그 수정", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String newName = nameField.getText().trim();
            String newRemark = remarkField.getText().trim();

            if (newName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "태그명은 빈 칸일 수 없습니다.");
                return;
            }
            if (!newName.equals(oldTagInfo.name) && categorizedTagButtons.get(category).containsKey(newName)) {
                JOptionPane.showMessageDialog(this, "이미 존재하는 태그입니다.");
                return;
            }

            // 기존 태그 제거
            JButton oldButton = categorizedTagButtons.get(category).get(oldTagInfo.name);
            if ("카테고리 S".equals(category)) {
                categoryPanelA.remove(oldButton);
            } else {
                categoryPanelB.remove(oldButton);
            }
            categorizedTagButtons.get(category).remove(oldTagInfo.name);
            categorizedTagInfos.get(category).remove(oldTagInfo.name);
            bookmarkToggleButton.addActionListener(e -> {
                if (bookmarkToggleButton.isSelected()) {
                    Map<String, javax.swing.JPanel> panels = Map.of(
                        "카테고리 S", categoryPanelA,
                        "카테고리 O", categoryPanelB
                    );
                    bookmarkManager.filterBookmarks(categorizedTagButtons, panels, categorizedTagInfos.get("카테고리 S"));
                } else {
                    filterTagsBySearch();
                }
            });

            // 새 태그 정보 저장 및 버튼 생성
            TagInfo newTagInfo = new TagInfo(newName, selectedColor[0], newRemark);
            categorizedTagInfos.get(category).put(newName, newTagInfo);
            JButton newButton = createTagButton(newTagInfo, category);
            categorizedTagButtons.get(category).put(newName, newButton);

            if ("카테고리 S".equals(category)) {
                categoryPanelA.add(newButton);
                categoryPanelA.revalidate();
                categoryPanelA.repaint();
            } else {
                categoryPanelB.add(newButton);
                categoryPanelB.revalidate();
                categoryPanelB.repaint();
            }

            // 수정 후 설명 표시
            descriptionArea.setText(newRemark);
            
        }
    }
    //태그 이름 길이에 맞게 버튼 크기 자동 조절
    private Dimension calculateButtonSize(String tag) {
        int fontSize = 14;
        Font font = new Font("SansSerif", Font.PLAIN, fontSize);
        FontMetrics metrics = getFontMetrics(font);
        int width = metrics.stringWidth(tag) + 20;
        int height = metrics.getHeight() + 10;
        return new Dimension(width, height);
    }
    private void showResultWindow() {//결과창 sec 참조
    	seconddd resultWindow = new seconddd(categorizedTagInfos);
        resultWindow.setVisible(true);
    }
    
    //파일관리 쪽
    private void showFileTaggerWindow() {
        FileTagger fileTagger = new FileTagger(categorizedTagInfos);
        fileTagger.setVisible(true);
    }
    



}
