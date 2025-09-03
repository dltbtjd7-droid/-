package tag;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ListAndHashMap {
    public static void main(String[] args) {
        // 1. List<Map<String, Object>> 형태로 List 생성
        List<Map<String, Object>> listMap = new ArrayList<>();

        // 2. HashMap 객체 생성 및 데이터 입력
        Map<String, Object> stdtag = new HashMap<>();
        stdtag.put("김씨", "s");
        stdtag.put("박씨", "s");

        Map<String, Object> outputtag = new HashMap<>();
        outputtag.put("1차", "o");
        outputtag.put("2차", "o");

        // 3. List에 HashMap 객체 추가
        listMap.add(stdtag);
        listMap.add(outputtag);

        // 결과 출력
        for (Map<String, Object> map : listMap) {
            System.out.println(map);
        }
    }
}