package org.riverlayers;

import org.pepsoft.worldpainter.layers.Layer;
import org.pepsoft.worldpainter.layers.exporters.ExporterSettings;

import java.io.Serial;

/**
 * The settings of a "Bank layers" layer from an earlier version. Only here
 * so worlds saved with one still open.
 */
public class BankLayersSettings implements ExporterSettings {

    private final BankLayersLayer layer;

    public BankLayersSettings(BankLayersLayer layer) {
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

    @Override
    public ExporterSettings clone() {
        return new BankLayersSettings(layer);
    }

    @Serial
    private static final long serialVersionUID = 1L;
}
