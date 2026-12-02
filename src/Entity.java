import java.util.Random;

public abstract class Entity {
    protected static final Random random = new Random();

    public String name;
    public char symbol;
    public int hp;
    public int maxHp;
    public int attack;
    public int defense;
    public int x;
    public int y;

    public Entity(String name, char symbol, int hp, int attack, int defense) {
        this.name = name;
        this.symbol = symbol;
        this.hp = hp;
        this.maxHp = hp;
        this.attack = attack;
        this.defense = defense;
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public int hit(Entity target) {
        int bonus = random.nextInt(Config.get("damage.random", 3) + 1);
        int damage = attack - target.defense + bonus;
        int minDamage = Config.get("damage.min", 1);
        if (damage < minDamage) {
            damage = minDamage;
        }
        target.hp -= damage;
        if (target.hp < 0) {
            target.hp = 0;
        }
        return damage;
    }

    public boolean isNextTo(Entity other) {
        return distanceTo(other) == 1;
    }

    public int distanceTo(Entity other) {
        return Math.abs(x - other.x) + Math.abs(y - other.y);
    }
}
