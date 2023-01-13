package com.noah.smg.game.games.maze;

import com.noah.smg.Hub;
import com.noah.smg.util.RandomUtil;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class MazeGenerator extends BukkitRunnable {

    private Hub plugin;
    private int width;
    private int height;
    private List<MazeCell> mazeCells;
    private Stack<MazeCell> stack;
    private MazeCell current;
    private BukkitRunnable after;

    public MazeGenerator(Hub plugin, int width, int height) {
        this.plugin = plugin;
        this.width = width;
        this.height = height;
        this.stack = new Stack<>();
        this.mazeCells = new ArrayList<MazeCell>() {
            {
                for (int i = 0; i < width; i++) {
                    for (int j = 0; j< height; j++) {
                        this.add(new MazeCell(i, j));
                        //System.out.println("x: " + i + ", y: " + j + " - " + (this.size() - 1));
                    }
                }
            }
        };

        this.current = this.getCell(0, 0);
        this.current.setVisited(true);
        this.runTaskAsynchronously(plugin);
    }

    public void run() {
        while(!this.mazeCells.stream().allMatch(MazeCell::isVisited)) {
            MazeCell cell = this.checkNeighbors(this.current);
            if (cell != null) {
                this.removeWalls(this.current, cell);

                cell.setVisited(true);
                this.stack.push(cell);
                this.current = cell;
            } else if (!this.stack.isEmpty()) {
                MazeCell last = this.stack.pop();
                this.current = last;
            }
        }

        this.cancel();
        this.after.runTask(this.plugin);
    }

    public void after(final BukkitRunnable after) {
        this.after = after;
    }

    public MazeCell checkNeighbors(MazeCell cell) {
        ArrayList<MazeCell> neighbors = new ArrayList<>();

        int x = cell.getX();
        int y = cell.getY();
        MazeCell top = getCell(x + 1, y);
        MazeCell right = getCell(x, y + 1);
        MazeCell bottom = getCell(x - 1, y);
        MazeCell left = getCell(x, y - 1);

        if (top != null && !top.isVisited()) {
            neighbors.add(top);
        }

        if (right != null && !right.isVisited()) {
            neighbors.add(right);
        }

        if (bottom != null && !bottom.isVisited()) {
            neighbors.add(bottom);
        }

        if (left != null && !left.isVisited()) {
            neighbors.add(left);
        }

        if (neighbors.isEmpty()) return null;
        return RandomUtil.random(neighbors);
    }

    public void removeWalls(MazeCell a, MazeCell b) {
        //System.out.println("a: " + a.getX() + ", " + a.getY());
        //System.out.println("b: " + b.getX() + ", " + b.getY());

        int x = a.getX() - b.getX();
        //System.out.println("Diff X: " + x);
        if (x == 1) {
            a.remove(MazeCell.BOTTOM);
            b.remove(MazeCell.TOP);
        } else if (x == -1) {
            a.remove(MazeCell.TOP);
            b.remove(MazeCell.BOTTOM);
        }

        int y = a.getY() - b.getY();
        //System.out.println("Diff Y: " + y);
        if (y == 1) {
            a.remove(MazeCell.LEFT);
            b.remove(MazeCell.RIGHT);
        } else if (y == -1) {
            a.remove(MazeCell.RIGHT);
            b.remove(MazeCell.LEFT);
        }

    }
    public MazeCell getCell(int x, int y) {

        int d = y + (x * this.width);
        if (x > this.width - 1 || x < 0 || y > this.height - 1 || y < 0) {
            return null;
        }
        MazeCell cell = this.mazeCells.get(d);
        //System.out.println("got cell " + x + ", " + y + " @ " + d + ": " + cell.getX() + ", " + cell.getY());
        return cell;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }
}
