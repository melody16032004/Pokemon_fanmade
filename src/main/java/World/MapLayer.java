package World;

public class MapLayer implements Comparable<MapLayer> {
    public String filePath;
    public int priority;
    public int tilesetId;

    public MapLayer(String filePath, int priority, int tilesetId) {
        this.filePath = filePath;
        this.priority = priority;
        this.tilesetId = tilesetId;
    }

    @Override
    public int compareTo(MapLayer other) {
        return Integer.compare(this.priority, other.priority);
    }
}