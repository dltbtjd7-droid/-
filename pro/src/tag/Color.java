package tag;

import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

public class Color extends JFrame implements ActionListener {
    public static final java.awt.Color DARK_GRAY = null;


	public static java.awt.Color LIGHT_GRAY;


	private JButton colorButton;
   
   
    private JButton tagbutton;
    
    public Color() {
    	setTitle("태그 색상");
    	setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(300, 200);
        setLayout(new FlowLayout());
        
        colorButton = new JButton("태그 색상 선택");
        colorButton.addActionListener(this);
        add(colorButton);
        
       
        
        tagbutton = new JButton("이 버튼의 배경 변경");
        
        add(tagbutton);

        setVisible(true);
		
	}
	public Color(int i, int j, int k) {
		// TODO Auto-generated constructor stub
	}
	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == colorButton) {
            // 색상 선택 다이얼로그를 엽니다.
            java.awt.Color selectedColor = JColorChooser.showDialog(
                this, // 부모 컴포넌트
                "색상 선택", // 다이얼로그 제목
                tagbutton.getBackground() // 초기 색상
            );

            // 사용자가 색상을 선택했다면 (취소하지 않았다면)
            if (selectedColor != null) {
            	tagbutton.setBackground(selectedColor); // 레이블의 전경색 변경
            }
        }
		
	}
	
	
	
		
		
	}
