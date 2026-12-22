package org.riverlayers;

import org.pepsoft.worldpainter.MixedMaterial;

import java.io.Serializable;

/**
 * One riverbed/cliff material and where it goes: on which slopes, and how
 * far out from the centre of the river towards the bank.
 */
public class MaterialRule implements Serializable, Cloneable {

    private static final long serialVersionUID = 1L;

    public static final int ANY_SLOPE = 0;
    public static final int ABOVE = 1;
    public static final int BELOW = 2;

    private MixedMaterial material;
    private int slopeMode = ANY_SLOPE;
    private int slopeDegrees = 30;
    private int bankDistance = 0;

    public MaterialRule() {
    }

    public MaterialRule(MixedMaterial material, int slopeMode,
                        int slopeDegrees, int bankDistance) {
        this.material = material;
        setSlopeMode(slopeMode);
        setSlopeDegrees(slopeDegrees);
        setBankDistance(bankDistance);
    }

    public MixedMaterial getMaterial() {
        return material;
    }

    public void setMaterial(MixedMaterial material) {
        this.material = material;
    }

    /** 0 = any slope, 1 = only above the angle, 2 = only below it. */
    public int getSlopeMode() {
        return slopeMode;
    }

    public void setSlopeMode(int slopeMode) {
        this.slopeMode = Math.max(0, Math.min(2, slopeMode));
    }

    public int getSlopeDegrees() {
        return slopeDegrees;
    }

    public void setSlopeDegrees(int slopeDegrees) {
        this.slopeDegrees = Math.max(0, Math.min(90, slopeDegrees));
    }

    /**
     * The material goes from the centre of the river out to this many
     * blocks away from the bank (0 = all the way to the bank and the
     * cliffs).
     */
    public int getBankDistance() {
        return bankDistance;
    }

    public void setBankDistance(int bankDistance) {
        this.bankDistance = Math.max(0, Math.min(256, bankDistance));
    }

    /** Whether a spot with this slope and distance from the bank is covered. */
    public boolean matches(double degrees, float distanceFromBank,
                           boolean riverColumn) {

        if (bankDistance > 0
                && (!riverColumn || distanceFromBank < bankDistance)) {
            return false;
        }

        switch (slopeMode) {
            case ABOVE:
                return degrees >= slopeDegrees;
            case BELOW:
                return degrees <= slopeDegrees;
            default:
                return true;
        }
    }

    public String describe() {

        String name = material == null ? "(nothing)" : material.getName();
        String slope = slopeMode == ABOVE ? ", slopes above " + slopeDegrees
                + "°" : slopeMode == BELOW ? ", slopes below "
                + slopeDegrees + "°" : "";
        String distance = bankDistance > 0
                ? ", centre to " + bankDistance + " from bank" : "";

        return name + slope + distance;
    }

    @Override
    public MaterialRule clone() {
        return new MaterialRule(material, slopeMode, slopeDegrees,
                bankDistance);
    }
}
