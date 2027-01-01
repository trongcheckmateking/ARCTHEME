package vn.luuly.arcwidgets;
import vn.luuly.arcplus.R;
final class BatteryReading {
    private BatteryReading() {}
    static int percentage(int level, int scale) {
        if (level < 0 || scale <= 0 || level > scale) return -1;
        return (int)Math.round(100.0 * level / scale);
    }
}
