
package org.riverlayers;

import org.pepsoft.worldpainter.Platform;
import org.pepsoft.worldpainter.layers.CustomLayer;
import org.pepsoft.worldpainter.layers.Layer;
import org.pepsoft.worldpainter.layers.LayerEditor;
import org.pepsoft.worldpainter.plugins.AbstractPlugin;
import org.pepsoft.worldpainter.plugins.CustomLayerProvider;
import org.pepsoft.worldpainter.plugins.LayerEditorProvider;
import org.riverlayers.editors.RiverLayersLayerEditor;

import java.util.List;
import java.util.Collections;

public class RiverLayersPlugin extends AbstractPlugin
        implements CustomLayerProvider, LayerEditorProvider {

    public RiverLayersPlugin() {
        super("Better Rivers Vanilla", "1.0.0");
    }

    @Override
    public List<Class<? extends CustomLayer>> getCustomLayers() {
        return Collections.singletonList(BetterRiversVanilla.class);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <L extends Layer> LayerEditor<L> createLayerEditor(
            Platform platform,
            Class<L> layerType) {

        if (RiverLayersLayer.class.isAssignableFrom(layerType)) {
            return (LayerEditor<L>) new RiverLayersLayerEditor(platform);
        }

        return null;
    }
}
