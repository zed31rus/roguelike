import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Random;

public class GameMap {
    public static final int WIDTH = 40;
    public static final int HEIGHT = 18;

    private char[][] tiles = new char[HEIGHT][WIDTH];
    private List<int[]> rooms = new ArrayList<>();
    private Random random = new Random();

    public GameMap() {
        do {
            generate();
        } while (rooms.size() < 3 || !isConnected());
    }

    private void generate() {
        rooms.clear();
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                tiles[y][x] = '#';
            }
        }

        for (int i = 0; i < 30; i++) {
            int w = 4 + random.nextInt(6);
            int h = 3 + random.nextInt(4);
            int x = 1 + random.nextInt(WIDTH - w - 1);
            int y = 1 + random.nextInt(HEIGHT - h - 1);

            if (overlapsOtherRoom(x, y, w, h)) {
                continue;
            }

            for (int yy = y; yy < y + h; yy++) {
                for (int xx = x; xx < x + w; xx++) {
                    tiles[yy][xx] = '.';
                }
            }

            if (!rooms.isEmpty()) {
                int[] prev = getRoomCenter(rooms.size() - 1);
                carveCorridor(prev[0], prev[1], x + w / 2, y + h / 2);
            }
            rooms.add(new int[]{x, y, w, h});
        }

        if (rooms.size() >= 3) {
            int[] last = getRoomCenter(rooms.size() - 1);
            tiles[last[1]][last[0]] = '>';
        }
    }

    private boolean overlapsOtherRoom(int x, int y, int w, int h) {
        for (int[] r : rooms) {
            if (x < r[0] + r[2] + 1 && x + w + 1 > r[0] && y < r[1] + r[3] + 1 && y + h + 1 > r[1]) {
                return true;
            }
        }
        return false;
    }

    private void carveCorridor(int x1, int y1, int x2, int y2) {
        int x = x1;
        int y = y1;
        while (x != x2) {
            tiles[y][x] = '.';
            x += Integer.compare(x2, x);
        }
        while (y != y2) {
            tiles[y][x] = '.';
            y += Integer.compare(y2, y);
        }
        tiles[y][x] = '.';
    }

    private boolean isConnected() {
        boolean[][] visited = new boolean[HEIGHT][WIDTH];
        Queue<int[]> queue = new ArrayDeque<>();
        int[] start = getRoomCenter(0);
        queue.add(start);
        visited[start[1]][start[0]] = true;

        int reached = 0;
        int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!queue.isEmpty()) {
            int[] cell = queue.poll();
            reached++;
            for (int[] d : directions) {
                int nx = cell[0] + d[0];
                int ny = cell[1] + d[1];
                if (isWalkable(nx, ny) && !visited[ny][nx]) {
                    visited[ny][nx] = true;
                    queue.add(new int[]{nx, ny});
                }
            }
        }
        return reached == countFloor();
    }

    private int countFloor() {
        int count = 0;
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                if (tiles[y][x] != '#') {
                    count++;
                }
            }
        }
        return count;
    }

    public boolean isWalkable(int x, int y) {
        if (x < 0 || y < 0 || x >= WIDTH || y >= HEIGHT) {
            return false;
        }
        return tiles[y][x] != '#';
    }

    public char getTile(int x, int y) {
        return tiles[y][x];
    }

    public int getRoomCount() {
        return rooms.size();
    }

    public int[] getRoomCenter(int index) {
        int[] r = rooms.get(index);
        return new int[]{r[0] + r[2] / 2, r[1] + r[3] / 2};
    }

    public int[] getRandomPointInRoom(int index) {
        int[] r = rooms.get(index);
        return new int[]{r[0] + random.nextInt(r[2]), r[1] + random.nextInt(r[3])};
    }
}
