package org.riverlayers;

import org.pepsoft.worldpainter.Dimension;
import org.pepsoft.worldpainter.Platform;
import org.pepsoft.worldpainter.exporting.LayerExporter;
import org.pepsoft.worldpainter.layers.CustomLayer;
import org.pepsoft.worldpainter.layers.exporters.ExporterSettings;

import java.awt.Color;
import java.io.Serial;
import java.util.concurrent.atomic.AtomicInteger;

import static org.pepsoft.worldpainter.layers.Layer.DataSize.BIT;

/**
 * A layer from an earlier version, which made banks beside the river. It is
 * no longer offered and does nothing, but it stays so worlds that were saved
 * with one still open.
 */
public class BankLayersLayer extends CustomLayer {

    private static final String NAME = "Bank layers";
    private static final String DESCRIPTION =
            "Layered banks for the river layer it is painted next to";

    private static final int PRIORITY = 50;

    private static final Color[] COLOURS = {
            new Color(232, 163, 61), new Color(205, 133, 63),
            new Color(160, 120, 70), new Color(240, 200, 120)
    };

    private static final AtomicInteger CREATED = new AtomicInteger();

    public BankLayersLayer() {
        this(CREATED.getAndIncrement());
    }

    private BankLayersLayer(int number) {
        super(number == 0 ? NAME : NAME + " " + (number + 1), DESCRIPTION,
                BIT, PRIORITY, COLOURS[number % COLOURS.length]);
    }

    @Override
    public LayerExporter getExporter(
            Dimension dimension,
            Platform platform,
            ExporterSettings settings) {

        return new BankLayersLayerExporter(dimension, platform, settings, this);
    }

    @Override
    public Class<? extends LayerExporter> getExporterType() {
        return BankLayersLayerExporter.class;
    }

    @Serial
    private static final long serialVersionUID = 1L;
}
