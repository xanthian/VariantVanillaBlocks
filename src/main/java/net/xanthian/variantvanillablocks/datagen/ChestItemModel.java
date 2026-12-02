package net.xanthian.variantvanillablocks.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/** Shared chest inventory geometry, retaining the existing chest-sheet UVs and display transforms. */
final class ChestItemModel {
    private static final String[] FACES = {"north", "east", "south", "west", "up", "down"};

    private ChestItemModel() { }

    static JsonObject generate() {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "block/block");
        JsonArray elements = new JsonArray();
        elements.add(box(new double[]{1, 0, 1}, new double[]{15, 10, 15},
                new double[][]{{3.5, 8.25, 7, 10.75}, {0, 8.25, 3.5, 10.75}, {10.5, 8.25, 14, 10.75},
                        {7, 8.25, 10.5, 10.75}, {7, 4.75, 10.5, 8.25}, {3.5, 0, 7, 3.5}},
                new int[]{180, 180, 180, 180, 0, 0}));
        elements.add(box(new double[]{1, 9, 1}, new double[]{15, 14, 15},
                new double[][]{{10.5, 3.5, 14, 4.75}, {0, 3.5, 3.5, 4.75}, {0, 3.5, 3.5, 4.75},
                        {7, 3.5, 10.5, 4.75}, {7, 0, 10.5, 3.5}, {7, 0, 10.5, 3.5}},
                new int[]{180, 180, 0, 180, 0, 0}));
        elements.add(box(new double[]{7, 7, 0}, new double[]{9, 11, 1},
                new double[][]{{0.25, 0.25, 0.75, 1.25}, {0, 0.25, 0.25, 1.25}, {1, 0.25, 1.5, 1.25},
                        {0.75, 0.25, 1, 1.25}, {0, 0.25, 0.75, 0.5}, {0, 0.75, 1.25, 0.5}},
                new int[]{180, 0, 0, 0, 0, 0}));
        model.add("elements", elements);
        JsonObject display = new JsonObject();
        for (String hand : new String[]{"righthand", "lefthand"}) {
            display.add("thirdperson_" + hand, transform(new double[]{75, 45, 0}, new double[]{0, 2.5, 0}, 0.375));
            display.add("firstperson_" + hand, transform(new double[]{0, hand.equals("righthand") ? 45 : 225, 0}, null, 0.4));
        }
        display.add("ground", transform(null, new double[]{0, 3, 0}, 0.25));
        display.add("gui", transform(new double[]{30, 225, 0}, null, 0.625));
        display.add("head", transform(null, new double[]{0, 0.5, 0}, null));
        display.add("fixed", transform(null, null, 0.5));
        model.add("display", display);
        return model;
    }

    private static JsonObject box(double[] from, double[] to, double[][] uv, int[] rotations) {
        JsonObject box = new JsonObject();
        box.add("from", vector(from));
        box.add("to", vector(to));
        JsonObject faces = new JsonObject();
        for (int i = 0; i < FACES.length; i++) {
            JsonObject face = new JsonObject();
            face.add("uv", vector(uv[i]));
            if (rotations[i] != 0) face.addProperty("rotation", rotations[i]);
            face.addProperty("texture", "#chest");
            faces.add(FACES[i], face);
        }
        box.add("faces", faces);
        return box;
    }

    private static JsonObject transform(double[] rotation, double[] translation, Double scale) {
        JsonObject transform = new JsonObject();
        if (rotation != null) transform.add("rotation", vector(rotation));
        if (translation != null) transform.add("translation", vector(translation));
        if (scale != null) transform.add("scale", vector(new double[]{scale, scale, scale}));
        return transform;
    }

    private static JsonArray vector(double[] coordinates) {
        JsonArray result = new JsonArray();
        for (double coordinate : coordinates) result.add(coordinate);
        return result;
    }
}
