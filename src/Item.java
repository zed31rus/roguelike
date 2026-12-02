public class Item {
    public ItemType type;
    public int x;
    public int y;

    public Item(ItemType type) {
        this.type = type;
    }

    public String use(Player p) {
        switch (type) {
            case SMALL_POTION:
                p.heal(10);
                return "Малое зелье: +10 HP";
            case BIG_POTION:
                p.heal(25);
                return "Большое зелье: +25 HP";
            case BREAD:
                p.heal(5);
                return "Вы съели хлеб: +5 HP";
            case SWORD:
                p.attack += 2;
                return "Меч: атака +2";
            case AXE:
                p.attack += 3;
                return "Топор: атака +3";
            case SHIELD:
                p.defense += 1;
                return "Щит: защита +1";
            case ARMOR:
                p.defense += 2;
                return "Броня: защита +2";
            case AMULET:
                p.maxHp += 5;
                p.heal(5);
                return "Амулет: максимум HP +5";
            default:
                return "";
        }
    }
}
