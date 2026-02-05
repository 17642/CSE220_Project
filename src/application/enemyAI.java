package application;

import java.util.Map;
import java.util.Random;

public class enemyAI {
    
    // 헬퍼: 현재 플레이어를 가져오는 메소드
    private static Player getPlayer() {
        for(entity k : GameManager.inst().mapNow.entities[GameManager.inst().playerData.x][GameManager.inst().playerData.y]) {
        	if(k instanceof Player) {
        		return (Player)k;
        	}
        }
        return null;
    }

    public static void process(Monster e, Map<String, monsterValue> mset, Random rand) {
        if(!mset.containsKey(e.name)) {
            System.out.println("ERROR: invalid value of Monster name key.");
            return;
        }

        monsterValue val = mset.get(e.name);
        Player player = getPlayer();
        
        if(player == null || !player.checkAlive()) return;

        switch(e.st) {
            case SLEEP:
                if(findTargetAtRange(e, 1)) {
                    e.st = Monster.status.AGGRO;
                }
                return;

            case WANDER:
                if(findTargetAtRange(e, val.find_range)) {
                    logger.AddLog(e.name + "이(가) 당신을 발견했습니다!");
                    e.st = Monster.status.AGGRO;
                    break;
                }

                pathfinder.Position curPos = new pathfinder.Position(e.x, e.y);
                
                if(e.tempPos == null || e.RandomPosCounter <= 0 || (e.tempPos.x == e.x && e.tempPos.y == e.y)) {
                    e.tempPos = GameManager.inst().mapNow.getRandomRoomPos();
                    e.RandomPosCounter = rand.nextInt(10, 30);
                } else {
                    pathfinder.Direction nextStep = pathfinder.FindNextStep(curPos, e.tempPos, GameManager.inst().mapNow.game_map);
                    
                    if(nextStep != null) {
                        e.MoveTo(e.x + nextStep.dx, e.y + nextStep.dy);
                    }
                    e.RandomPosCounter--;
                }
                return;

            case AGGRO:
                //if(!findTargetAtRange(e, (int)(val.find_range * 1.5))) {
                //     e.st = Monster.status.WANDER;
                //     return;
                //}
                break;
        }
        switch(val.ai_behavior) {
            case AGGRESSIVE:
                handleAggressive(e, player);
                break;
            case DEFENSIVE:
                handleDefensive(e, player);
                break;
            case PASSIVE:
                handlePassive(e, player);
                break;
        }
    }

    static void handleAggressive(Monster e, Player p) {
        double dist = getDistance(e, p);

        if(dist <= 1.5) {
            e.attackTarget(p);
        } else {
            moveToPlayer(e, p);
        }
    }

    static void handleDefensive(Monster e, Player p) {
        double dist = getDistance(e, p);

        if(dist < 3.0) {
            moveAwayFromPlayer(e, p);
        } else if (dist > 5.0) {
             moveToPlayer(e, p);
        } else {
        }
    }

    static void handlePassive(Monster e, Player p) {
        moveAwayFromPlayer(e, p);
    }

    static boolean findTargetAtRange(Monster e, int range) {
        Player p = getPlayer();
        if(p == null) return false;
        
        double dist = getDistance(e, p);
        return dist <= range;
    }
    
    static double getDistance(entity e1, entity e2) {
        return Math.sqrt(Math.pow(e1.x - e2.x, 2) + Math.pow(e1.y - e2.y, 2));
    }

    static void moveToPlayer(Monster e, Player p) {
        pathfinder.Position start = new pathfinder.Position(e.x, e.y);
        pathfinder.Position end = new pathfinder.Position(p.x, p.y);
        
        pathfinder.Direction dir = pathfinder.FindNextStep(start, end, GameManager.inst().mapNow.game_map);
        if(dir != null) {
            e.MoveTo(e.x + dir.dx, e.y + dir.dy);
        }
    }
    
    static void moveAwayFromPlayer(Monster e, Player p) {
        int dx = e.x - p.x;
        int dy = e.y - p.y;
        
        int stepX = Integer.compare(dx, 0); 
        int stepY = Integer.compare(dy, 0);
        
        int targetX = e.x + stepX;
        int targetY = e.y + stepY;
        
        if(!e.MoveTo(targetX, targetY)) {
            if(!e.MoveTo(targetX, e.y)) {
                e.MoveTo(e.x, targetY);
            }
        }
    }
}