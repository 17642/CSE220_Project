/*package application;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class UI extends Application {

    // 화면 크기 및 타일 설정
    final int SCREEN_WIDTH = 900;
    final int SCREEN_HEIGHT = 600;
    final int TILE_SIZE = 40; // 뷰포트 방식이므로 타일을 크게 키움

    String title = "Tiny RPG";
    
    private Canvas canvas;
    private GraphicsContext gc;
    
    // 현재 게임 상태 (메뉴 vs 인게임)
    private LogicData currentLogic;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle(title);

        StackPane root = new StackPane();
        canvas = new Canvas(SCREEN_WIDTH, SCREEN_HEIGHT);
        gc = canvas.getGraphicsContext2D();
        
        // 폰트 설정 (고정폭 글꼴 필수)
        gc.setFont(Font.font("Monospaced", 20));
        
        root.getChildren().add(canvas);
        Scene scene = new Scene(root, SCREEN_WIDTH, SCREEN_HEIGHT);
        
        // 키보드 입력 처리 -> 현재 상태(currentLogic)에게 위임
        scene.setOnKeyPressed(event -> {
            if(currentLogic != null) {
                currentLogic.handleInput(event);
                render(); 
            }
        });

        primaryStage.setScene(scene);
        primaryStage.show();
        
        // 초기 상태는 '메인 메뉴'
        changeState(new InMenu());
    }
    
    public void render() {
        // 화면 전체 지우기 (잔상 제거)
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
        
        if(currentLogic != null) {
            currentLogic.render(gc);
        }
    }
    
    // 상태 변경 (메뉴 <-> 게임)
    public void changeState(LogicData newState) {
        this.currentLogic = newState;
        render();
    }

    public abstract class LogicData {
        public abstract void handleInput(KeyEvent event);
        public abstract void render(GraphicsContext gc);
    }

    public class InMenu extends LogicData {
        @Override
        public void render(GraphicsContext gc) {
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font("Monospaced", 40));
            gc.fillText("=== TINY RPG ===", 250, 250);
            
            gc.setFont(Font.font("Monospaced", 20));
            gc.fillText("Press [ENTER] to Start", 300, 350);
            gc.fillText("Press [ESC] to Quit", 310, 390);
        }

        @Override
        public void handleInput(KeyEvent event) {
            switch(event.getCode()) {
                case ENTER:
                    mapData initialMap = GameManager.inst().maps.get(0);
                    GameManager.inst().gameStart(initialMap, null, 1);
                    changeState(new InGame());
                    break;
                case ESCAPE:
                    System.exit(0);
                    break;
            }
        }
    }

    // ========================================================
    // [상태 2] 인게임 화면 (뷰포트 적용)
    // ========================================================
    public class InGame extends LogicData {
        
        // 보여줄 타일 개수 (13x13 -> 플레이어 중심)
        final int VIEW_WIDTH = 13;
        final int VIEW_HEIGHT = 13;
        
        // 맵이 그려질 시작 위치 (화면 왼쪽)
        final int MAP_OFFSET_X = 20;
        final int MAP_OFFSET_Y = 20;

        @Override
        public void render(GraphicsContext gc) {
            if(!GameManager.inst().isGameRunning) {
                gc.setFill(GameManager.inst().gameCleared ? Color.WHITE:Color.RED);
                gc.setFont(Font.font("Monospaced", 40));
                gc.fillText(GameManager.inst().gameCleared ?"GAME CLEAR" : "GAME OVER", 350, 300);
                gc.setFont(Font.font("Monospaced", 20));
                gc.fillText("Press [ESC] to Menu", 340, 350);
                gc.setFont(Font.font("Monospaced", 20));
                gc.fillText("Press [Enter] to Restart", 310, 400);
                gc.fillText("AT TURN "+GameManager.inst().turnCount, 630, 300);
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
                        
                        switch(tile) {
                            case '@': gc.setFill(Color.CYAN); break;
                            case '#': gc.setFill(Color.DARKGRAY); break;
                            case '>': gc.setFill(Color.LIGHTGREEN); break;
                            default:  gc.setFill(Color.WHITE);
                        }
                        
                        gc.fillText(String.valueOf(tile), screenX + 10, screenY + 30);
                        
                        gc.setStroke(Color.rgb(50, 50, 50));
                        gc.strokeRect(screenX, screenY, TILE_SIZE, TILE_SIZE);
                    } else {
                    	
                    }
                }
            }
            
            drawSidePanel(gc, p);
        }
        
        private void drawSidePanel(GraphicsContext gc, PlayerInstance p) {
            int uiX = MAP_OFFSET_X + (VIEW_WIDTH * TILE_SIZE) + 40;
            int uiY = 50;
            
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font("Monospaced", 20));
            
            gc.fillText("[ STATUS ]    TURN - "+GameManager.inst().turnCount, uiX, uiY);
            uiY += 30;
            gc.fillText("Lv. " + p.level, uiX, uiY);
            uiY += 30;
            gc.fillText(String.format("HP: %d / %d", p.curHealth, p.maxHealth), uiX, uiY);
            uiY += 30;
            gc.fillText(String.format("MP: %d / %d", p.curMana, p.maxMana), uiX, uiY);
            uiY += 30;
            gc.fillText("ATK: " + p.attack, uiX, uiY);
            uiY += 30;
            gc.fillText("EXP: "+p.exp+" / "+p.maxExp,uiX,uiY);
            uiY+=30;
            
            gc.fillText("[ FLOOR " + GameManager.inst().currentMap.direction.getFloorString(GameManager.inst().floorCount) + " ]", uiX, uiY);
            uiY += 50;

            gc.fillText("[ LOG ]", uiX, uiY);
            uiY += 30;
            
            gc.setFont(Font.font("Monospaced", 14));
            var logs = logger.fetchLastNLogs(10);
            for(String log : logs) {
                gc.setFill(Color.LIGHTGRAY);
                gc.fillText(log, uiX, uiY);
                uiY += 20;
            }
            // 폰트 원복
            gc.setFont(Font.font("Monospaced", 20));
        }

        @Override
        public void handleInput(KeyEvent event) {
            if(!GameManager.inst().isGameRunning) {
                if(event.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                    changeState(new InMenu());
                }else if(event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                	 mapData initialMap = GameManager.inst().maps.get(0);
                     GameManager.inst().gameStart(initialMap, null, 1);
                }
                
                return;
            }

            PlayerInstance playerRemote = GameManager.inst().playerData;
            
            switch(event.getCode()) {
                case W: case UP:    playerRemote.InputMove(0, -1); break;
                case S: case DOWN:  playerRemote.InputMove(0, 1); break;
                case A: case LEFT:  playerRemote.InputMove(-1, 0); break;
                case D: case RIGHT: playerRemote.InputMove(1, 0); break;
                
                case DIGIT1: playerRemote.InputUseItem(0); break;
                
                case ESCAPE:
                	GameManager.inst().gameOver();
            }
        }
    }
}
*/