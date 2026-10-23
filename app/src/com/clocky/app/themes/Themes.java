package com.clocky.app.themes;

/** Registry of every available face, in picker order. */
public final class Themes {
    private Themes() {}

    public static ClockTheme[] all() {
        return new ClockTheme[]{
                new DigitalClassicTheme(),
                new LedMatrixTheme(),
                new ColorShiftTheme(),
                new MinimalTheme(),
                new FlipClockTheme(),
                new NixieTheme(),
                new AnalogTheme(false),
                new AnalogTheme(true),
                new BladeRunnerTheme(),
                new StarWarsTheme(),
                new SynthwaveTheme(),
                new VaporwaveTheme(),
                new SciFiHudTheme(),
                new MatrixTheme(),
        };
    }
}
