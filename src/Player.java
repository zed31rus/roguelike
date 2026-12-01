import java.util.ArrayList;
import java.util.List;

public class Player extends Entity {
    public List<Item> inventory = new ArrayList<>();

    public Player() {
        super("Герой", '@',
                Config.get("player.hp", 30),
                Config.get("player.attack", 5),
                Config.get("player.defense", 1));
    }

    public void heal(int amount) {
        hp = Math.min(maxHp, hp + amount);
    }

    public String useItem(int index) {
        if (index < 0 || index >= inventory.size()) {
            return "Нет такого предмета";
        }
        Item item = inventory.remove(index);
        return item.use(this);
    }
}
