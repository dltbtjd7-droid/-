package testt;

import java.awt.Color;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.border.Border;

import testt.firs2.TagInfo;

public class BookmarkManager {

    private Set<String> bookmarkedTags;  // 북마크된 태그명 저장
    private Border normalBorder;
    private Border bookmarkBorder;

    public BookmarkManager() {
        bookmarkedTags = new HashSet<>();
        normalBorder = BorderFactory.createLineBorder(Color.GRAY);
        bookmarkBorder = BorderFactory.createLineBorder(Color.RED, 3);
    }

    /**
     * 태그 북마크 여부 확인
     */
    public boolean isBookmarked(String tagName) {
        return bookmarkedTags.contains(tagName);
    }

    /**
     * 태그 북마크 토글
     */
    public void toggleBookmark(String tagName) {
        if (bookmarkedTags.contains(tagName)) {
            bookmarkedTags.remove(tagName);
        } else {
            bookmarkedTags.add(tagName);
        }
    }

    /**
     * 버튼에 맞는 테두리 설정
     */
    public void updateButtonBorder(String tagName, JButton button) {
        if (isBookmarked(tagName)) {
            button.setBorder(bookmarkBorder);
        } else {
            button.setBorder(normalBorder);
        }
    }

    /**
     * 북마크된 태그만 필터링
     * @param categorizedButtons 카테고리별 태그 버튼 맵
     * @param categoryPanels 카테고리별 JPanel (태그 버튼 붙는 곳)
     */
    public void filterBookmarks(Map<String, Map<String, JButton>> categorizedButtons,
                                Map<String, javax.swing.JPanel> categoryPanels,
                                java.util.Map<String, TagInfo> tagInfos) {
        // 먼저 모든 카테고리 패널 초기화
        for (javax.swing.JPanel panel : categoryPanels.values()) {
            panel.removeAll();
        }

        for (String category : categorizedButtons.keySet()) {
            Map<String, JButton> buttons = categorizedButtons.get(category);
            javax.swing.JPanel panel = categoryPanels.get(category);

            for (String tagName : buttons.keySet()) {
                if (isBookmarked(tagName)) {
                    JButton button = buttons.get(tagName);
                    panel.add(button);
                }
            }
        }

        // 갱신
        for (javax.swing.JPanel panel : categoryPanels.values()) {
            panel.revalidate();
            panel.repaint();
        }
    }
}
