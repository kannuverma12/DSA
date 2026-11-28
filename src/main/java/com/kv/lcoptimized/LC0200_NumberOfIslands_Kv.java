package com.kv.lcoptimized;

import java.util.ArrayDeque;
import java.util.Deque;

public class LC0200_NumberOfIslands_Kv {
    public static void main(String[] args) {
        
    }

    public static int findNumberOfIslands(char[][] grid) {
        int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        if(grid == null || grid.length == 0) return 0;
        
        int m = grid.length;
        int n = grid[0].length;
        int count = 0;
        for(int r=0; r<m; r++) {
            for(int c=0; c<n; c++) {
                if(grid[r][c] == '1') {
                    count++;
                    grid[r][c] = '0';
                    Deque<int[]> q = new ArrayDeque<>();
                    q.offer(new int[]{r,c });
                    while(!q.isEmpty()) {
                        int[] cell = q.poll();
                        for(int[] d: DIRS) {
                            int x = cell[0] + d[0];
                            int y = cell[1] + d[1];
                            
                            if(x>=0 && x<m && y>=0 && y<n && grid[x][y]=='1') {
                                grid[x][y] = '0';
                                q.offer(new int[]{x,y});
                            }

                        }
                    }
                }
            }
        }

        
        return count;
    }
}
