import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Game {
    private static final int MAX_LEVEL = 10;
    private static final int MAX_ITEMS = 9;
    private static final String SAVE_FILE = "save.txt";

    private KeyReader keys = new KeyReader();
    private Random random = new Random();

    private Player player = new Player();
    private GameMap map;
    private List<Enemy> enemies = new ArrayList<>();
    private List<Item> floorItems = new ArrayList<>();
    private List<String> log = new ArrayList<>();
    private int level = 1;
    private boolean running = true;

    public void start() {
        System.out.println("=== РОГАЛИК ===");
        startLevel();

        while (running) {
            draw();
            char key = Character.toLowerCase(keys.readKey());
            handleCommand(key);

            if (!player.isAlive()) {
                draw();
                System.out.println("Вы погибли на уровне " + level + ". Игра окончена.");
                running = false;
            }
        }
        keys.close();
    }

    private void startLevel() {
        map = new GameMap();
        enemies.clear();
        floorItems.clear();

        int[] start = map.getRoomCenter(0);
        player.x = start[0];
        player.y = start[1];

        for (int i = 0; i < 3 + level; i++) {
            int[] spot = findFreeSpot();
            Enemy enemy = createEnemy();
            enemy.x = spot[0];
            enemy.y = spot[1];
            enemies.add(enemy);
        }

        ItemType[] types = ItemType.values();
        for (int i = 0; i < 3; i++) {
            int[] spot = findFreeSpot();
            Item item = new Item(types[random.nextInt(types.length)]);
            item.x = spot[0];
            item.y = spot[1];
            floorItems.add(item);
        }
    }

    private Enemy createEnemy() {
        int typesCount = Math.min(5, 2 + (level - 1) / 2);
        int type = random.nextInt(typesCount);
        switch (type) {
            case 0:
                return new Rat(level);
            case 1:
                return new Bat(level);
            case 2:
                return new Goblin(level);
            case 3:
                return new Skeleton(level);
            default:
                return new Orc(level);
        }
    }

    private int[] findFreeSpot() {
        while (true) {
            int room = 1 + random.nextInt(map.getRoomCount() - 1);
            int[] spot = map.getRandomPointInRoom(room);
            if (map.getTile(spot[0], spot[1]) == '>') {
                continue;
            }
            if (enemyAt(spot[0], spot[1]) == null && itemAt(spot[0], spot[1]) == null) {
                return spot;
            }
        }
    }

    private void draw() {
        keys.clearScreen();
        for (int y = 0; y < GameMap.HEIGHT; y++) {
            StringBuilder line = new StringBuilder();
            for (int x = 0; x < GameMap.WIDTH; x++) {
                line.append(charAt(x, y));
            }
            System.out.println(line);
        }

        System.out.println("Уровень: " + level + "/" + MAX_LEVEL
                + " | HP: " + player.hp + "/" + player.maxHp
                + " | Атака: " + player.attack
                + " | Защита: " + player.defense
                + " | Предметов: " + player.inventory.size());

        for (String message : log) {
            System.out.println("> " + message);
        }
        log.clear();

        System.out.println("w/a/s/d - ходить, e - предмет, k - сохранить, l - загрузить, q - выход");
    }

    private char charAt(int x, int y) {
        if (player.x == x && player.y == y) {
            return player.symbol;
        }
        Enemy enemy = enemyAt(x, y);
        if (enemy != null) {
            return enemy.symbol;
        }
        if (itemAt(x, y) != null) {
            return '!';
        }
        return map.getTile(x, y);
    }

    private void handleCommand(char command) {
        boolean tookTurn = false;

        switch (command) {
            case 'w':
                tookTurn = movePlayer(0, -1);
                break;
            case 's':
                tookTurn = movePlayer(0, 1);
                break;
            case 'a':
                tookTurn = movePlayer(-1, 0);
                break;
            case 'd':
                tookTurn = movePlayer(1, 0);
                break;
            case 'e':
                tookTurn = useItem();
                break;
            case 'k':
                save();
                break;
            case 'l':
                load();
                break;
            case 'q':
                running = false;
                break;
            default:
                if (!Character.isWhitespace(command)) {
                    log.add("Неизвестная клавиша: " + command);
                }
        }

        if (tookTurn && running) {
            enemiesTurn();
        }
    }

    private boolean movePlayer(int dx, int dy) {
        int nx = player.x + dx;
        int ny = player.y + dy;

        if (!map.isWalkable(nx, ny)) {
            log.add("Там стена");
            return false;
        }

        Enemy enemy = enemyAt(nx, ny);
        if (enemy != null) {
            int damage = player.hit(enemy);
            log.add("Вы бьёте: " + enemy.name + " -" + damage + " HP");
            if (!enemy.isAlive()) {
                log.add(enemy.name + " побеждён!");
                enemies.remove(enemy);
            }
            return true;
        }

        player.x = nx;
        player.y = ny;
        pickUpItem();

        if (map.getTile(nx, ny) == '>') {
            nextLevel();
            return false;
        }
        return true;
    }

    private void pickUpItem() {
        Item item = itemAt(player.x, player.y);
        if (item != null) {
            if (player.inventory.size() >= MAX_ITEMS) {
                log.add("Инвентарь полон, " + item.type.title + " остался на полу");
                return;
            }
            floorItems.remove(item);
            player.inventory.add(item);
            log.add("Подобрано: " + item.type.title);
        }
    }

    private boolean useItem() {
        if (player.inventory.isEmpty()) {
            log.add("Инвентарь пуст");
            return false;
        }

        System.out.println("Инвентарь:");
        for (int i = 0; i < player.inventory.size(); i++) {
            System.out.println((i + 1) + ". " + player.inventory.get(i).type.title);
        }
        System.out.print("Нажмите номер предмета (другая клавиша - отмена): ");

        int number = keys.readKey() - '0';
        if (number < 1 || number > player.inventory.size()) {
            return false;
        }
        log.add(player.useItem(number - 1));
        return true;
    }

    private void enemiesTurn() {
        for (Enemy enemy : enemies) {
            String message = enemy.takeTurn(map, player, enemies);
            if (message != null) {
                log.add(message);
            }
        }
    }

    private void nextLevel() {
        if (level == MAX_LEVEL) {
            System.out.println("\nВы прошли все " + MAX_LEVEL + " уровней. ПОБЕДА!");
            running = false;
            return;
        }
        level++;
        player.heal(5);
        startLevel();
        log.add("Вы спустились на уровень " + level);
    }

    private Enemy enemyAt(int x, int y) {
        for (Enemy enemy : enemies) {
            if (enemy.x == x && enemy.y == y) {
                return enemy;
            }
        }
        return null;
    }

    private Item itemAt(int x, int y) {
        for (Item item : floorItems) {
            if (item.x == x && item.y == y) {
                return item;
            }
        }
        return null;
    }

    private void save() {
        try {
            List<String> lines = new ArrayList<>();
            lines.add(String.valueOf(level));
            lines.add(player.hp + " " + player.maxHp + " " + player.attack + " " + player.defense);
            for (Item item : player.inventory) {
                lines.add(item.type.name());
            }
            Files.write(Paths.get(SAVE_FILE), lines);
            log.add("Игра сохранена");
        } catch (IOException e) {
            log.add("Ошибка сохранения: " + e.getMessage());
        }
    }

    private void load() {
        try {
            List<String> lines = Files.readAllLines(Paths.get(SAVE_FILE));
            int loadedLevel = Integer.parseInt(lines.get(0));
            String[] stats = lines.get(1).split(" ");

            Player loaded = new Player();
            loaded.hp = Integer.parseInt(stats[0]);
            loaded.maxHp = Integer.parseInt(stats[1]);
            loaded.attack = Integer.parseInt(stats[2]);
            loaded.defense = Integer.parseInt(stats[3]);
            for (int i = 2; i < lines.size(); i++) {
                loaded.inventory.add(new Item(ItemType.valueOf(lines.get(i))));
            }

            player = loaded;
            level = loadedLevel;
            startLevel();
            log.add("Игра загружена");
        } catch (IOException | RuntimeException e) {
            log.add("Не удалось загрузить: " + e.getMessage());
        }
    }
}
