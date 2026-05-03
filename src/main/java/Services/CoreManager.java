package Services;

public abstract class CoreManager {
    protected boolean isOverMax(int current, int max) {
        return current > max;
    }

    protected boolean isUnderMin(int current, int min) {
        return current <= min;
    }
}
