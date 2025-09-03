package tag;

import java.util.ArrayList;
import java.util.Scanner;

public class StringStorageExample {
    public static void main(String[] args) {
        // 문자열을 저장할 리스트 생성
        ArrayList<String> stringList = new ArrayList<>();
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("문자열을 입력하세요. 종료하려면 'exit'를 입력하세요.");
//주석
        // 사용자로부터 문자열을 계속 입력받음
        while (true) {
            System.out.print("입력: ");
            String input = scanner.nextLine();

            // 'exit' 입력 시 종료
            if (input.equalsIgnoreCase("exit")) {
                break;
            }

            // 문자열 저장
            stringList.add(input);
        }

        // 저장된 문자열 출력
        System.out.println("\n저장된 문자열 목록:");
        for (String str : stringList) {
            System.out.println(str);
        }

        // 스캐너 종료
        scanner.close();
    }
}
