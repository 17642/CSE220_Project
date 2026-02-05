package application;

//import javafx.application.Application;
import org.teavm.jso.dom.html.HTMLDocument;

public class tinyRPG {

    public static void main(String[] args) {
        // 1. 시스템 로그 출력
        System.out.println("System Initialized.");
        
        // 2. 게임 데이터(아이템, 몬스터 DB) 로드
        // UI가 켜지기 전에 기본 데이터는 메모리에 올려두는 것이 좋습니다.
        datas dt = new datas();
        GameManager.inst().setDatas(dt);
        
        System.out.println("Data Loaded. Launching JavaFX UI...");

        // 3. UI 클래스 실행
        // 이 함수가 실행되면 UI.start()가 호출되면서 윈도우 창이 뜹니다.
        // 창이 닫힐 때까지 이 줄 아래의 코드는 실행되지 않습니다.
        //Application.launch(UI.class, args);
        
        UIWeb ui = new UIWeb();
        ui.start();
        
        System.out.println("System Terminated.");
    }
}