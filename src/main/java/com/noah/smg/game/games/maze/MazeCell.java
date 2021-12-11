package com.noah.smg.game.games.maze;

public class MazeCell {
    private int leftWall;
    private int rightWall;
    private int topWall;
    private int bottomWall;
    private boolean visited;
    private int x;
    private int y;

    public MazeCell(final int x, final int y) {
        this.leftWall = 1;
        this.rightWall = 1;
        this.topWall = 1;
        this.bottomWall = 1;
        this.visited = false;
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return this.x;
    }

    public void setX(final int x) {
        this.x = x;
    }

    public int getY() {
        return this.y;
    }

    public void setY(final int y) {
        this.y = y;
    }

    public int getLeftWall() {
        return this.leftWall;
    }

    public void setLeftWall(final int leftWall) {
        this.leftWall = leftWall;
    }

    public int getRightWall() {
        return this.rightWall;
    }

    public void setRightWall(final int rightWall) {
        this.rightWall = rightWall;
    }

    public int getTopWall() {
        return this.topWall;
    }

    public void setTopWall(final int topWall) {
        this.topWall = topWall;
    }

    public int getBottomWall() {
        return this.bottomWall;
    }

    public void setBottomWall(final int bottomWall) {
        this.bottomWall = bottomWall;
    }

    public boolean isVisited() {
        return this.visited;
    }

    public void setVisited(final boolean visited) {
        this.visited = visited;
    }
}
