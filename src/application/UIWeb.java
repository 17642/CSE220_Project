package application;

import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.events.KeyboardEvent; 
import org.teavm.jso.dom.html.HTMLCanvasElement;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.canvas.CanvasRenderingContext2D;

public class UIWeb {

    // 화면 크기 및 타일 설정
    final int SCREEN_WIDTH = 900;
    final int SCREEN_HEIGHT = 600;
    final int TILE_SIZE = 40;

    String title = "Tiny RPG";
    
    // HTML5 캔버스 객체들
    private HTMLCanvasElement canvas;
    private CanvasRenderingContext2D gc;
    
    // 현재 게임 상태
    private LogicData currentLogic;

    public void start() {
        HTMLDocument document = HTMLDocument.current();
        
        // 1. 캔버스 생성 및 DOM에 부착
        canvas = (HTMLCanvasElement) document.createElement("canvas");
        canvas.setWidth(SCREEN_WIDTH);
        canvas.setHeight(SCREEN_HEIGHT);
        document.getBody().appendChild(canvas);
        
        // 2. 그래픽 컨텍스트 가져오기
        gc = (CanvasRenderingContext2D) canvas.getContext("2d");
        
        // 폰트 설정 (CSS 문자열 형식)
        gc.setFont("20px monospace");
        
        // 3. 키보드 입력 처리 (JavaFX Scene -> DOM Body Event)
        document.getBody().addEventListener("keydown", event -> {
            KeyboardEvent kEvent = (KeyboardEvent) event;
            if(currentLogic != null) {
                currentLogic.handleInput(kEvent);
                render(); // 입력이 있을 때만 화면 갱신 (기존 로직 유지)
            }
        });

        // 초기 상태는 '메인 메뉴'
        changeState(new InMenu());
        render(); // 첫 화면 그리기
    }
    
    public void render() {
        // 화면 지우기
        gc.setFillStyle("black");
        gc.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
        
        if(currentLogic != null) {
            currentLogic.render(gc);
        }
    }
    
    public void changeState(LogicData newState) {
        this.currentLogic = newState;
        render();
    }

    // ========================================================
    // 추상 클래스 변경 (인자 타입 변경됨)
    // ========================================================
    public abstract class LogicData {
        public abstract void handleInput(KeyboardEvent event);
        public abstract void render(CanvasRenderingContext2D gc);
    }

    // ========================================================
    // [상태 1] 메인 메뉴
    // ========================================================
    public class InMenu extends LogicData {
        @Override
        public void render(CanvasRenderingContext2D gc) {
            gc.setFillStyle("white");
            gc.setFont("40px monospace");
            gc.fillText("=== TINY RPG ===", 250, 250);
            
            gc.setFont("20px monospace");
            gc.fillText("Press [ENTER] to Start", 300, 350);
            gc.fillText("Press [ESC] to Quit", 310, 390);
        }

        @Override
        public void handleInput(KeyboardEvent event) {
            // 웹에서는 KeyCode Enum 대신 String 코드를 사용합니다 ("Enter", "Escape" 등)
            String code = event.getCode(); 

            if (code.equals("Enter")) {
                mapData initialMap = GameManager.inst().maps.get(0);
                GameManager.inst().gameStart(initialMap, null, 1);
                changeState(new InGame());
            } else if (code.equals("Escape")) {
                // 웹에서는 보안상 창 닫기(System.exit)가 작동하지 않으므로 로그로 대체
                System.out.println("Quit command received");
            }
        }
    }

    // ========================================================
    // [상태 2] 인게임 화면
    // ========================================================
    public class InGame extends LogicData {
        
        final int VIEW_WIDTH = 13;
        final int VIEW_HEIGHT = 13;
        final int MAP_OFFSET_X = 20;
        final int MAP_OFFSET_Y = 20;

        @Override
        public void render(CanvasRenderingContext2D gc) {
            if(!GameManager.inst().isGameRunning) {
                // Color.RED -> "red" (CSS color string)
                gc.setFillStyle(GameManager.inst().gameCleared ? "white" : "red");
                gc.setFont("40px monospace");
                gc.fillText(GameManager.inst().gameCleared ? "GAME CLEAR" : "GAME OVER", 350, 300);
                
                gc.setFont("20px monospace");
                gc.fillText("Press [ESC] to Menu", 340, 350);
                gc.fillText("Press [Enter] to Restart", 310, 400);
                gc.fillText("AT TURN " + GameManager.inst().turnCount, 630, 300);
                return;
            }

            char[][] map = GameManager.inst().render(false);
            if(map == null) return;

            PlayerInstance p = GameManager.inst().playerData;
            
            int startX = p.x - (VIEW_WIDTH / 2);
            int startY = p.y - (VIEW_HEIGHT / 2);
            
            int mapW = map[0].length;
            int mapH = map.length;

            for(int vy = 0; vy < VIEW_HEIGHT; vy++) {
                for(int vx = 0; vx < VIEW_WIDTH; vx++) {
                    int mx = startX + vx;
                    int my = startY + vy;
                    
                    int screenX = MAP_OFFSET_X + (vx * TILE_SIZE);
                    int screenY = MAP_OFFSET_Y + (vy * TILE_SIZE);

                    if(mx >= 0 && mx < mapW && my >= 0 && my < mapH) {
                        char tile = map[my][mx];
                        
                        // 색상 설정 (CSS String 사용)
                        switch(tile) {
                            case '@': gc.setFillStyle("cyan"); break;
                            case '#': gc.setFillStyle("darkgray"); break;
                            case '>': gc.setFillStyle("lightgreen"); break;
                            default:  gc.setFillStyle("white");
                        }
                        
                        // 텍스트 그리기
                        gc.fillText(String.valueOf(tile), screenX + 10, screenY + 30);
                        
                        // 테두리 그리기
                        gc.setStrokeStyle("rgb(50, 50, 50)");
                        gc.strokeRect(screenX, screenY, TILE_SIZE, TILE_SIZE);
                    }
                }
            }
            
            drawSidePanel(gc, p);
        }
        
        private void drawSidePanel(CanvasRenderingContext2D gc, PlayerInstance p) {
            int uiX = MAP_OFFSET_X + (VIEW_WIDTH * TILE_SIZE) + 40;
            int uiY = 50;
            
            gc.setFillStyle("white");
            gc.setFont("20px monospace");
            
            gc.fillText("[ STATUS ]    TURN - " + GameManager.inst().turnCount, uiX, uiY);
            uiY += 30;
            gc.fillText("Lv. " + p.level, uiX, uiY);
            uiY += 30;
            gc.fillText(String.format("HP: %d / %d", p.curHealth, p.maxHealth), uiX, uiY);
            uiY += 30;
            gc.fillText(String.format("MP: %d / %d", p.curMana, p.maxMana), uiX, uiY);
            uiY += 30;
            gc.fillText("ATK: " + p.attack, uiX, uiY);
            uiY += 30;
            gc.fillText("EXP: " + p.exp + " / " + p.maxExp, uiX, uiY);
            uiY += 30;
            
            gc.fillText("[ FLOOR " + GameManager.inst().currentMap.direction.getFloorString(GameManager.inst().floorCount) + " ]", uiX, uiY);
            uiY += 50;

            gc.fillText("[ LOG ]", uiX, uiY);
            uiY += 30;
            
            gc.setFont("14px monospace");
            var logs = logger.fetchLastNLogs(10);
            for(String log : logs) {
                gc.setFillStyle("lightgray");
                gc.fillText(log, uiX, uiY);
                uiY += 20;
            }
            // 폰트 원복
            gc.setFont("20px monospace");
        }

        @Override
        public void handleInput(KeyboardEvent event) {
            String code = event.getCode(); // "KeyW", "ArrowUp", "Enter" 등

            if(!GameManager.inst().isGameRunning) {
                if(code.equals("Escape")) {
                    changeState(new InMenu());
                } else if(code.equals("Enter")) {
                     mapData initialMap = GameManager.inst().maps.get(0);
                     GameManager.inst().gameStart(initialMap, null, 1);
                }
                return;
            }

            PlayerInstance playerRemote = GameManager.inst().playerData;
            
            // 키 매핑 (JavaFX Enum -> JS String Code)
            switch(code) {
                case "KeyW": case "ArrowUp":    playerRemote.InputMove(0, -1); break;
                case "KeyS": case "ArrowDown":  playerRemote.InputMove(0, 1); break;
                case "KeyA": case "ArrowLeft":  playerRemote.InputMove(-1, 0); break;
                case "KeyD": case "ArrowRight": playerRemote.InputMove(1, 0); break;
                
                case "Digit1": playerRemote.InputUseItem(0); break;
                
                case "Escape":
                    GameManager.inst().gameOver();
                    break;
            }
        }
    }
}