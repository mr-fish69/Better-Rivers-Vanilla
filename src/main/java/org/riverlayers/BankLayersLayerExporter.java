package org.riverlayers;

import org.pepsoft.worldpainter.Dimension;
import org.pepsoft.worldpainter.Platform;
import org.pepsoft.worldpainter.exporting.*;
import org.pepsoft.worldpainter.layers.exporters.ExporterSettings;

import java.awt.Rectangle;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.pepsoft.worldpainter.exporting.SecondPassLayerExporter.Stage.CARVE;

/** Does nothing: see BankLayersLayer. */
public class BankLayersLayerExporter
        extends AbstractLayerExporter<BankLayersLayer>
        implements SecondPassLayerExporter {

    public BankLayersLayerExporter(
            Dimension dimension,
            Platform platform,
            ExporterSettings settings,
            BankLayersLayer layer) {

        super(dimension, platform, settings, layer);
    }

    @Override
    public Set<Stage> getStages() {
        return EnumSet.of(CARVE);
    }

    @Override
    public List<Fixup> carve(
            Rectangle area,
            Rectangle exportedArea,
            MinecraftWorld minecraftWorld) {

        return null;
    }

    @Override
    public List<Fixup> addFeatures(
            Rectangle area,
            Rectangle exportedArea,
            MinecraftWorld minecraftWorld) {

        return null;
    }
}
