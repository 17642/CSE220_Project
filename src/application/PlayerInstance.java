package application;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PlayerInstance {
	
	public int x;
	public int y;
	
	public int curHealth;
	public int maxHealth;
	public int curMana;
	public int maxMana;
	
	public int armor;
	public int attack;
	public int baseHealth = 100;
	public int baseAttack = 10;
	public double healthGrowth = 20.0;
	public double attackGrowth = 2.5;
	
	public int level;
	public int exp;
	public int maxExp;
	
	public List<String> items;
	
	public PlayerInstance() {
		this.level = 1;
		this.exp = 0;
		this.maxExp = 40;
		
		this.maxHealth = baseHealth;
		this.curHealth = maxHealth;
		this.maxMana = 50;
		this.curMana = maxMana;
		
		this.attack = baseAttack;
		this.armor = 0;
		
		this.items = new ArrayList<>();
		
		//this.items.add("potion");
	}
	

	public Player getPlayer() {
		if(GameManager.inst().mapNow == null) return null;
		if(x < 0 || y < 0 || x >= GameManager.inst().currentMap.MAP_WIDTH || y >= GameManager.inst().currentMap.MAP_HEIGHT) return null;

		for(entity k : GameManager.inst().mapNow.entities[x][y]) {
			if(k instanceof Player) {
				return (Player)k;
			}
		}
		return null;
	}
	
	public void gainExp(int exp) {
		this.exp += exp;
		checkLevelUp();
	}

	public void InputMove(int dx, int dy) {
		Player p = getPlayer();
		if(p == null) {
			return; 
		}

		boolean success = p.MoveTo(p.x + dx, p.y + dy);
		
		if(true) {
			this.x = p.x;
			this.y = p.y;
			
			GameManager.inst().nextTurn();
		}
	}
	
	private boolean isValidPos(int x, int y) {
        if (GameManager.inst().mapNow == null) return false;
        return x >= 0 && y >= 0 && 
               x < GameManager.inst().currentMap.MAP_WIDTH && 
               y < GameManager.inst().currentMap.MAP_HEIGHT;
    }


    private Character findNearestEnemy(Player p, int range) {
        Character nearest = null;
        double minDistance = Double.MAX_VALUE;

        for (int cx = p.x - range; cx <= p.x + range; cx++) {
            for (int cy = p.y - range; cy <= p.y + range; cy++) {
                
                if (!isValidPos(cx, cy)) continue;
                
                for (entity e : GameManager.inst().mapNow.entities[cx][cy]) {
                    if (e instanceof Monster) { // 적 발견!
                        double dist = Math.sqrt(Math.pow(p.x - cx, 2) + Math.pow(p.y - cy, 2));
                        
                        if (dist <= range && dist < minDistance) {
                            minDistance = dist;
                            nearest = (Character) e;
                        }
                    }
                }
            }
        }
        return nearest;
    }

	public void InputUseItem(int index) {
		if(index < 0 || index >= items.size()) return;
		
		String itemName = items.get(index);
		Player p = getPlayer();
		if(p == null) return;
		
		if(!GameManager.inst().items.containsKey(itemName)) {
			logger.AddLog("Unknown Item: " + itemName);
			return;
		}
		
		itemValue iVal = GameManager.inst().items.get(itemName);
		boolean used = false;
		
		if(iVal.additional_effects != null) {
			for(Map.Entry<String, String> entry : iVal.additional_effects.entrySet()) {
				String effectName = entry.getKey();
				String targetType = entry.getValue(); // "user" or "target"
                
                if(GameManager.inst().effect.containsKey(effectName)) {
                    effects effect = GameManager.inst().effect.get(effectName);
                    Character target = null;

                    // --- 타겟 결정 로직 ---
                    if(targetType.equals("user")) {
                        target = p; // 나 자신
                    } else if(targetType.equals("target")) {
                        // [수정] 가장 가까운 적을 자동으로 찾음
                        target = findNearestEnemy(p, iVal.range);
                        
                        if(target == null) {
                            logger.AddLog("사거리(" + iVal.range + ") 내에 적이 없습니다.");
                        }
                    }
                    // ---------------------

                    if(target != null && effect.canApply(target, p)) {
                        effect.applyEffect(target, p);
                        used = true;
                        logger.AddLog(itemName + " 사용! (" + target.name + "에게 적중)");
                    }
                }
			}
		}
		
		if(used) {
			items.remove(index);
            // 상태 갱신
            this.curHealth = p.health;
            this.curMana = p.mana;
			GameManager.inst().nextTurn();
		}
	}


	public void SetData(Player p) {
		p.name = "Hero";
		p.level = this.level;
		//p.experience = this.exp;
		
		p.maxHealth = this.maxHealth;
		p.health = this.curHealth;
		
		p.maxMana = this.maxMana;
		p.mana = this.curMana;
		
		p.attack = this.attack;
		p.armor = this.armor;
		

		this.x = p.x;
		this.y = p.y;
	}
	
	// 턴 종료 시: Player -> Instance
	public void UpdateData(Player p) {
		this.curHealth = p.health;
		this.curMana = p.mana;
		//this.exp = p.experience;
		
		// [중요] 이동한 좌표 저장
		this.x = p.x;
		this.y = p.y;
		
		checkLevelUp();
	}
	
	public void processTurn() {
		if(GameManager.inst().turnCount % 10 == 0) {
			heal(1);
		}
	}
	
	
	private void checkLevelUp() {
		while(this.exp >= this.maxExp) {
			this.exp -= this.maxExp;
			levelUp();
		}
	}
	
	private void levelUp() {
		this.level++;
		this.maxExp = (int)(this.maxExp * 1.5);
		
		this.maxHealth = baseHealth + (int)(healthGrowth * (level - 1));
		this.attack = baseAttack + (int)(attackGrowth * (level - 1));
		
		
		this.curHealth = this.maxHealth;
		this.curMana = this.maxMana;
		
		
		logger.AddLog("Level Up! You are now level " + this.level);
	}
	
	public void heal(int amount) {
		this.curHealth += amount;
		if(this.curHealth > this.maxHealth) this.curHealth = this.maxHealth;
	}
	
	public void addItem(String itemName) {
		items.add(itemName);
		logger.AddLog("Inventory: " + itemName + " added.");
	}
}