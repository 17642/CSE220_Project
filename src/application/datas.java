//This will Contain eh...some datas.
package application;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

public class datas{


    mapData[] map_data;
    monsterValue[] monster_value;
    itemValue[] item_value;
    effects[] effect;

    public datas() {
    	
    	healthEffect potion_effect = new healthEffect("potion_effect",30);
    	damageEffect stone_effect = new damageEffect("stone_effect", 5);
    	
    	itemValue potion = new itemValue();
    	potion.description = "small Potion. heals 30 HP";
    	potion.map_annotator = '&';
    	potion.additional_effects = new HashMap<>();
    	potion.additional_effects.put("potion_effect","user");
    	potion.name = "potion";
    	potion.range = 0;
    	
    	itemValue stone = new itemValue();
    	stone.description = "stone. deals 5 HP. have 3 range";
    	stone.map_annotator = '*';
    	stone.range = 3;
    	stone.additional_effects = new HashMap<>();
    	stone.additional_effects.put("stone_effect", "target");
    	stone.name = "stone";
    	
    	
    	
    	monsterValue slime = new monsterValue();
    	slime.name = "Slime";
    	slime.ai_behavior = monsterValue.ai_type.AGGRESSIVE;
    	slime.find_range = 2;
    	slime.map_annotator = 's';
    	slime.base_health = 23;
    	slime.base_attack = 2;
    	slime.health_growth = 3;
    	slime.attack_growth = 1.5;
    	slime.special_move_potential = 0;
    	slime.abilities = null;
    	slime.exp = 5;
    	slime.exp_growth = 1;
    	
    	damageEffect bash_effect = new damageEffect("bash_effect",15);
    	
    	monsterValue.special_ability bash = new monsterValue.special_ability();
    	bash.chance = 1;
    	bash.description = "Bash. deals 15 damage.";
    	bash.level = 3;
    	bash.name = "bash_goblin";
    	bash.type = monsterValue.special_ability.ability_type.DAMAGE;
    	bash.additional_effects = new HashMap<>();
    	bash.range = 2;
    	
    	bash.additional_effects.put("bash_effect", "target");//effect, target
    	
    	monsterValue goblin = new monsterValue();
    	goblin.base_health = 60;
    	goblin.base_attack = 5;
    	goblin.health_growth = 5;
    	goblin.attack_growth = 2;
    	goblin.find_range = 3;
    	goblin.map_annotator = 'g';
    	goblin.name = "Goblin";
    	goblin.special_move_potential = 0.3;
    	goblin.ai_behavior = monsterValue.ai_type.AGGRESSIVE;
    	goblin.abilities = new ArrayList<>();
    	goblin.abilities.add(bash);
    	goblin.exp = 10;
    	goblin.exp_growth = 2;
    	
    	ItemData potion_cmap = new ItemData();
    	potion_cmap.max_floor = 4;
    	potion_cmap.min_floor = 2;
    	potion_cmap.max_value = 1;
    	potion_cmap.min_value = 1;
    	potion_cmap.spawn_chance = 10;
    	potion_cmap.target_name = "potion";
    	
    	MonsterData goblin_cmap = new MonsterData();
    	goblin_cmap.spawn_chance = 10;
    	goblin_cmap.max_floor = 5;
    	goblin_cmap.min_floor = 2;
    	goblin_cmap.item_drops = new ArrayList<>();
    	goblin_cmap.item_drops.add(potion_cmap);
    	goblin_cmap.max_level = 5;
    	goblin_cmap.min_level = 2;
    	goblin_cmap.target_name = "Goblin";
    	
    	MonsterData slime_cmap = new MonsterData();
    	slime_cmap.spawn_chance = 5;
    	slime_cmap.max_floor = 4;
    	slime_cmap.min_floor = 1;
    	slime_cmap.item_drops = null;
    	slime_cmap.max_level = 4;
    	slime_cmap.min_level = 1;
    	slime_cmap.target_name = "Slime";
    	
    	ItemData stone_cmap = new ItemData();
    	stone_cmap.max_floor = 2;
    	stone_cmap.min_floor = 1;
    	stone_cmap.max_value = 1;
    	stone_cmap.min_value = 1;
    	stone_cmap.spawn_chance = 5;
    	stone_cmap.target_name = "stone";
    	
    	
    	
        mapData cur_map = new mapData();
        cur_map.direction = mapData.Direction.DESCEND_FROM_B1F;
        cur_map.MAX_FLOOR = 5;
        cur_map.MAX_ROOMS = 6;
        cur_map.MIN_ROOMS = 4;
        cur_map.MAX_ROOM_SIZE = 40;
        cur_map.MIN_ROOM_SIZE = 6;
        cur_map.NUM_MONSTERS = 15;
        cur_map.NUM_ITEMS = 13;
        cur_map.RECURSIVE_COUNT = 3;
        cur_map.ITEM_DENSITY = 0.7;
        cur_map.MONSTER_DENSITY = 0.9;
        cur_map.ROOM_DENSITY = 0.6;
        cur_map.MAP_HEIGHT = 50;
        cur_map.MAP_WIDTH = 50;
        cur_map.EXTRA_CONNECTIONS = 2;
        cur_map.MAP_NAME = "Test Map";
        cur_map.monster_data = new ArrayList<>();
        cur_map.item_data = new ArrayList<>();
        
        cur_map.monster_data.add(goblin_cmap);
        cur_map.monster_data.add(slime_cmap);
        cur_map.item_data.add(potion_cmap);
        cur_map.item_data.add(stone_cmap);
        
        cur_map.TURN_PER_FLOOR = 50;
        
        
        
        
        map_data = new mapData[1];
        map_data[0] = cur_map;
        
        monster_value = new monsterValue[2];
        monster_value[0] = slime;
        monster_value[1] = goblin;
        
        item_value = new itemValue[2];
        item_value[0] = potion;
        item_value[1] = stone;
        
        effect = new effects[3];
        effect[0] = bash_effect;
        effect[1] = potion_effect;
        effect[2] = stone_effect;
        
        
    }

    public boolean return_game_data(List<mapData> mapDataList, Map<String, monsterValue> monsterData, Map<String, itemValue> itemData, Map<String, effects> effectData){ //참조를 통해 게임 데이터 반환


        monsterData.clear();
        itemData.clear();
        mapDataList.clear();
        effectData.clear();

        for(mapData md : map_data){
            mapDataList.add(md);
        }

        for(monsterValue mv : monster_value){
            monsterData.put(mv.name, mv);
        }

        for(itemValue iv : item_value){
            itemData.put(iv.name, iv);
        }
        
        for(effects ev : effect) {
        	effectData.put(ev.name, ev);
        }

        return true;

    }



}