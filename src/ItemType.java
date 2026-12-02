public enum ItemType {
    SMALL_POTION("Малое зелье"),
    BIG_POTION("Большое зелье"),
    BREAD("Хлеб"),
    SWORD("Меч"),
    AXE("Топор"),
    SHIELD("Щит"),
    ARMOR("Броня"),
    AMULET("Амулет жизни");

    public final String title;

    ItemType(String title) {
        this.title = title;
    }
}
