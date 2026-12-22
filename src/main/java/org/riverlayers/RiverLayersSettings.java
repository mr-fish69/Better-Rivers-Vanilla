
package org.riverlayers;

import org.pepsoft.worldpainter.layers.Layer;
import org.pepsoft.worldpainter.layers.exporters.ExporterSettings;

import java.io.Serial;

public class RiverLayersSettings implements ExporterSettings {

    // The value earlier versions of this class had, so worlds saved with
    // them still open.
    @Serial
    private static final long serialVersionUID = -9062396094615626256L;

    private final RiverLayersLayer layer;

    private int riverDepth = 4;
    private int riverSteepness = 5;
    private int bendErosion = 2;
    // 0 = off, 1 = layered water, 2 = layers spread over the whole level.
    private int smoothWaterMode = 0;
    // The river never runs steeper than this; where the ground is steeper
    // it cuts a channel into it instead. Off in old saves.
    private boolean cutIntoTerrain = false;
    private int cutAngleDegrees = 20;
    private boolean waterfalls = false;
    private int waterfallDepth = 4;
    // The angle of the walls the cut leaves beside the river (0 in settings
    // saved before this existed: the old fixed 70 degrees).
    private int cutWallAngleDegrees = 70;
    private boolean staggerCut = false;
    // How far in from the top of the cut it curves over, in blocks (0: sharp).
    private int roundedEdge = 0;

    // The materials for the riverbed and the cliffs. May be null in
    // settings saved before this existed.
    private java.util.ArrayList<MaterialRule> materialRules =
            new java.util.ArrayList<>();

    public RiverLayersSettings(RiverLayersLayer layer) {
        this.layer = layer;
    }

    @Override
    public boolean isApplyEverywhere() {
        return false;
    }

    @Override
    public Layer getLayer() {
        return layer;
    }

    public int getRiverDepth() {
        return riverDepth;
    }

    public void setRiverDepth(int riverDepth) {
        this.riverDepth = Math.max(1, Math.min(32, riverDepth));
    }

    public int getRiverSteepness() {
        return riverSteepness;
    }

    public void setRiverSteepness(int riverSteepness) {
        this.riverSteepness = Math.max(1, Math.min(20, riverSteepness));
    }

    public int getBendErosion() {
        return bendErosion;
    }

    public void setBendErosion(int bendErosion) {
        this.bendErosion = Math.max(0, Math.min(10, bendErosion));
    }

    public int getSmoothWater() {
        return smoothWaterMode;
    }

    public void setSmoothWater(int smoothWater) {
        this.smoothWaterMode = Math.max(0, Math.min(2, smoothWater));
    }

    /**
     * The materials that replace the blocks on the riverbed and the cliffs,
     * in priority order (the first one that fits a spot is used). Empty:
     * leave the blocks as they are.
     */
    public java.util.List<MaterialRule> getMaterialRules() {

        java.util.List<MaterialRule> copy = new java.util.ArrayList<>();

        if (materialRules != null) {
            for (MaterialRule rule : materialRules) {
                if (rule != null && rule.getMaterial() != null) {
                    copy.add(rule.clone());
                }
            }
        }

        return copy;
    }

    public void setMaterialRules(java.util.List<MaterialRule> rules) {

        materialRules = new java.util.ArrayList<>();

        if (rules != null) {
            for (MaterialRule rule : rules) {
                if (rule != null && rule.getMaterial() != null) {
                    materialRules.add(rule.clone());
                }
            }
        }
    }

    /** Returns the tidied block ID (lower case, minecraft: if no namespace), or null if it isn't one. */
    public static String tidyMaterialId(String id) {
        if (id == null) {
            return null;
        }
        String tidy = id.trim().toLowerCase(java.util.Locale.ROOT);
        if (tidy.isEmpty() || tidy.matches(".*\\s.*")) {
            return null;
        }
        if (!tidy.contains(":")) {
            tidy = "minecraft:" + tidy;
        }
        return tidy.matches("[a-z0-9_.\\-]+:[a-z0-9_.\\-/]+") ? tidy : null;
    }

    @Override
    public ExporterSettings clone() {
        RiverLayersSettings copy = new RiverLayersSettings(layer);
        copy.setRiverDepth(riverDepth);
        copy.setRiverSteepness(riverSteepness);
        copy.setBendErosion(bendErosion);
        copy.setSmoothWater(smoothWaterMode);
        copy.setMaterialRules(materialRules);
        copy.setCutIntoTerrain(isCutIntoTerrain());
        copy.setCutAngleDegrees(getCutAngleDegrees());
        copy.setWaterfalls(isWaterfalls());
        copy.setWaterfallDepth(getWaterfallDepth());
        copy.setCutWallAngleDegrees(getCutWallAngleDegrees());
        copy.setStaggerCut(isStaggerCut());
        copy.setRoundedEdge(getRoundedEdge());
        return copy;
    }

    /** Whether the river cuts a channel into ground steeper than the angle. */
    public boolean isCutIntoTerrain() {
        return cutIntoTerrain;
    }

    public void setCutIntoTerrain(boolean cut) {
        this.cutIntoTerrain = cut;
    }

    public boolean isWaterfalls() {
        return waterfalls;
    }

    public void setWaterfalls(boolean waterfalls) {
        this.waterfalls = waterfalls;
    }

    /** How far below the surface the river may carve before a waterfall. */
    public int getWaterfallDepth() {
        return waterfallDepth <= 0 ? 4 : waterfallDepth;
    }

    public void setWaterfallDepth(int depth) {
        this.waterfallDepth = Math.max(1, Math.min(64, depth));
    }

    public int getCutAngleDegrees() {
        return cutAngleDegrees <= 0 ? 20 : cutAngleDegrees;
    }

    public void setCutAngleDegrees(int degrees) {
        this.cutAngleDegrees = Math.max(1, Math.min(80, degrees));
    }

    public int getCutWallAngleDegrees() {
        return cutWallAngleDegrees <= 0 ? 70 : cutWallAngleDegrees;
    }

    public void setCutWallAngleDegrees(int degrees) {
        this.cutWallAngleDegrees = Math.max(10, Math.min(89, degrees));
    }

    public int getRoundedEdge() {
        return Math.max(0, Math.min(8, roundedEdge));
    }

    public void setRoundedEdge(int blocks) {
        this.roundedEdge = Math.max(0, Math.min(8, blocks));
    }

    public boolean isStaggerCut() {
        return staggerCut;
    }

    public void setStaggerCut(boolean staggerCut) {
        this.staggerCut = staggerCut;
    }
}
