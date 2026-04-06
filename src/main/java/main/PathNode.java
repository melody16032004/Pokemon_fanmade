package main;

public class PathNode {
    public int col, row;
    public String dir;
    public int gCost, hCost, fCost;
    public boolean solid, checked;
    public PathNode parent;

    public PathNode(int col, int row, String dir) {
        this.col = col;
        this.row = row;
        this.dir = dir;
    }
}