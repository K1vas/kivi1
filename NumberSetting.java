package dev.kivi.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.Locale;

public class NumberSetting extends Setting {
    private final double min;
    private final double max;
    private final double step;
    private double value;

    public NumberSetting(String name, double defaultValue, double min, double max, double step) {
        super(name);
        this.min = min;
        this.max = max;
        this.step = step;
        this.value = clamp(defaultValue);
    }

    public double get() {
        return value;
    }

    public float getFloat() {
        return (float) value;
    }

    public int getInt() {
        return (int) Math.round(value);
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public void set(double newValue) {
        double v = clamp(newValue);
        if (step > 0) {
            v = Math.round((v - min) / step) * step + min;
        }
        this.value = clamp(v);
    }

    /** Sets the value from a 0..1 position on a slider. */
    public void setFromRatio(double ratio) {
        set(min + Math.max(0.0, Math.min(1.0, ratio)) * (max - min));
    }

    public double getRatio() {
        return max == min ? 0.0 : (value - min) / (max - min);
    }

    public String display() {
        if (step >= 1.0) {
            return Integer.toString((int) Math.round(value));
        }
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private double clamp(double v) {
        return Math.max(min, Math.min(max, v));
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(value);
    }

    @Override
    public void fromJson(JsonElement element) {
        set(element.getAsDouble());
    }
}
