package main;

public class Size {
    private int w;
    private int h;

    public Size() {}

    public Size(int w, int h) {
        this.w = w;
        this.h = h;
    }

    public int getWidth() { return w; }
    public int getHeight() { return h; }
    public void setWidth(int w) { this.w = w; }
    public void setHeight(int h) { this.h = h; }

    public int upScaleWidth(int scale) { return w * scale; }
    public int upScaleWidth(double scale) {return (int) (w * scale); }
    public int downScaleWidth(int scale) { return w / scale; }
    public int downScaleWidth(double scale) {return (int) (w / scale); }
    public int upScaleHeight(int scale) { return h * scale; }
    public int upScaleHeight(double scale) {return (int) (h * scale); }
    public int downScaleHeight(int scale) { return h / scale; }
    public int downScaleHeight(double scale) {return (int) (h / scale); }
}
