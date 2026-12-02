import java.util.List;

class Rat extends Enemy {
    Rat(int level) {
        super("Крыса", 'r', 6, 2, 0, level);
    }

    protected void move(GameMap map, Player player, List<Enemy> enemies) {
        moveRandomly(map, player, enemies);
    }
}

class Bat extends Enemy {
    Bat(int level) {
        super("Летучая мышь", 'b', 5, 3, 0, level);
    }

    protected void move(GameMap map, Player player, List<Enemy> enemies) {
        moveRandomly(map, player, enemies);
        moveRandomly(map, player, enemies);
    }
}

class Goblin extends Enemy {
    Goblin(int level) {
        super("Гоблин", 'g', 10, 4, 1, level);
    }

    protected void move(GameMap map, Player player, List<Enemy> enemies) {
        if (distanceTo(player) <= 6) {
            moveToward(map, player, enemies);
        } else {
            moveRandomly(map, player, enemies);
        }
    }
}

class Skeleton extends Enemy {
    Skeleton(int level) {
        super("Скелет", 's', 14, 5, 2, level);
    }

    protected void move(GameMap map, Player player, List<Enemy> enemies) {
        moveToward(map, player, enemies);
    }
}

class Orc extends Enemy {
    private boolean canMove = true;

    Orc(int level) {
        super("Орк", 'O', 25, 7, 3, level);
    }

    protected void move(GameMap map, Player player, List<Enemy> enemies) {
        if (canMove) {
            moveToward(map, player, enemies);
        }
        canMove = !canMove;
    }
}
