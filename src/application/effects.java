package application;


public abstract class effects{
    String name;//Dummy

    int value;

    
    public effects(String name, int value){
        this.name = name;
        this.value = value;
    }

    public abstract void applyEffect(entity target, entity source);
    public abstract boolean canApply(entity target, entity source);
}

class healthEffect extends effects{
    public healthEffect(String name, int value){
        super(name, value);
    }

    @Override
    public void applyEffect(entity target, entity source){
        if(target instanceof Character){
            Character c = (Character) target;
            c.health += value;
            if(c.health > c.maxHealth){
                c.health = c.maxHealth;
            }
            if(c.health < 0){
                c.health = 0;
            }
        }
    }

    @Override
    public boolean canApply(entity target, entity source){
        return target instanceof Character;
    }
}

class damageEffect extends effects{
    public damageEffect(String name, int value){
        super(name, value);
    }

    @Override
    public void applyEffect(entity target, entity source){
        if(target instanceof Character){
            Character c = (Character) target;
            c.health -= (value - c.armor);
            if(c.health < 0){
                c.health = 0;
            }
        }
    }

    @Override
    public boolean canApply(entity target, entity source){
        return target instanceof Character;
    }
}

class manaEffect extends effects{
    public manaEffect(String name, int value){
        super(name, value);
    }

    @Override
    public void applyEffect(entity target, entity source){
        if(target instanceof Player){
            Player p = (Player) target;
            p.mana += value;
            if(p.mana > p.maxMana){
                p.mana = p.maxMana;
            }
            if(p.mana < 0){
                p.mana = 0;
            }
        }
    }

    @Override
    public boolean canApply(entity target, entity source){
        return target instanceof Player && ((Player)target).mana + value >= 0;
    }
}

abstract class utilityEffect extends effects{
    public utilityEffect(String name, int value){
        super(name, value);
    }

    public boolean canApply(entity target, entity source){
        return true;
    }
}

abstract class buffEffect extends effects{
    int duration;
    effects effect;

    public buffEffect(String name, int value, int duration, effects effect){
        super(name, value);
        this.duration = duration;
        this.effect = effect;
    }

    public boolean canApply(entity target, entity source){
        return target instanceof Character;
    }
}