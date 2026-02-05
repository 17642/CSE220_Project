
package application;

import java.util.List;

public final class mapData{
    public String MAP_NAME;

    public int MAP_WIDTH;
    public int MAP_HEIGHT;

    public int MAX_ROOMS;
    public int MIN_ROOMS;

    public int MIN_ROOM_SIZE;
    public int MAX_ROOM_SIZE;

    public int EXTRA_CONNECTIONS;

    public int NUM_MONSTERS;
    public int NUM_ITEMS; 

    public double ROOM_DENSITY;
    public double MONSTER_DENSITY;
    public double ITEM_DENSITY;

    public int RECURSIVE_COUNT;
    
    public int TURN_PER_FLOOR;

    public Direction direction;

    public int MAX_FLOOR;//Stage Number;

    public List<MonsterData> monster_data; // create Spawn table
    public List<ItemData> item_data;

    public enum Direction{
    ASCEND_FROM_1F,
    DESCEND_FROM_B1F;

        public String getFloorString(int floor){
            if(this == ASCEND_FROM_1F){
                return floor+"F";
            }else{
                return "B"+floor+"F";
            }
        }   
    }   

}



abstract class EntityData{
    public String target_name;

    public int max_floor;
    public int min_floor;

    public int spawn_chance;

}

class MonsterData extends EntityData{
    public int min_level;
    public int max_level;

    public List<ItemData> item_drops;
}

class ItemData extends EntityData{
    public int min_value;
    public int max_value;
}