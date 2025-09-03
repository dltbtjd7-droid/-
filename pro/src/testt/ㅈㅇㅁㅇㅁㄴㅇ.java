package testt;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;


import testt.firs2.TagInfo;

public class ㅈㅇㅁㅇㅁㄴㅇ {

	
	//북마크 이전 코드
	 button.addMouseListener(new MouseAdapter() {
         @Override
         public void mouseClicked(MouseEvent e) {
             if (SwingUtilities.isLeftMouseButton(e)) {//좌클릭 했을때
                 descriptionArea.setText(tagInfo.remark);
                 editTagDialog(category, tagInfo);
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
}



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
