//데이터 저장용 클래스
package application;
import java.util.List;

import  java.util.Map;

public class entityValues{

    String name;
    char map_annotator;

}

class monsterValue extends entityValues{
    int base_health;
    int base_attack;

    double health_growth;
    double attack_growth;
    
    double special_move_potential;
    
    int exp;
    double exp_growth;
    

    enum ai_type{
        PASSIVE, // 공격당했을 때 공격
        AGGRESSIVE, // 먼저 보면 공격
        DEFENSIVE // 접촉 시 도주(플레이어 방향의 가능한 반대 Direction으로 이동) 
    }

    ai_type ai_behavior;
    int find_range;

    static class special_ability{
        String name;
        String description;

        int level;
        int chance;
        int range;

        enum ability_type{
            DAMAGE,
            HEAL,
            DEBUFF
        }

        ability_type type;

        Map<String, String> additional_effects;
    }

    List<special_ability> abilities;
}

class itemValue extends entityValues{
    Map<String, String> additional_effects;
    String description;
    int range;
}