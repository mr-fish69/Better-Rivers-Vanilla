package org.riverlayers.editors;

import org.riverlayers.MaterialRule;
import org.riverlayers.RiverLayersLayer;
import org.riverlayers.RiverLayersSettings;
import org.pepsoft.minecraft.Material;
import org.pepsoft.worldpainter.Dimension;
import org.pepsoft.worldpainter.MixedMaterial;
import org.pepsoft.worldpainter.Platform;
import org.pepsoft.worldpainter.layers.AbstractLayerEditor;
import org.pepsoft.worldpainter.layers.LayerEditor;
import org.pepsoft.worldpainter.layers.exporters.ExporterSettings;

import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxEditor;
import java.awt.*;

public class RiverLayersLayerEditor extends AbstractLayerEditor<RiverLayersLayer> {

    private static final int DEFAULT_DEPTH = 4;
    private static final int DEFAULT_STEEPNESS = 5;
    private static final int DEFAULT_BEND_EROSION = 2;

    private final JSlider depthSlider = new JSlider(1, 32, DEFAULT_DEPTH);
    private final JSlider steepnessSlider = new JSlider(1, 20, DEFAULT_STEEPNESS);
    private final JSlider bendErosionSlider =
            new JSlider(0, 10, DEFAULT_BEND_EROSION);

    private final JSlider smoothWaterSlider = new JSlider(0, 2, 0);

    // The layer's own name and colour.
    private final JTextField nameField = new JTextField(20);
    private final JButton colourButton = new JButton("Colour...");
    private Color chosenColour = Color.CYAN;
    // Only change the layer's colour if one was picked here, so a layer's
    // own colour is never overwritten by the default shown for it.
    private boolean colourPicked = false;

    // The materials, in priority order, and the form for editing one.
    private final DefaultListModel<MaterialRule> ruleModel =
            new DefaultListModel<>();
    private final JList<MaterialRule> ruleList = new JList<>(ruleModel);
    private MaterialPicker picker;

    private Runnable fallUpdate = () -> { };
    private final JCheckBox waterfallBox = new JCheckBox("Waterfalls");
    private final JSpinner waterfallDepthSpinner =
            new JSpinner(new SpinnerNumberModel(4, 1, 64, 1));
    private final JCheckBox cutBox =
            new JCheckBox("River cuts into terrain");
    private final JSpinner cutAngleSpinner =
            new JSpinner(new SpinnerNumberModel(20, 1, 80, 1));
    private final JSpinner cutWallAngleSpinner =
            new JSpinner(new SpinnerNumberModel(20, 1, 80, 1));
    private final JSpinner roundedEdgeSpinner =
            new JSpinner(new SpinnerNumberModel(3, 0, 8, 1));
    private final JCheckBox staggerBox =
            new JCheckBox("Staggered cut");

    private final JComboBox<String> slopeModeBox = new JComboBox<>(
            new String[] {"Any slope", "Above", "Below"});
    private final JSpinner slopeDegreesSpinner =
            new JSpinner(new SpinnerNumberModel(30, 0, 90, 1));
    private final JSpinner bankDistanceSpinner =
            new JSpinner(new SpinnerNumberModel(0, 0, 256, 1));

    /** A bold section title with a dividing line under it. */
    private static JComponent section(String title) {

        JLabel label = new JLabel(title);
        label.setFont(label.getFont().deriveFont(Font.BOLD));

        JPanel panel = new JPanel(new BorderLayout(0, 2));
        panel.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        panel.add(label, BorderLayout.NORTH);
        panel.add(new JSeparator(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildMaterialsPanel(Platform platform) {

        JPanel panel = new JPanel(new BorderLayout(5, 5));

        JPanel materialsHeader = new JPanel(new BorderLayout(0, 4));
        materialsHeader.add(section("Material controls"),
                BorderLayout.NORTH);
        materialsHeader.add(new JLabel("Riverbed and cliff materials (the "
                + "first one that fits a spot is used):"),
                BorderLayout.CENTER);
        panel.add(materialsHeader, BorderLayout.NORTH);

        ruleList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list,
                    Object value, int index, boolean selected,
                    boolean focus) {
                return super.getListCellRendererComponent(list,
                        (index + 1) + ". " + ((MaterialRule) value).describe(),
                        index, selected, focus);
            }
        });
        ruleList.setVisibleRowCount(6);
        ruleList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ruleList.addListSelectionListener(e -> {
            MaterialRule rule = ruleList.getSelectedValue();
            if (!e.getValueIsAdjusting() && rule != null) {
                loadRule(rule);
            }
        });

        JPanel listPanel = new JPanel(new BorderLayout(5, 5));
        listPanel.add(new JScrollPane(ruleList), BorderLayout.CENTER);

        JPanel listButtons = new JPanel(new GridLayout(1, 0, 5, 5));
        JButton remove = new JButton("Remove");
        JButton up = new JButton("Up");
        JButton down = new JButton("Down");
        remove.addActionListener(e -> removeRule());
        up.addActionListener(e -> moveRule(-1));
        down.addActionListener(e -> moveRule(1));
        listButtons.add(remove);
        listButtons.add(up);
        listButtons.add(down);
        listPanel.add(listButtons, BorderLayout.SOUTH);
        panel.add(listPanel, BorderLayout.CENTER);

        picker = new MaterialPicker(platform);

        slopeModeBox.setToolTipText("Where the material goes by slope: "
                + "anywhere, only on slopes steeper than the angle, or "
                + "only on slopes gentler than it.");
        slopeDegreesSpinner.setToolTipText("The slope angle in degrees "
                + "(0 flat, 45 one block up per block, 90 a vertical wall).");
        bankDistanceSpinner.setToolTipText("The material goes from the "
                + "centre of the river out to this many blocks away from "
                + "the bank. 0 covers everything, right to the bank and "
                + "the cliffs.");

        slopeModeBox.addActionListener(e -> slopeDegreesSpinner.setEnabled(
                slopeModeBox.getSelectedIndex() != 0));
        slopeDegreesSpinner.setEnabled(false);

        JPanel options = new JPanel(new GridLayout(0, 2, 5, 5));
        options.add(new JLabel("Place on slope:"));
        options.add(slopeModeBox);
        options.add(new JLabel("Slope angle (degrees):"));
        options.add(slopeDegreesSpinner);
        options.add(new JLabel("Centre out to (blocks from bank, 0 = all):"));
        options.add(bankDistanceSpinner);

        JPanel formButtons = new JPanel(new GridLayout(1, 0, 5, 5));
        JButton add = new JButton("Add material");
        JButton update = new JButton("Update selected");
        add.addActionListener(e -> addRule());
        update.addActionListener(e -> updateRule());
        formButtons.add(add);
        formButtons.add(update);

        JPanel form = new JPanel(new BorderLayout(5, 5));
        form.add(picker.component(), BorderLayout.NORTH);
        form.add(options, BorderLayout.CENTER);
        form.add(formButtons, BorderLayout.SOUTH);

        panel.add(form, BorderLayout.SOUTH);

        return panel;
    }

    private MaterialRule ruleFromForm() {

        MixedMaterial material = picker.getMaterial();

        if (material == null) {
            JOptionPane.showMessageDialog(this,
                    "Choose a material first.", "Better Rivers Vanilla",
                    JOptionPane.INFORMATION_MESSAGE);
            return null;
        }

        try {
            slopeDegreesSpinner.commitEdit();
            bankDistanceSpinner.commitEdit();
        } catch (java.text.ParseException e) {
            // Keep the last valid numbers.
        }

        return new MaterialRule(material, slopeModeBox.getSelectedIndex(),
                spinnerValue(slopeDegreesSpinner),
                spinnerValue(bankDistanceSpinner));
    }

    private void loadRule(MaterialRule rule) {
        picker.setMaterial(rule.getMaterial());
        slopeModeBox.setSelectedIndex(rule.getSlopeMode());
        slopeDegreesSpinner.setValue(rule.getSlopeDegrees());
        bankDistanceSpinner.setValue(rule.getBankDistance());
    }

    private void addRule() {
        MaterialRule rule = ruleFromForm();
        if (rule != null) {
            ruleModel.addElement(rule);
            ruleList.setSelectedIndex(ruleModel.getSize() - 1);
        }
    }

    private void updateRule() {
        int index = ruleList.getSelectedIndex();
        MaterialRule rule = index < 0 ? null : ruleFromForm();
        if (rule != null) {
            ruleModel.set(index, rule);
        }
    }

    private void removeRule() {
        int index = ruleList.getSelectedIndex();
        if (index >= 0) {
            ruleModel.remove(index);
            if (ruleModel.getSize() > 0) {
                ruleList.setSelectedIndex(
                        Math.min(index, ruleModel.getSize() - 1));
            }
        }
    }

    private void moveRule(int step) {
        int index = ruleList.getSelectedIndex();
        int target = index + step;
        if (index < 0 || target < 0 || target >= ruleModel.getSize()) {
            return;
        }
        MaterialRule rule = ruleModel.get(index);
        ruleModel.set(index, ruleModel.get(target));
        ruleModel.set(target, rule);
        ruleList.setSelectedIndex(target);
    }

    private java.util.List<MaterialRule> rules() {
        java.util.List<MaterialRule> rules = new java.util.ArrayList<>();
        for (int i = 0; i < ruleModel.getSize(); i++) {
            rules.add(ruleModel.get(i));
        }
        return rules;
    }

    /**
     * Picks a material: WorldPainter's own material selector (vanilla
     * blocks and custom materials) if it can be created, otherwise a box
     * that takes a block ID or one of the project's custom materials.
     */
    static final class MaterialPicker {

        private Object selector;
        private JComboBox<Object> box;
        private final JComponent component;

        MaterialPicker(Platform platform) {
            JComponent created = createSelector(platform);
            if (created == null) {
                created = createFallback();
            }
            component = created;
        }

        JComponent component() {
            return component;
        }

        MixedMaterial getMaterial() {

            if (selector != null) {
                try {
                    Object material = selector.getClass()
                            .getMethod("getMaterial").invoke(selector);
                    return material instanceof MixedMaterial
                            ? (MixedMaterial) material : null;
                } catch (ReflectiveOperationException | RuntimeException e) {
                    return null;
                }
            }

            Object item = box.getEditor().getItem();

            if (item instanceof MixedMaterial) {
                return (MixedMaterial) item;
            }

            String id = RiverLayersSettings.tidyMaterialId(
                    item == null ? null : item.toString());

            if (id == null) {
                return null;
            }

            try {
                return MixedMaterial.create(id, Material.get(id));
            } catch (RuntimeException e) {
                return null;
            }
        }

        void setMaterial(MixedMaterial material) {

            if (selector != null) {
                for (java.lang.reflect.Method method
                        : selector.getClass().getMethods()) {
                    if (method.getName().equals("setMaterial")
                            && method.getParameterCount() == 1
                            && method.getParameterTypes()[0]
                            .isAssignableFrom(MixedMaterial.class)) {
                        try {
                            method.invoke(selector, material);
                        } catch (ReflectiveOperationException
                                | RuntimeException e) {
                            // Leave the selector as it is.
                        }
                        return;
                    }
                }
            } else {
                box.setSelectedItem(material);
            }
        }

        private JComponent createSelector(Platform platform) {

            try {
                Class<?> type = Class.forName(
                        "org.pepsoft.worldpainter.MixedMaterialSelector");

                // Needs to read and write a MixedMaterial.
                type.getMethod("getMaterial");
                boolean writes = false;
                for (java.lang.reflect.Method method : type.getMethods()) {
                    writes |= method.getName().equals("setMaterial")
                            && method.getParameterCount() == 1;
                }
                if (!writes) {
                    throw new NoSuchMethodException("setMaterial");
                }

                for (java.lang.reflect.Constructor<?> constructor
                        : type.getConstructors()) {

                    Object[] arguments = new Object[
                            constructor.getParameterCount()];
                    boolean usable = true;

                    for (int i = 0; i < arguments.length; i++) {
                        Class<?> parameter =
                                constructor.getParameterTypes()[i];
                        if (parameter.isInstance(platform)) {
                            arguments[i] = platform;
                        } else if (parameter.isPrimitive()) {
                            usable = false;
                        }
                    }

                    if (!usable) {
                        continue;
                    }

                    try {
                        Object instance = constructor.newInstance(arguments);
                        if (instance instanceof JComponent) {
                            selector = instance;
                            invokeIfPresent(instance, "setPlatform", platform);
                            return (JComponent) instance;
                        }
                    } catch (ReflectiveOperationException
                            | RuntimeException e) {
                    }
                }

                StringBuilder found = new StringBuilder();
                for (java.lang.reflect.Constructor<?> constructor
                        : type.getConstructors()) {
                    found.append(' ').append(constructor);
                }
            } catch (ReflectiveOperationException | LinkageError
                    | RuntimeException e) {
            }

            return null;
        }

        private JComponent createFallback() {

            DefaultComboBoxModel<Object> model = new DefaultComboBoxModel<>();

            for (MixedMaterial material : availableMaterials()) {
                model.addElement(material);
            }

            box = new JComboBox<>(model);
            box.setEditable(true);
            box.setSelectedItem(null);
            box.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list,
                        Object value, int index, boolean selected,
                        boolean focus) {
                    return super.getListCellRendererComponent(list,
                            value instanceof MixedMaterial
                                    ? ((MixedMaterial) value).getName()
                                    : value, index, selected, focus);
                }
            });
            box.setEditor(new BasicComboBoxEditor() {
                @Override
                public void setItem(Object item) {
                    super.setItem(item instanceof MixedMaterial
                            ? ((MixedMaterial) item).getName() : item);
                    lastItem = item;
                }

                @Override
                public Object getItem() {
                    Object typed = super.getItem();
                    return lastItem instanceof MixedMaterial
                            && ((MixedMaterial) lastItem).getName()
                            .equals(String.valueOf(typed))
                            ? lastItem : typed;
                }

                private Object lastItem;
            });
            box.setToolTipText("Type a block ID (such as minecraft:stone) "
                    + "or pick one of the project's custom materials.");

            JPanel panel = new JPanel(new BorderLayout(5, 5));
            panel.add(new JLabel("Block ID or custom material:"),
                    BorderLayout.NORTH);
            panel.add(box, BorderLayout.CENTER);
            return panel;
        }

        private static void invokeIfPresent(Object target, String name,
                Object argument) {

            for (java.lang.reflect.Method method
                    : target.getClass().getMethods()) {
                if (method.getName().equals(name)
                        && method.getParameterCount() == 1
                        && method.getParameterTypes()[0]
                        .isInstance(argument)) {
                    try {
                        method.invoke(target, argument);
                    } catch (ReflectiveOperationException
                            | RuntimeException e) {
                        // Optional.
                    }
                    return;
                }
            }
        }

        /** The custom materials of the open project. */
        private static java.util.List<MixedMaterial> availableMaterials() {

            java.util.List<MixedMaterial> found = new java.util.ArrayList<>();

            try {
                Class<?> type = Class.forName(
                        "org.pepsoft.worldpainter.MixedMaterialManager");
                Object manager = type.getMethod("getInstance").invoke(null);
                Object result = type.getMethod("getMaterials")
                        .invoke(manager);
                for (Object item : (Object[]) result) {
                    if (item instanceof MixedMaterial) {
                        found.add((MixedMaterial) item);
                    }
                }
            } catch (ReflectiveOperationException | LinkageError
                    | RuntimeException e) {
            }

            return found;
        }
    }

    private final JLabel depthValue = new JLabel("4 blocks");
    private final JLabel steepnessValue = new JLabel("5");
    private final JLabel bendErosionValue = new JLabel("2");
    private final JLabel smoothWaterValue = new JLabel("Off");

    private static String smoothWaterText(int value) {
        switch (value) {
            case 1:
                return "1 - stepped water";
            case 2:
                return "2 - smooth water";
            default:
                return "Off";
        }
    }

    public RiverLayersLayerEditor(Platform platform) {

        setLayout(new BorderLayout(5, 5));

        JPanel header = new JPanel(new BorderLayout(5, 5));
        header.add(new JLabel("Name:"), BorderLayout.WEST);
        header.add(nameField, BorderLayout.CENTER);
        header.add(colourButton, BorderLayout.EAST);
        colourButton.addActionListener(e -> {
            Color picked = JColorChooser.showDialog(
                    this, "Layer colour", chosenColour);
            if (picked != null) {
                chosenColour = picked;
                colourPicked = true;
                showColour();
            }
        });

        JPanel controls = new JPanel(new GridLayout(0, 1, 5, 5));
        JPanel north = new JPanel(new BorderLayout(5, 5));
        north.add(header, BorderLayout.NORTH);
        north.add(controls, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        controls.add(section("Shape controls"));
        controls.add(new JLabel("Riverbed depth:"));
        controls.add(depthSlider);
        controls.add(depthValue);

        controls.add(new JLabel("Bank steepness:"));
        controls.add(steepnessSlider);
        controls.add(steepnessValue);
        controls.add(new JLabel("Bend erosion:"));
        controls.add(bendErosionSlider);
        controls.add(bendErosionValue);

        controls.add(new JLabel("Water surface:"));
        smoothWaterSlider.setMajorTickSpacing(1);
        smoothWaterSlider.setPaintTicks(true);
        smoothWaterSlider.setSnapToTicks(true);
        smoothWaterSlider.setToolTipText(
                "0: off. 1: stepped water: partial water layers so the "
                        + "surface slopes between whole-block levels, never "
                        + "above the banks. 2: smooth water: each layer is "
                        + "spread over several blocks along the whole "
                        + "length of a level, so the surface is one "
                        + "continuous line.");
        controls.add(smoothWaterSlider);
        controls.add(smoothWaterValue);

        JPanel cutRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        cutBox.setToolTipText("Where the ground is steeper than the angle, "
                + "the river keeps to the angle and cuts a steep, rough "
                + "V-shaped channel into the ground instead.");
        cutRow.add(cutBox);
        cutRow.add(new JLabel("max slope"));
        cutRow.add(cutAngleSpinner);
        cutRow.add(new JLabel("degrees"));
        JPanel wallRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        cutWallAngleSpinner.setToolTipText("How far the walls the cut "
                + "leaves beside the river lean back from vertical: 1 is "
                + "nearly sheer, 80 is a gentle slope. The default is 20. "
                + "Walls beside waterfalls stay nearly sheer.");
        wallRow.add(new JLabel("Cut wall angle"));
        wallRow.add(cutWallAngleSpinner);
        wallRow.add(new JLabel("degrees from vertical"));
        staggerBox.setToolTipText("Cuts the walls in irregular ledges "
                + "and cliffs, like an eroded gorge, instead of one even "
                + "slope. The ledges follow the wall angle on average.");
        wallRow.add(staggerBox);
        JPanel roundRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        roundedEdgeSpinner.setToolTipText("Rounds the very top edge of the "
                + "cut so it curves over into the surrounding terrain "
                + "instead of ending in a sharp lip. The number is how far "
                + "in from the edge, in blocks, the curve reaches. 0 leaves "
                + "the edge sharp.");
        roundRow.add(new JLabel("Round the top edge over"));
        roundRow.add(roundedEdgeSpinner);
        roundRow.add(new JLabel("blocks"));

        add(buildMaterialsPanel(platform), BorderLayout.CENTER);

        JPanel carving = new JPanel(new BorderLayout(0, 4));
        carving.add(section("Terrain carving"), BorderLayout.NORTH);
        waterfallBox.setToolTipText("Where the river would have to cut "
                + "deeper below the surface than this, it stays shallow and "
                + "drops in a sheer eroded wall with water falling down it. "
                + "Needs \"River cuts into terrain\".");
        JPanel fallRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        fallRow.add(waterfallBox);
        fallRow.add(new JLabel("carve at most"));
        fallRow.add(waterfallDepthSpinner);
        fallRow.add(new JLabel("blocks below the surface"));
        JPanel carvingRows = new JPanel(new GridLayout(0, 1, 0, 2));
        carvingRows.add(cutRow);
        carvingRows.add(wallRow);
        carvingRows.add(roundRow);
        carvingRows.add(fallRow);
        carving.add(carvingRows, BorderLayout.CENTER);
        Runnable fallEnabled = () -> {
            boolean on = cutBox.isSelected();
            waterfallBox.setEnabled(on);
            waterfallDepthSpinner.setEnabled(on && waterfallBox.isSelected());
            cutWallAngleSpinner.setEnabled(on);
            roundedEdgeSpinner.setEnabled(on);
            staggerBox.setEnabled(on);
        };
        cutBox.addActionListener(e -> fallEnabled.run());
        waterfallBox.addActionListener(e -> fallEnabled.run());
        fallUpdate = fallEnabled;

        add(carving, BorderLayout.SOUTH);

        depthSlider.addChangeListener(e ->
                depthValue.setText(depthSlider.getValue() + " blocks"));

        steepnessSlider.addChangeListener(e ->
                steepnessValue.setText(
                        String.valueOf(steepnessSlider.getValue())));
        bendErosionSlider.addChangeListener(e ->
                bendErosionValue.setText(
                        String.valueOf(bendErosionSlider.getValue())));
        smoothWaterSlider.addChangeListener(e ->
                smoothWaterValue.setText(
                        smoothWaterText(smoothWaterSlider.getValue())));
    }

    private void showColour() {
        colourButton.setBackground(chosenColour);
        colourButton.setForeground(
                chosenColour.getRed() * 0.3 + chosenColour.getGreen() * 0.6
                        + chosenColour.getBlue() * 0.1 > 140
                        ? Color.BLACK : Color.WHITE);
        colourButton.setOpaque(true);
    }

    /** Public methods of the layer with one of these words in the name. */
    private static java.util.List<java.lang.reflect.Method> methodsNamed(
            Object layer, String... names) {

        java.util.List<java.lang.reflect.Method> found = new java.util.ArrayList<>();

        for (java.lang.reflect.Method method : layer.getClass().getMethods()) {
            for (String name : names) {
                if (method.getName().equalsIgnoreCase(name)) {
                    found.add(method);
                }
            }
        }

        return found;
    }

    /** The layer's colour, however this version of WorldPainter keeps it. */
    private static Color colourOf(RiverLayersLayer layer) {

        for (java.lang.reflect.Method method : methodsNamed(layer,
                "getColour", "getColor", "getPaint")) {

            if (method.getParameterCount() != 0) {
                continue;
            }

            try {
                Object value = method.invoke(layer);

                if (value instanceof Color) {
                    return (Color) value;
                }

                if (value instanceof Number) {
                    return new Color(((Number) value).intValue());
                }
            } catch (ReflectiveOperationException | RuntimeException e) {
                // Try the next one.
            }
        }

        return Color.CYAN;
    }

    /** Sets the layer's colour whichever way this WorldPainter takes it. */
    private static boolean setColourOf(RiverLayersLayer layer, Color colour) {

        for (java.lang.reflect.Method method : methodsNamed(layer,
                "setColour", "setColor", "setPaint")) {

            if (method.getParameterCount() != 1) {
                continue;
            }

            Class<?> type = method.getParameterTypes()[0];
            Object argument;

            if (type == int.class || type == Integer.class) {
                argument = colour.getRGB() & 0xffffff;
            } else if (type.isAssignableFrom(Color.class)) {
                argument = colour;
            } else {
                continue;
            }

            try {
                method.invoke(layer, argument);
                return true;
            } catch (ReflectiveOperationException | RuntimeException e) {
            }
        }

        return false;
    }

    /** Gives the layer the name and colour shown in the editor. */
    private void applyNameAndColour() {

        String name = nameField.getText().trim();

        if (!name.isEmpty() && !name.equals(layer.getName())) {
            try {
                java.lang.reflect.Method setName;
                try {
                    setName = layer.getClass().getMethod(
                            "setName", String.class);
                } catch (NoSuchMethodException e) {
                    setName = org.pepsoft.worldpainter.layers.Layer.class
                            .getDeclaredMethod("setName", String.class);
                    setName.setAccessible(true);
                }
                setName.invoke(layer, name);
            } catch (ReflectiveOperationException | RuntimeException e) {
            }
        }

        if (colourPicked) {
            if (setColourOf(layer, chosenColour)) {
                colourPicked = false;
            }
        }
    }

    @Override
    public RiverLayersLayer createLayer() {
        return new RiverLayersLayer();
    }

    @Override
    public void setLayer(RiverLayersLayer layer) {
        super.setLayer(layer);
        reset();
    }

    @Override
    public void setContext(LayerEditor.LayerEditorContext context) {
        super.setContext(context);

        reset();
    }

    @Override
    public void reset() {

        int depth = DEFAULT_DEPTH;
        int steepness = DEFAULT_STEEPNESS;
        int bendErosion = DEFAULT_BEND_EROSION;
        int smoothWater = 0;
        java.util.List<MaterialRule> rules = new java.util.ArrayList<>();
        boolean cut = false;
        int cutAngle = 20;
        int cutWallAngle = 70;
        int roundedEdge = 3;
        boolean stagger = false;
        boolean falls = false;
        int fallDepth = 4;

        if (layer != null) {
            nameField.setText(layer.getName());
            chosenColour = colourOf(layer);
            colourPicked = false;
            showColour();
        }

        if (context != null && layer != null) {

            Dimension dimension = context.getDimension();

            ExporterSettings existing =
                    dimension.getLayerSettings(layer);

            if (existing instanceof RiverLayersSettings) {
                RiverLayersSettings settings =
                        (RiverLayersSettings) existing;

                depth = settings.getRiverDepth();
                steepness = settings.getRiverSteepness();
                bendErosion = settings.getBendErosion();
                smoothWater = settings.getSmoothWater();
                rules = settings.getMaterialRules();
                cut = settings.isCutIntoTerrain();
                cutAngle = settings.getCutAngleDegrees();
                cutWallAngle = settings.getCutWallAngleDegrees();
                roundedEdge = settings.getRoundedEdge();
                stagger = settings.isStaggerCut();
                falls = settings.isWaterfalls();
                fallDepth = settings.getWaterfallDepth();
            }
        }

        depthSlider.setValue(depth);
        steepnessSlider.setValue(steepness);
        bendErosionSlider.setValue(bendErosion);
        smoothWaterSlider.setValue(smoothWater);

        ruleModel.clear();
        for (MaterialRule rule : rules) {
            ruleModel.addElement(rule);
        }

        cutBox.setSelected(cut);
        cutAngleSpinner.setValue(cutAngle);
        cutWallAngleSpinner.setValue(90 - cutWallAngle);
        roundedEdgeSpinner.setValue(roundedEdge);
        staggerBox.setSelected(stagger);
        waterfallBox.setSelected(falls);
        waterfallDepthSpinner.setValue(fallDepth);
        fallUpdate.run();
    }

    @Override
    public void commit() {

        if (context == null || layer == null) {
            return;
        }

        applyNameAndColour();

        RiverLayersSettings settings = new RiverLayersSettings(layer);

        settings.setRiverDepth(depthSlider.getValue());
        settings.setRiverSteepness(steepnessSlider.getValue());
        settings.setBendErosion(bendErosionSlider.getValue());
        settings.setSmoothWater(smoothWaterSlider.getValue());
        settings.setMaterialRules(rules());
        settings.setCutIntoTerrain(cutBox.isSelected());
        settings.setCutAngleDegrees(
                spinnerValue(cutAngleSpinner));
        settings.setWaterfalls(waterfallBox.isSelected());
        settings.setWaterfallDepth(
                spinnerValue(waterfallDepthSpinner));
        settings.setCutWallAngleDegrees(
                90 - spinnerValue(cutWallAngleSpinner));
        settings.setStaggerCut(staggerBox.isSelected());
        settings.setRoundedEdge(
                spinnerValue(roundedEdgeSpinner));

        context.getDimension().setLayerSettings(layer, settings);
    }

    @Override
    public ExporterSettings getSettings() {

        RiverLayersSettings settings = new RiverLayersSettings(layer);

        settings.setRiverDepth(depthSlider.getValue());
        settings.setRiverSteepness(steepnessSlider.getValue());
        settings.setBendErosion(bendErosionSlider.getValue());
        settings.setSmoothWater(smoothWaterSlider.getValue());
        settings.setMaterialRules(rules());
        settings.setCutIntoTerrain(cutBox.isSelected());
        settings.setCutAngleDegrees(
                spinnerValue(cutAngleSpinner));
        settings.setWaterfalls(waterfallBox.isSelected());
        settings.setWaterfallDepth(
                spinnerValue(waterfallDepthSpinner));
        settings.setCutWallAngleDegrees(
                90 - spinnerValue(cutWallAngleSpinner));
        settings.setStaggerCut(staggerBox.isSelected());
        settings.setRoundedEdge(
                spinnerValue(roundedEdgeSpinner));

        return settings;
    }

    @Override
    public boolean isCommitAvailable() {
        return true;
    }

    /** The title WorldPainter's layer dialog shows while this editor is in it. */
    private static final String DIALOG_TITLE = "River layer settings";

    /**
     * WorldPainter titles every layer's dialog "Edit Layer Settings"; once
     * this editor is in its dialog, the dialog takes this layer's own title.
     */
    @Override
    public void addNotify() {
        super.addNotify();
        SwingUtilities.invokeLater(() -> {
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window instanceof Dialog) {
                ((Dialog) window).setTitle(DIALOG_TITLE);
            } else if (window instanceof Frame) {
                ((Frame) window).setTitle(DIALOG_TITLE);
            }
        });
    }

    /**
     * A spinner's value, including a number typed into it but not yet
     * confirmed: a spinner only takes typed text once it loses focus, so
     * pressing OK straight after typing would otherwise keep the old value.
     */
    private static int spinnerValue(JSpinner spinner) {
        try {
            spinner.commitEdit();
        } catch (java.text.ParseException e) {
            // Not a number: keep the last good value.
        }
        return ((Number) spinner.getValue()).intValue();
    }
}
