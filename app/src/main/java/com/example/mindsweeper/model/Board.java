package com.example.mindsweeper.model;

import android.util.Log;

import java.util.Random;
import java.util.LinkedList;
import java.util.Queue;


public class Board {
    private Cell[][] grid;
    private int rows, cols, totalMines;
    private int revealedCells;
    private boolean gameOver;
    private boolean gameWon;

    public Board(int rows, int cols, int mines) {
        this.rows = rows;
        this.cols = cols;
        this.totalMines = mines;
        this.revealedCells = 0;
        this.gameOver = false;
        this.gameWon = false;

        // 1. 初始化棋盘
        initializeBoard();

        // 2. 保证埋够数量的雷
        placeMinesGuaranteed();

        // 3. 计算相邻地雷数
        calculateAdjacentMines();

        // 4. 打印验证信息
        printDebugInfo();
    }

    private void initializeBoard() {
        grid = new Cell[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                grid[i][j] = new Cell(i, j);
            }
        }
    }

    private void placeMinesGuaranteed() {
        Random random = new Random();
        int minesPlaced = 0;
        int attempts = 0;

        // 先检查地雷数量是否合理
        int maxMines = rows * cols - 1; // 至少要留一个空位
        if (totalMines > maxMines) {
            totalMines = maxMines;
            System.out.println("地雷数太多，调整为: " + totalMines);
        }

        // 确保地雷数大于0
        if (totalMines <= 0) {
            totalMines = 1;
            System.out.println("地雷数太少，调整为: " + totalMines);
        }

        System.out.println("开始埋雷，目标: " + totalMines + " 个");

        // 简单直接的算法：随机位置，如果没雷就埋雷，计数器加1
        while (minesPlaced < totalMines) {
            int x = random.nextInt(rows);
            int y = random.nextInt(cols);

            if (!grid[x][y].isMine()) {
                grid[x][y].setMine(true);
                minesPlaced++;

                // 每埋10个雷输出一次进度
                if (minesPlaced % 10 == 0 || minesPlaced == totalMines) {
                    System.out.println("已埋雷: " + minesPlaced + "/" + totalMines);
                }
            }

            attempts++;

            // 安全保护：如果尝试次数过多，强制退出循环
            if (attempts > rows * cols * 5) {
                System.err.println("警告：尝试次数过多，可能无法埋够所有地雷");
                break;
            }
        }

        System.out.println("埋雷完成，实际埋了: " + minesPlaced + " 个，尝试次数: " + attempts);
    }

    private void calculateAdjacentMines() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (!grid[i][j].isMine()) {
                    int mines = countAdjacentMines(i, j);
                    grid[i][j].setAdjacentMines(mines);
                }
            }
        }
    }

    private int countAdjacentMines(int x, int y) {
        int count = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) continue;

                int newX = x + dx;
                int newY = y + dy;

                if (isValidPosition(newX, newY) && grid[newX][newY].isMine()) {
                    count++;
                }
            }
        }
        return count;
    }

    public void revealCell(int x, int y) {
        if (!isValidPosition(x, y) || gameOver || gameWon) return;

        Cell cell = grid[x][y];
        if (cell.isRevealed() || cell.isFlagged()) return;

        cell.setRevealed(true);
        revealedCells++;

        if (cell.isMine()) {
            gameOver = true;
            return;
        }

        // 如果相邻雷数为0，展开周围
        if (cell.getAdjacentMines() == 0) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (dx == 0 && dy == 0) continue;

                    int newX = x + dx;
                    int newY = y + dy;

                    if (isValidPosition(newX, newY) && !grid[newX][newY].isRevealed()) {
                        revealCell(newX, newY);
                    }
                }
            }
        }

        // 检查是否获胜
        checkWin();
    }

    private void checkWin() {
        int safeCells = rows * cols - totalMines;
        if (revealedCells == safeCells) {
            gameWon = true;
            System.out.println("恭喜获胜！");
        }
    }

    public void toggleFlag(int x, int y) {
        if (!isValidPosition(x, y) || gameOver || gameWon) return;

        Cell cell = grid[x][y];
        if (cell.isRevealed()) return;

        if (!cell.isFlagged()) {
            cell.setFlagged(true);
        } else {
            cell.setFlagged(false);
        }
    }

    public boolean isValidPosition(int x, int y) {
        return x >= 0 && x < rows && y >= 0 && y < cols;
    }

    private void printDebugInfo() {
        int actualMines = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (grid[i][j].isMine()) actualMines++;
            }
        }

        System.out.println("=== 棋盘信息 ===");
        System.out.println("尺寸: " + rows + "x" + cols);
        System.out.println("目标地雷数: " + totalMines);
        System.out.println("实际地雷数: " + actualMines);
        System.out.println("=================");

        if (actualMines != totalMines) {
            System.err.println("警告：地雷数量不正确！");
        }
    }

    // ============ Getter 方法 ============
    public Cell[][] getGrid() { return grid; }
    public int getRows() { return rows; }
    public int getCols() { return cols; }
    public int getTotalMines() { return totalMines; }
    public boolean isGameOver() { return gameOver; }
    public boolean isGameWon() { return gameWon; }
    public int getRevealedCells() { return revealedCells; }

    // 计算剩余雷数
    public int getRemainingMines() {
        int flags = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (grid[i][j].isFlagged()) flags++;
            }
        }
        return totalMines - flags;
    }
}