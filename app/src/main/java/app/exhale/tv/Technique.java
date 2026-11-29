package app.exhale.tv;

/** A breathing technique: steps that repeat. Plain Java, so the timing can be checked off the device. */
final class Technique {

    /** One instruction: how long it lasts, how open the bloom is when it ends, and which side it leans to. */
    static final class Step {
        final String word;
        final long ms;
        final float to;
        final int lean;
        final boolean hum;

        Step(String word, double seconds, double to, int lean, boolean hum) {
            this.word = word;
            this.ms = Math.round(seconds * 1000);
            this.to = (float) to;
            this.lean = lean;
            this.hum = hum;
        }
    }

    private static Step in(double s) { return new Step("Breathe in", s, 1, 0, false); }
    private static Step out(double s) { return new Step("Breathe out", s, 0, 0, false); }
    private static Step hold(double s, double at) { return new Step("Hold", s, at, 0, false); }

    /** Colour belongs to the technique. To add one, add a line here; nothing else needs to change. */
    static final Technique[] ALL = {
        new Technique("Calm", "A longer breath out, to slow down", "In 4, out 6",
            0xFF1FA2C4, 0xFF7A6CF0, 1, in(4), out(6)),
        new Technique("Even", "The same in and out, to find a steady pace", "In 5, out 5",
            0xFF3FB283, 0xFFD2BE55, 1, in(5), out(5)),
        new Technique("Box", "Four equal sides, to gather your focus", "In 4, hold 4, out 4, hold 4",
            0xFF3E6BE0, 0xFF8FD3E8, 1, in(4), hold(4, 1), out(4), hold(4, 0)),
        new Technique("4-7-8", "A long hold and a slow release, for bedtime", "In 4, hold 7, out 8",
            0xFFFF8A4C, 0xFFC2375E, 1, in(4), hold(7, 1), out(8)),
        new Technique("Sigh", "Two breaths in, then one long breath out", "In 3, a little more 1, out 8",
            0xFF4C9BEA, 0xFFF2A987, 1,
            new Step("Breathe in", 3, 0.76, 0, false), new Step("A little more", 1, 1, 0, false), out(8)),
        new Technique("Alternate", "Close one nostril at a time and follow the light", "In left 4, out right 6, in right 4, out left 6",
            0xFF9A5CE0, 0xFF4FC9A8, 2,
            new Step("In through the left", 4, 1, -1, false), new Step("Out through the right", 6, 0, 1, false),
            new Step("In through the right", 4, 1, 1, false), new Step("Out through the left", 6, 0, -1, false)),
        new Technique("Hum", "Hum softly all the way out", "In 4, hum 8",
            0xFFE0A030, 0xFFA0458F, 1, in(4), new Step("Hum", 8, 0, 0, true)),
    };

    final String name, purpose, detail;
    final int colorA, colorB;
    final long cycle;
    private final int breathsPerCycle;
    private final Step[] steps;

    private Technique(String name, String purpose, String detail, int colorA, int colorB, int breathsPerCycle, Step... steps) {
        this.name = name;
        this.purpose = purpose;
        this.detail = detail;
        this.colorA = colorA;
        this.colorB = colorB;
        this.breathsPerCycle = breathsPerCycle;
        this.steps = steps;
        long total = 0;
        for (Step s : steps) total += s.ms;
        cycle = total;
    }

    /** Whole cycles closest to this many minutes, so a session never stops halfway through a breath. */
    private int cycles(int minutes) {
        return Math.max(1, Math.round(minutes * 60000f / cycle));
    }

    int breaths(int minutes) {
        return cycles(minutes) * breathsPerCycle;
    }

    /** A session ends on the last breath out; a hold after it would only be waiting. */
    long sessionLength(int minutes) {
        Step last = steps[steps.length - 1];
        boolean waiting = steps.length > 1 && steps[steps.length - 2].to == last.to;
        return cycles(minutes) * cycle - (waiting ? last.ms : 0);
    }

    private int index(long t) {
        long left = Math.floorMod(t, cycle);
        for (int i = 0; i < steps.length; i++) {
            if (left < steps[i].ms) return i;
            left -= steps[i].ms;
        }
        return 0;
    }

    Step step(long t) {
        return steps[index(t)];
    }

    /** Milliseconds since the current step began. */
    long into(long t) {
        long left = Math.floorMod(t, cycle);
        for (Step s : steps) {
            if (left < s.ms) return left;
            left -= s.ms;
        }
        return 0;
    }

    /** How open the bloom is: 0 when the lungs are empty, 1 when they are full. */
    float level(long t) {
        int i = index(t);
        float from = steps[(i + steps.length - 1) % steps.length].to, to = steps[i].to;
        float p = into(t) / (float) steps[i].ms;
        return from + (to - from) * (float) (0.5 - 0.5 * Math.cos(Math.PI * p));
    }
}
