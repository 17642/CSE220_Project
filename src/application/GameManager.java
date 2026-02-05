package application;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;

public class GameManager {
	
	private static GameManager instance = null;
	
	private GameManager() {
		turnCount = 0;
		floorCount = 0;
		currentMap = null;
		mapNow = null;
	}
	
	public int turnCount;
	public int floorCount;
	public String floorAnnotator;
	public mapData currentMap;
	public boolean isGameRunning;
	public mapper mapNow;
	public boolean isPlayerTurn;
	public int floorTurn;
	
	public PlayerInstance playerData;
	
    public List<mapData> maps = new ArrayList<>();
    public Map<String, monsterValue> monsters = new HashMap<>();
    public Map<String, itemValue> items = new HashMap<>();
    public Map<String, effects> effect = new HashMap<>();
    
    public boolean gameCleared;
	
	public static GameManager inst() {
		if(instance == null) {
			instance = new GameManager();
		}
		
		return instance;
	}
	
	public void setDatas(datas dt) {
		dt.return_game_data(maps, monsters, items, effect);
	}
	
	public void gameStart(mapData newMap, Integer seed, Integer level) {
		currentMap = newMap;
		logger.clear();
		mapNow = new mapper();
		if(seed != null) {
			mapNow.setSeed(seed);
		}
		floorCount = level == null?0:level;
		turnCount = 0;
		floorTurn = mapNow.rand.nextInt((int)(currentMap.TURN_PER_FLOOR*0.9), (int)(currentMap.TURN_PER_FLOOR*1.1));
		mapNow.CreateMap(newMap);
		isGameRunning = true;
		isPlayerTurn = true;
		gameCleared = false;
		
		playerData = new PlayerInstance();
		logger.AddLog("Game Started! seed: "+mapNow.getSeed());
		logger.AddLog("Started at "+currentMap.MAP_NAME);
Player foundPlayer = null;
		

		for(int x = 0; x < currentMap.MAP_WIDTH; x++) {
			for(int y = 0; y < currentMap.MAP_HEIGHT; y++) {
				if(mapNow.entities[x][y] == null) continue;
				
				for(entity e : mapNow.entities[x][y]) {
					if(e instanceof Player) {
						foundPlayer = (Player)e;
						break;
					}
				}
				if(foundPlayer != null) break;
			}
			if(foundPlayer != null) break;
		}
		
		if(foundPlayer != null) {
			playerData.x = foundPlayer.x;
			playerData.y = foundPlayer.y;
			
			playerData.SetData(foundPlayer);
			
		} else {
			System.out.println("Critical Error: Player not generated in next floor!");
		}
	}
	
	public void nextTurn() {
		if(floorTurn == 0) {
			// 턴 제한 관련 로직 (필요시 구현)
		}
		
		Player p = null;

		// 1. 행동할 엔티티 수집 (이동 중 중복 처리 방지를 위해 리스트에 먼저 담음)
		List<Character> actingEntities = new ArrayList<>();
		for(int x = 0; x < currentMap.MAP_WIDTH; x++) {
			for(int y = 0; y < currentMap.MAP_HEIGHT; y++) {
				if(mapNow.entities[x][y] != null) {
					for(entity e : mapNow.entities[x][y]) {
						if(e instanceof Character) {
							if(e instanceof Player) {
								p = (Player)e;
								continue;
							}
							actingEntities.add((Character)e);
						}
					}
				}
			}
		}
		
		if(p == null) {
			gameOver();
		}
		playerData.SetData(p);
		
		processPlayerTurn(p);

		for(Character c : actingEntities) {
			if(!c.checkAlive()) {
				mapNow.entities[c.x][c.y].remove(c);
				if(c instanceof Monster) {
					//몬스터 사망 시 일단 플레이어에게 경험치. 나중에 플레이어 공격으로 사망 여부 구현
					int xpReward = ((Monster) c).exp;
					logger.AddLog(c.name+"이/가 쓰러졌다!");
					logger.AddLog(xpReward+"경험치 획득!");
					
					playerData.gainExp(xpReward);
					if(((Monster)c).item_held != null) {
						Item i = new Item();
						i.item_name = ((Monster) c).item_held;
						i.x = c.x;
						i.y = c.y;
						mapNow.entities[c.x][c.y].add(i);//아이템 드롭
						logger.AddLog(c.name+"이/가 "+i.item_name+"을/를 떨어트렸습니다!");
					}
					playerData.SetData(p);
					
					
					mapNow.enemyCount--;
					
					
					
				}
				continue;
			}
			c.TurnMovement();
		}
		
		turnCount++;
		floorTurn--;
		this.isPlayerTurn = true;

		if(mapNow.enemyCount < currentMap.NUM_MONSTERS) {
			if(mapNow.rand.nextDouble() < currentMap.MONSTER_DENSITY/2.0) {
				int randomMonsterValue = mapNow.rand.nextInt(0, mapNow.cachedTotalMonsterWeight);
				
				for(int i = 0; i < mapNow.cachedMonsterWeights.size(); i++) {
					randomMonsterValue -= mapNow.cachedMonsterWeights.get(i);
					if(randomMonsterValue < 0) {
						Monster target = new Monster();
						MonsterData selectedData = mapNow.cachedAvailableEnemies.get(i);
                        target.name = selectedData.target_name;
                        target.level = mapNow.rand.nextInt(selectedData.min_level, selectedData.max_level);
                        target.maxHealth = monsters.get(target.name).base_health + (int)(monsters.get(target.name).health_growth * target.level);
                        target.health = target.maxHealth;
                        target.armor = 0;
                        target.attack = monsters.get(target.name).base_attack + (int)(monsters.get(target.name).attack_growth * target.level);
                        double stv = mapNow.rand.nextDouble();
                        if(stv<0.3) {
                        	target.st = Monster.status.AGGRO;
                        }else if(stv<0.7) {
                        	target.st = Monster.status.WANDER;
                        }else {
                        	target.st = Monster.status.SLEEP;
                        }
                        target.exp = GameManager.inst().monsters.get(target.name).exp + (int)(GameManager.inst().monsters.get(target.name).exp_growth*target.level);
                        if(mapNow.PutSomething(currentMap, target, null)) {
                        	mapNow.enemyCount++;
                        }
                        break;
					}
				}
			}
		}
		
		playerData.UpdateData(p);
		if(!p.checkAlive()) {
			logger.AddLog("Game Over.");
			gameOver();
		}
	}
	
	public void processPlayerTurn(Player p) {
		playerData.processTurn();
		this.isPlayerTurn = false;
	}
	
	public void gameOver() { // goto main automatically;
		isGameRunning = false;
		logger.AddLog("Used Turn: " + turnCount);
		logger.AddLog("-Done-");
	}
	
	public void nextFloor() {
		isGameRunning = false;
		floorCount++;
		
		if(floorCount > currentMap.MAX_FLOOR) {
			logger.AddLog("Game Cleared!");
			gameCleared = true;
			gameOver();
			return;
		}
		
		int nextRand = mapNow.rand.nextInt();
		nextRand = nextRand ^ mapNow.rand.nextInt();
		mapNow = new mapper();
		mapNow.setSeed(nextRand);
		mapNow.CreateMap(currentMap);
		this.isPlayerTurn = true;
		this.isGameRunning = true;
		floorTurn = mapNow.rand.nextInt((int)(currentMap.TURN_PER_FLOOR*0.9), (int)(currentMap.TURN_PER_FLOOR*1.1));
		logger.AddLog("" + turnCount + "\t- Proceed to "+currentMap.direction.getFloorString(floorCount));
		

		Player foundPlayer = null;
		

		for(int x = 0; x < currentMap.MAP_WIDTH; x++) {
			for(int y = 0; y < currentMap.MAP_HEIGHT; y++) {
				if(mapNow.entities[x][y] == null) continue;
				
				for(entity e : mapNow.entities[x][y]) {
					if(e instanceof Player) {
						foundPlayer = (Player)e;
						break;
					}
				}
				if(foundPlayer != null) break;
			}
			if(foundPlayer != null) break;
		}
		int playerCounter = 0;
		for(int x = 0; x < currentMap.MAP_WIDTH; x++) {
			for(int y = 0; y < currentMap.MAP_HEIGHT; y++) {
				if(mapNow.entities[x][y] == null) continue;
				
				for(entity e : mapNow.entities[x][y]) {
					if(e instanceof Player) {
						playerCounter++;
					}
				}
			}
		}
		System.out.println(playerCounter);
		
		if(foundPlayer != null) {
			playerData.x = foundPlayer.x;
			playerData.y = foundPlayer.y;
			
			playerData.SetData(foundPlayer);
			
			
		} else {
			System.out.println("Critical Error: Player not generated in next floor!");
		}
	}
	
	public char[][] render(boolean printResult){
		
		char[][] mmap = new char[currentMap.MAP_HEIGHT][currentMap.MAP_WIDTH];
		
        for(int i = 0; i < currentMap.MAP_HEIGHT; i++) {
        	for(int j = 0; j < currentMap.MAP_WIDTH; j++) {

        		mmap[i][j] = mapNow.game_map[j][i].tochar();
        		
        		List<entity> cellEntities = mapNow.entities[j][i];
        		if(cellEntities != null && !cellEntities.isEmpty()) {
        			entity topEntity = null;
        			int maxPriority = -1; 
        			
        			for(entity e : cellEntities) {
        				if(e instanceof haveAnnotator) {
        					int currentPriority = 0;
        					if (e instanceof Character) currentPriority = 2;
        					else if (e instanceof Item) currentPriority = 1;
        					
        					if(currentPriority >= maxPriority) {
        						maxPriority = currentPriority;
        						topEntity = e;
        					}
        				}
        			}
        			
        			if(topEntity != null) {
        				mmap[i][j] = ((haveAnnotator) topEntity).getAnnotator();
        			}
        		}
        	}
        }
        
        if(printResult) {
	        for(int i = 0; i < currentMap.MAP_HEIGHT; i++) {
	        	for(int j = 0; j < currentMap.MAP_WIDTH; j++) {
	        		System.out.print(mmap[i][j]);
	        	}
	        	System.out.println();
	        }
        }
        
        return mmap;
	}
}