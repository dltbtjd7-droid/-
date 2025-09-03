package tag;


import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import javax.swing.JFrame;

public class TagName extends JFrame{
	
	String name;
	Scanner scanner = new Scanner(System.in);
	public TagName() {
		Map<String, String> tname = new HashMap<>();
		
		System.out.print("추가할 태그를 입력하세요: ");
		String name = scanner.nextLine();
		
		System.out.print(name + "학생이면 s 결과물이면 o: ");
        String kategorie = scanner.nextLine();
        
        tname.put(name, kategorie);

        System.out.println("--- 저장된 태그 ---");
        System.out.println(name + ": " + tname.get(name)); // 저장된 값 확인

        // Scanner 닫기
        scanner.close();
		
	}

}
