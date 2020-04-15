package com.noah.smg.game.games.maze;

import com.noah.smg.Hub;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.Random;

public class MazeGenerator extends BukkitRunnable {
    private Hub plugin;
    private int width;
    private int height;
    private ArrayList<MazeCell> mazeCells;
    private ArrayList<MazeCell> stack;
    private MazeCell current;
    private BukkitRunnable after;

    public MazeGenerator(final Hub plugin, final int width, final int height) {
        this.plugin = plugin;
        this.width = width;
        this.height = height;
        this.stack = new ArrayList<MazeCell>();
        this.mazeCells = new ArrayList<MazeCell>() {
            {
                for (int i = 0; i < width * height; ++i) {
                    this.add(new MazeCell(i % width, i / width));
                }
            }
        };
        (this.current = this.getCell(0, 0)).setVisited(true);
        this.runTaskAsynchronously( plugin);
    }

    public void run() {
        while (!this.done()) {
            final int currentX = this.current.getX();
            final int currentY = this.current.getY();
            final MazeCell up = this.getCell(currentX, currentY + 1);
            final MazeCell down = this.getCell(currentX, currentY - 1);
            final MazeCell left = this.getCell(currentX - 1, currentY);
            final MazeCell right = this.getCell(currentX + 1, currentY);
            final ArrayList<MazeCell> unvisited = new ArrayList<MazeCell>();
            if (this.check(up)) {
                unvisited.add(up);
            }
            if (this.check(down)) {
                unvisited.add(down);
            }
            if (this.check(left)) {
                unvisited.add(left);
            }
            if (this.check(right)) {
                unvisited.add(right);
            }
            if (unvisited.isEmpty() || unvisited.size() == 0) {
                if (this.stack.isEmpty() && this.stack.size() == 0) {
                    continue;
                }
                final MazeCell pop = this.stack.get(0);
                this.current = pop;
                this.stack.remove(pop);
            } else {
                final Random ran = new Random();
                final MazeCell random = unvisited.get(ran.nextInt(unvisited.size()));
                this.stack.add(this.current);
                if (random == up) {
                    this.current.setTopWall(0);
                    random.setBottomWall(0);
                }
                if (random == down) {
                    random.setTopWall(0);
                    this.current.setBottomWall(0);
                }
                if (random == left) {
                    random.setRightWall(0);
                    this.current.setLeftWall(0);
                }
                if (random == right) {
                    this.current.setRightWall(0);
                    random.setLeftWall(0);
                }
                this.current.setVisited(true);
                int location = currentX + this.width * currentY;
                this.mazeCells.set(location, this.current);
                System.out.println("Updated cell at (" + this.current.getX() + ", " + this.current.getY() + ")");
                (this.current = random).setVisited(true);
                location = this.current.getX() + this.width * this.current.getY();
                this.mazeCells.set(location, this.current);
                System.out.println("Updated cell at (" + this.current.getX() + ", " + this.current.getY() + ")");
            }
        }
        final MazeCell initial = this.getCell(0, 0);
        initial.setBottomWall(0);
        int location2 = initial.getX() + this.width * initial.getY();
        this.mazeCells.set(location2, initial);
        final MazeCell last = this.getCell(this.width - 1, this.height - 1);
        last.setTopWall(0);
        location2 = last.getX() + this.width * last.getY();
        this.mazeCells.set(location2, last);
        if (this.after != null) {
            this.after.runTask(this.plugin);
        }
    }

    public boolean check(final MazeCell cell) {
        return cell != null && !cell.isVisited();
    }

    public boolean done() {
        for (final MazeCell cell : this.mazeCells) {
            if (cell.isVisited()) {
                continue;
            }
            return false;
        }
        return true;
    }

    public void after(final BukkitRunnable after) {
        this.after = after;
    }

    public MazeCell getCell(final int x, final int y) {
        final int d = x + this.width * y;
        if (d >= this.width * this.height || x < 0 || y < 0) {
            return null;
        }
        return this.mazeCells.get(d);
    }

    public ArrayList<MazeCell> getMazeCells() {
        return this.mazeCells;
    }

    public ArrayList<MazeCell> getStack() {
        return stack;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }
}
