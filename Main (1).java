import java.io.*;
import java.util.*;

public class Main {
    static class State implements Comparable<State> {
        int time, r, c, oxy, mask;

        State(int time, int r, int c, int oxy, int mask) {
            this.time = time;
            this.r = r;
            this.c = c;
            this.oxy = oxy;
            this.mask = mask;
        }

        @Override
        public int compareTo(State other) {
            return Integer.compare(this.time, other.time);
        }
    }

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String line;
        while ((line = br.readLine()) != null && line.trim().isEmpty()) {
            // skip empty lines
        }
        if (line == null) return;

        StringTokenizer st = new StringTokenizer(line);
        int n = Integer.parseInt(st.nextToken());
        int m = Integer.parseInt(st.nextToken());
        int b = Integer.parseInt(st.nextToken());
        int k = Integer.parseInt(st.nextToken());

        char[][] grid = new char[n][m];
        int sr = -1, sc = -1;

        for (int i = 0; i < n; i++) {
            String rowStr = br.readLine();
            while (rowStr != null && rowStr.trim().isEmpty()) {
                rowStr = br.readLine();
            }
            rowStr = rowStr.trim();
            for (int j = 0; j < m; j++) {
                grid[i][j] = rowStr.charAt(j);
                if (grid[i][j] == 'S') {
                    sr = i;
                    sc = j;
                }
            }
        }

        if (sr == -1) {
            System.out.println(-1);
            return;
        }

        int maxMask = 1 << k;
        int INF = 1_000_000_000;
        int[][][][] dist = new int[n][m][b + 1][maxMask];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                for (int o = 0; o <= b; o++) {
                    Arrays.fill(dist[i][j][o], INF);
                }
            }
        }

        PriorityQueue<State> pq = new PriorityQueue<>();
        dist[sr][sc][b][0] = 0;
        pq.offer(new State(0, sr, sc, b, 0));

        int[] dr = {-1, 1, 0, 0};
        int[] dc = {0, 0, -1, 1};

        while (!pq.isEmpty()) {
            State cur = pq.poll();

            if (cur.time > dist[cur.r][cur.c][cur.oxy][cur.mask]) {
                continue;
            }

            for (int d = 0; d < 4; d++) {
                int nr = cur.r + dr[d];
                int nc = cur.c + dc[d];

                if (nr < 0 || nr >= n || nc < 0 || nc >= m) {
                    continue;
                }

                char ch = grid[nr][nc];
                if (ch == '#') {
                    continue;
                }

                // Check if cell is one of the first K gates ('A' to 'A' + k - 1)
                if (ch >= 'A' && ch < 'A' + k) {
                    int gateIdx = ch - 'A';
                    if ((cur.mask & (1 << gateIdx)) == 0) {
                        continue;
                    }
                }

                int moveCost = 1;
                int nextOxy = cur.oxy;
                int nextMask = cur.mask;

                if (ch == 'M') {
                    moveCost = 3;
                } else if (ch == 'F') {
                    if (cur.oxy < 1) {
                        continue;
                    }
                    moveCost = 2;
                    nextOxy = cur.oxy - 1;
                } else if (ch == 'O') {
                    moveCost = 1;
                    nextOxy = b;
                } else if (ch >= 'a' && ch < 'a' + k) {
                    moveCost = 1;
                    int switchIdx = ch - 'a';
                    nextMask = cur.mask | (1 << switchIdx);
                } else if (ch == 'X') {
                    System.out.println(cur.time + 1);
                    return;
                } else {
                    // '.', 'S', or unused letters outside first K pairs
                    moveCost = 1;
                }

                int nextTime = cur.time + moveCost;
                if (nextTime < dist[nr][nc][nextOxy][nextMask]) {
                    dist[nr][nc][nextOxy][nextMask] = nextTime;
                    pq.offer(new State(nextTime, nr, nc, nextOxy, nextMask));
                }
            }
        }

        System.out.println(-1);
    }
}
