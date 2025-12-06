package com.example.mindsweeper.model;

public class Cell {
    private int x, y;
    private boolean isMine;
    private boolean isRevealed;
    private boolean isFlagged;
    private boolean isQuestion;
    private int adjacentMines;

    public Cell(int x, int y) {
        this.x = x;
        this.y = y;
        this.isMine = false;
        this.isRevealed = false;
        this.isFlagged = false;
        this.isQuestion = false;
        this.adjacentMines = 0;
    }

    // Getter & Setter 方法
    public int getX() { return x; }
    public int getY() { return y; }

    public boolean isMine() { return isMine; }
    public void setMine(boolean mine) { isMine = mine; }

    public boolean isRevealed() { return isRevealed; }
    public void setRevealed(boolean revealed) { isRevealed = revealed; }

    public boolean isFlagged() { return isFlagged; }
    public void setFlagged(boolean flagged) { isFlagged = flagged; }

    public boolean isQuestion() { return isQuestion; }
    public void setQuestion(boolean question) { isQuestion = question; }

    public int getAdjacentMines() { return adjacentMines; }
    public void setAdjacentMines(int adjacentMines) { this.adjacentMines = adjacentMines; }

    public void incrementAdjacentMines() { this.adjacentMines++; }
}
