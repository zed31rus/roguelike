import java.util.List;

public abstract class Enemy extends Entity {
    public Enemy(String name, char symbol, int hp, int attack, int defense, int level) {
        super(name, symbol,
                hp + Config.get("enemy.hpPerLevel", 2) * (level - 1),
                attack + (level - 1) / Config.get("enemy.levelsPerAttack", 3),
                defense);
    }

    public String takeTurn(GameMap map, Player player, List<Enemy> enemies) {
        if (isNextTo(player)) {
            int damage = hit(player);
            return name + " бьёт вас: -" + damage + " HP";
        }
        move(map, player, enemies);
        return null;
    }

    protected abstract void move(GameMap map, Player player, List<Enemy> enemies);

    protected boolean tryMove(int dx, int dy, GameMap map, Player player, List<Enemy> enemies) {
        int nx = x + dx;
        int ny = y + dy;
        if (!map.isWalkable(nx, ny)) {
            return false;
        }
        if (nx == player.x && ny == player.y) {
            return false;
        }
        for (Enemy other : enemies) {
            if (other != this && other.x == nx && other.y == ny) {
                return false;
            }
        }
        x = nx;
        y = ny;
        return true;
    }

    protected void moveRandomly(GameMap map, Player player, List<Enemy> enemies) {
        int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        int[] d = directions[random.nextInt(4)];
        tryMove(d[0], d[1], map, player, enemies);
    }

    protected void moveToward(GameMap map, Player player, List<Enemy> enemies) {
        int dx = Integer.compare(player.x, x);
        int dy = Integer.compare(player.y, y);
        if (Math.abs(player.x - x) >= Math.abs(player.y - y)) {
            if (!tryMove(dx, 0, map, player, enemies)) {
                tryMove(0, dy, map, player, enemies);
            }
        } else {
            if (!tryMove(0, dy, map, player, enemies)) {
                tryMove(dx, 0, map, player, enemies);
            }
        }
    }
}
