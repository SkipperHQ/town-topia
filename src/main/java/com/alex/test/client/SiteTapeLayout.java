package com.alex.test.client;

import java.util.ArrayList;
import java.util.List;

/**
 * Where the construction tape's posts stand round an ordered build: in the ring of cells just
 * outside the site, at the four corners and evenly between them, never more than a given
 * number of blocks apart. No Minecraft here, so it is unit tested.
 */
final class SiteTapeLayout {
    private SiteTapeLayout() {}

    /**
     * The posts in order round the site (north side west to east, then east, south, west), each
     * as a cell's x and z. The site's own cells run from {@code originX, originZ} for
     * {@code sizeX} by {@code sizeZ}.
     */
    static int[][] posts(int originX, int originZ, int sizeX, int sizeZ, int maxSpan) {
        int minX = originX - 1, minZ = originZ - 1;
        int maxX = originX + Math.max(1, sizeX), maxZ = originZ + Math.max(1, sizeZ);
        int span = Math.max(1, maxSpan);
        int[][] corners = {{minX, minZ}, {maxX, minZ}, {maxX, maxZ}, {minX, maxZ}};
        List<int[]> out = new ArrayList<>();
        for (int side = 0; side < 4; side++) {
            int[] a = corners[side], b = corners[(side + 1) % 4];
            int length = Math.abs(b[0] - a[0]) + Math.abs(b[1] - a[1]);
            int spans = (length + span - 1) / span;
            int stepX = Integer.signum(b[0] - a[0]), stepZ = Integer.signum(b[1] - a[1]);
            for (int i = 0; i < spans; i++) {
                int at = Math.round(i * length / (float) spans);
                out.add(new int[] {a[0] + stepX * at, a[1] + stepZ * at});
            }
        }
        return out.toArray(new int[0][]);
    }
}
