package org.riverlayers;

import org.pepsoft.worldpainter.Dimension;
import org.pepsoft.worldpainter.Platform;
import org.pepsoft.worldpainter.exporting.LayerExporter;
import org.pepsoft.worldpainter.layers.CustomLayer;
import org.pepsoft.worldpainter.layers.exporters.ExporterSettings;

import java.awt.Color;
import java.io.Serial;
import java.util.concurrent.atomic.AtomicInteger;

import static org.pepsoft.worldpainter.layers.Layer.DataSize.NIBBLE;

/**
 * A river layer. Each one has its own name, colour and settings, so a world
 * can have as many different rivers as it needs. The class name stays the
 * same as before so worlds saved earlier still open.
 */
public class RiverLayersLayer extends CustomLayer {

    private static final String NAME = "Better Rivers Vanilla";
    private static final String DESCRIPTION =
            "Creates river channels, water and shaped riverbeds";

    private static final int PRIORITY = 50;

    // Each new river layer starts with the next colour, so they can be told
    // apart on the map straight away. They can be renamed and recoloured in
    // the layer's settings.
    private static final Color[] COLOURS = {
            new Color(0, 188, 212), new Color(33, 150, 243),
            new Color(76, 175, 80), new Color(255, 152, 0),
            new Color(156, 39, 176), new Color(244, 67, 54),
            new Color(255, 235, 59), new Color(121, 85, 72)
    };

    private static final AtomicInteger CREATED = new AtomicInteger();

    public RiverLayersLayer() {
        this(CREATED.getAndIncrement());
    }

    private RiverLayersLayer(int number) {
        super(number == 0 ? NAME : NAME + " " + (number + 1), DESCRIPTION,
                NIBBLE, PRIORITY, COLOURS[number % COLOURS.length]);
    }

    @Override
    public LayerExporter getExporter(
            Dimension dimension,
            Platform platform,
            ExporterSettings settings) {

        return new RiverLayersLayerExporter(dimension, platform, settings, this);
    }

    @Serial
    private static final long serialVersionUID = 1L;

    @Override
    public Class<? extends LayerExporter> getExporterType() {
        return RiverLayersLayerExporter.class;
    }
}
