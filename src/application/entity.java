package application;



public abstract class entity{
    int x;
    int y;
}

interface haveAnnotator{
    default public char getAnnotator(){
        return '?';
    }
}

interface CantStepOn{
    public void Collide(Character mover);
}

interface StepOn{
    public void Stepon(Character mover);
}

abstract class Character extends entity implements haveAnnotator{ //이동가능, 공격가능, 스킬도 씀
    String name;
    int health;
    int maxHealth;
    int attack;
    int level;
    int armor;
    
    abstract void TurnMovement();
    
    boolean checkAlive() {
    	return health>0;
    }
    
    boolean MoveTo(int x, int y) { // //어딘가로 이동 처리하는 함수. 플레이어가 존재하는지 확인하자.
    	
    	if(!canMoveTo(x,y))return false;
    	
    	if(!GameManager.inst().mapNow.entities[this.x][this.y].contains(this))return false;
    	GameManager.inst().mapNow.entities[this.x][this.y].remove(this);
    	
    	
    	this.x = x;
    	this.y = y;
    	
    	GameManager.inst().mapNow.entities[x][y].add(this);
    	
    	return true;
    	
    	
    	
    }
    
    boolean canMoveTo(int x, int y) { 
    	try{if(GameManager.inst().mapNow.game_map[x][y] != mapper.terrainType.FLOOR) return false;}
    	catch(Exception e){return false;}
    	

    	for(entity t : GameManager.inst().mapNow.entities[x][y]) {

            if(t instanceof CantStepOn) {
                if(t == this) continue;


                if(this instanceof Monster && t instanceof Monster) return false;
                
    			((CantStepOn)t).Collide(this);
    			return false;
    		}
           
    		if(t instanceof StepOn) {
    			((StepOn)t).Stepon(this);
    		}
    	}
    	return true;
    }
    
    abstract boolean getItem(entity i);
}

class Player extends Character implements CantStepOn { 
    int mana;
    int maxMana;
    int experience;

    public char getAnnotator(){
        return '@';
    }
    
    void TurnMovement() {}
    
    boolean getItem(entity i) {
    	GameManager.inst().playerData.addItem(((Item)i).item_name);
    	return true;
    }

    @Override
    public void Collide(Character mover) {
        int damage = Math.max(0, mover.attack - this.armor);
        this.health -= damage;
        
        logger.AddLog("플레이어가 " + mover.name + "에게 " + damage + "의 피해를 입었습니다!");
    }
}
class Monster extends Character implements CantStepOn {

    String item_held;
    int exp;
    
    public enum status{
    	SLEEP, WANDER, AGGRO
    }
    
    status st;
    pathfinder.Position tempPos;
    int RandomPosCounter = 0;

    public char getAnnotator(){
        if(name == null || !GameManager.inst().monsters.containsKey(name)) return 'M';
        return GameManager.inst().monsters.get(name).map_annotator;
    }

    public void Collide(Character mover){
    	if(mover instanceof Player) {
            int damage = Math.max(mover.attack - armor, 0);
            health -= damage;
            logger.AddLog(name+ "이/가 " + mover.name+"에(게) " + damage + "의 피해를 입었습니다!");
        }
    }
    
    void TurnMovement() {
    	enemyAI.process(this, GameManager.inst().monsters, GameManager.inst().mapNow.rand);
    }
    
    public void attackTarget(Character target) {
        if(target instanceof CantStepOn) {
            logger.AddLog(this.name + "이(가) 공격을 시도합니다!");
            ((CantStepOn) target).Collide(this);
        }
    }
    
    boolean getItem(entity e) {
    	if(item_held == null) {
    		item_held = ((Item)e).item_name;
    		return true;
    	}
    	return false;
    }
}

abstract class StageObject extends entity implements haveAnnotator{

}

class Item extends StageObject implements StepOn{
    String item_name;

    public char getAnnotator(){
        return GameManager.inst().items.get(item_name).map_annotator;
    }

    public void Stepon(Character mover){
        if(mover.getItem(this)) {
        	logger.AddLog(mover.name+"이/가 "+item_name+"을/를 주웠습니다.");
        	GameManager.inst().mapNow.entities[x][y].remove(this);
        }
    }
}

class Stair extends StageObject implements StepOn{
    public char getAnnotator(){
        return '>';
    }

    public void Stepon(Character mover){
        if(mover instanceof Player) {
        	GameManager.inst().nextFloor();
        	
        }
        
    }
}


