package com.alex.test.village.villagers.lumberjack.data;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static com.alex.test.village.villagers.lumberjack.data.ToyForest.ACACIA;
import static com.alex.test.village.villagers.lumberjack.data.ToyForest.AZALEA_LEAF;
import static com.alex.test.village.villagers.lumberjack.data.ToyForest.CHERRY;
import static com.alex.test.village.villagers.lumberjack.data.ToyForest.DARK_OAK;
import static com.alex.test.village.villagers.lumberjack.data.ToyForest.JUNGLE;
import static com.alex.test.village.villagers.lumberjack.data.ToyForest.MANGROVE;
import static com.alex.test.village.villagers.lumberjack.data.ToyForest.OAK;
import static com.alex.test.village.villagers.lumberjack.data.ToyForest.SPRUCE;
import static com.alex.test.village.villagers.lumberjack.data.ToyForest.leafOf;

/**
 * Minecraft 1.21.1's tree growers, copied placer by placer (trunk, branches,
 * leaves) onto a {@link ToyForest}, with {@link Random} for Minecraft's random
 * source. Every tree stands on the ground at y 0 with its base at y 1 (a
 * mangrove's trunk starts on its roots). Each returns the packed base the
 * village scan would find: the bottom log of the trunk, or of its 2x2 corner.
 */
final class VanillaTrees {

    private VanillaTrees() {}

    private static final ToyForest.Skip BLOB =
            (r, sx, sz, x, y, z, range, large) -> x == range && z == range && (r.nextInt(2) == 0 || y == 0);
    private static final ToyForest.Skip CORNERS =
            (r, sx, sz, x, y, z, range, large) -> x == range && z == range && range > 0;

    private static int height(Random r, int base, int a, int b) {
        return base + r.nextInt(a + 1) + r.nextInt(b + 1);
    }

    /** Oak (4,2,0 / blob 2), birch (5,2,0 / 2), jungle (4,8,0 / 2), swamp oak (5,3,0 / 3). */
    static long blob(ToyForest f, Random r, int x, int z, int family, int base, int a, int b, int radius) {
        int h = height(r, base, a, b);
        for (int i = 0; i < h; i++) f.growLog(x, 1 + i, z, family, true);
        int ay = 1 + h;
        for (int i = 0; i >= -3; i--) {
            f.leavesRow(r, x, ay, z, Math.max(radius - 1 - i / 2, 0), i, false, leafOf(family), BLOB);
        }
        return TreeJudge.pack(x, 1, z);
    }

    static long oak(ToyForest f, Random r, int x, int z) {
        return blob(f, r, x, z, OAK, 4, 2, 0, 2);
    }

    /** Minecraft's bee nest: beside the trunk, one below the lowest leaf. */
    static void beeNest(ToyForest f, int x, int z, int top) {
        int lowestLeaf = top;
        for (int y = 1; y <= top + 3; y++) {
            boolean any = false;
            for (int dx = -3; dx <= 3 && !any; dx++) {
                for (int dz = -3; dz <= 3 && !any; dz++) {
                    any = f.at(x + dx, y, z + dz).kind() == TreeView.Kind.NATURAL_LEAF;
                }
            }
            if (any) {
                lowestLeaf = y;
                break;
            }
        }
        int y = Math.max(lowestLeaf - 1, 2);
        if (f.isAirOrLeaf(x, y, z + 1)) f.ground(x, y, z + 1);
    }

    /** Spruce: straight 5,2,1; spruce foliage radius 2-3, offset 0-2, bare trunk 1-2. */
    static long spruce(ToyForest f, Random r, int x, int z, int offset, int firstRadius) {
        int h = height(r, 5, 2, 1);
        for (int i = 0; i < h; i++) f.growLog(x, 1 + i, z, SPRUCE, true);
        int foliageHeight = Math.max(4, h - (1 + r.nextInt(2)));
        int foliageRadius = 2 + r.nextInt(2);
        int ay = 1 + h;
        int i = firstRadius;
        int j = 1;
        int k = 0;
        for (int l = offset; l >= -foliageHeight; --l) {
            f.leavesRow(r, x, ay, z, i, l, false, leafOf(SPRUCE), CORNERS);
            if (i >= j) {
                i = k;
                k = 1;
                j = Math.min(j + 1, foliageRadius);
            } else {
                ++i;
            }
        }
        return TreeJudge.pack(x, 1, z);
    }

    /** Pine: straight 6,4,0; pine foliage radius 1, offset 1, height 3-4. */
    static long pine(ToyForest f, Random r, int x, int z) {
        int h = height(r, 6, 4, 0);
        for (int i = 0; i < h; i++) f.growLog(x, 1 + i, z, SPRUCE, true);
        int foliageHeight = 3 + r.nextInt(2);
        int foliageRadius = 1 + r.nextInt(Math.max(h - foliageHeight + 1, 1));
        int offset = 1;
        int ay = 1 + h;
        int i = 0;
        for (int j = offset; j >= offset - foliageHeight; --j) {
            f.leavesRow(r, x, ay, z, i, j, false, leafOf(SPRUCE), CORNERS);
            if (i >= 1 && j == offset - foliageHeight + 1) {
                --i;
            } else if (i < foliageRadius) {
                ++i;
            }
        }
        return TreeJudge.pack(x, 1, z);
    }

    // ------------------------------------------------------------------ fancy oak

    private record Cluster(int x, int y, int z, int branchBase) {}

    /** Fancy oak: fancy trunk 3,11,0; fancy foliage radius 2, offset 4, height 4. */
    static long fancyOak(ToyForest f, Random r, int px, int pz) {
        int py = 1;
        int freeTreeHeight = height(r, 3, 11, 0);
        int j = freeTreeHeight + 2;
        int k = (int) Math.floor(j * 0.618);
        int i1 = py + k;
        int j1 = j - 5;
        List<Cluster> list = new ArrayList<>();
        list.add(new Cluster(px, py + j1, pz, i1));
        for (; j1 >= 0; j1--) {
            float shape = treeShape(j, j1);
            if (shape < 0.0F) continue;
            double d2 = shape * (r.nextFloat() + 0.328);
            double d3 = (r.nextFloat() * 2.0F) * Math.PI;
            int bx = px + (int) Math.floor(d2 * Math.sin(d3) + 0.5);
            int by = py + j1 - 1;
            int bz = pz + (int) Math.floor(d2 * Math.cos(d3) + 0.5);
            if (!limb(f, bx, by, bz, bx, by + 5, bz, false)) continue;
            int l1 = px - bx;
            int i2 = pz - bz;
            double d6 = by - Math.sqrt(l1 * l1 + i2 * i2) * 0.381;
            int j2 = d6 > i1 ? i1 : (int) d6;
            if (limb(f, px, j2, pz, bx, by, bz, false)) list.add(new Cluster(bx, by, bz, j2));
        }
        limb(f, px, py, pz, px, py + k, pz, true);
        for (Cluster c : list) {
            boolean atTrunk = c.x == px && c.y == c.branchBase && c.z == pz;
            if (!atTrunk && c.branchBase - py >= j * 0.2) limb(f, px, c.branchBase, pz, c.x, c.y, c.z, true);
        }
        for (Cluster c : list) {
            if (c.branchBase - py < j * 0.2) continue;
            for (int i = 4; i >= 0; --i) {
                int radius = 2 + (i != 4 && i != 0 ? 1 : 0);
                f.leavesRow(r, c.x, c.y, c.z, radius, i, false, leafOf(OAK),
                        (rr, sx, sz, x, y, z, range, large) -> (x + 0.5F) * (x + 0.5F) + (z + 0.5F) * (z + 0.5F) > range * range);
            }
        }
        return TreeJudge.pack(px, py, pz);
    }

    private static float treeShape(int height, int y) {
        if (y < height * 0.3F) return -1.0F;
        float half = height / 2.0F;
        float fromMiddle = half - y;
        float width = (float) Math.sqrt(half * half - fromMiddle * fromMiddle);
        if (fromMiddle == 0.0F) {
            width = half;
        } else if (Math.abs(fromMiddle) >= half) {
            return 0.0F;
        }
        return width * 0.5F;
    }

    /** {@code FancyTrunkPlacer.makeLimb}: a line of logs, lying along its longest flat axis. */
    private static boolean limb(ToyForest f, int sx, int sy, int sz, int ex, int ey, int ez, boolean place) {
        int dx = ex - sx;
        int dy = ey - sy;
        int dz = ez - sz;
        int steps = Math.max(Math.abs(dx), Math.max(Math.abs(dy), Math.abs(dz)));
        float fx = steps == 0 ? 0 : dx / (float) steps;
        float fy = steps == 0 ? 0 : dy / (float) steps;
        float fz = steps == 0 ? 0 : dz / (float) steps;
        for (int j = 0; j <= steps; ++j) {
            int x = sx + (int) Math.floor(0.5F + j * fx);
            int y = sy + (int) Math.floor(0.5F + j * fy);
            int z = sz + (int) Math.floor(0.5F + j * fz);
            if (place) {
                int ax = Math.abs(x - sx);
                int az = Math.abs(z - sz);
                f.growLog(x, y, z, OAK, Math.max(ax, az) == 0);
            } else if (!f.isAirOrLeaf(x, y, z)) {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------------ acacia

    /** Acacia: forking trunk 5,2,2; acacia foliage radius 2. */
    static long acacia(ToyForest f, Random r, int px, int pz) {
        int py = 1;
        int h = height(r, 5, 2, 2);
        int[] dir = randomDirection(r);
        int i = h - r.nextInt(4) - 1;
        int j = 3 - r.nextInt(3);
        int k = px;
        int l = pz;
        int top = Integer.MIN_VALUE;
        for (int i1 = 0; i1 < h; ++i1) {
            int y = py + i1;
            if (i1 >= i && j > 0) {
                k += dir[0];
                l += dir[1];
                --j;
            }
            if (f.growLog(k, y, l, ACACIA, true)) top = y + 1;
        }
        List<int[]> attachments = new ArrayList<>();
        if (top != Integer.MIN_VALUE) attachments.add(new int[] {k, top, l, 1});
        k = px;
        l = pz;
        int[] dir1 = randomDirection(r);
        if (dir1[0] != dir[0] || dir1[1] != dir[1]) {
            int k2 = i - r.nextInt(2) - 1;
            int l1 = 1 + r.nextInt(3);
            top = Integer.MIN_VALUE;
            for (int i2 = k2; i2 < h && l1 > 0; --l1) {
                if (i2 >= 1) {
                    int y = py + i2;
                    k += dir1[0];
                    l += dir1[1];
                    if (f.growLog(k, y, l, ACACIA, true)) top = y + 1;
                }
                ++i2;
            }
            if (top != Integer.MIN_VALUE) attachments.add(new int[] {k, top, l, 0});
        }
        ToyForest.Skip skip = (rr, sx, sz, x, y, z, range, large) -> y == 0
                ? (x > 1 || z > 1) && x != 0 && z != 0
                : x == range && z == range && range > 0;
        for (int[] a : attachments) {
            int radiusOffset = a[3];
            f.leavesRow(r, a[0], a[1], a[2], 2 + radiusOffset, -1, false, leafOf(ACACIA), skip);
            f.leavesRow(r, a[0], a[1], a[2], 1, 0, false, leafOf(ACACIA), skip);
            f.leavesRow(r, a[0], a[1], a[2], 2 + radiusOffset - 1, 0, false, leafOf(ACACIA), skip);
        }
        return TreeJudge.pack(px, py, pz);
    }

    private static int[] randomDirection(Random r) {
        return switch (r.nextInt(4)) {
            case 0 -> new int[] {0, -1};
            case 1 -> new int[] {0, 1};
            case 2 -> new int[] {-1, 0};
            default -> new int[] {1, 0};
        };
    }

    // ------------------------------------------------------------------ random spread (azalea, mangrove)

    private static void randomSpread(ToyForest f, Random r, int x, int y, int z, int radius, int height,
                                     int attempts, int leafId) {
        for (int i = 0; i < attempts; ++i) {
            f.leaf(x + r.nextInt(radius) - r.nextInt(radius),
                    y + r.nextInt(height) - r.nextInt(height),
                    z + r.nextInt(radius) - r.nextInt(radius), leafId);
        }
    }

    /** Azalea: bending trunk 4,2,0 (leaves from 3 up, bend 1-2); random spread radius 3, height 2, 50 tries. */
    static long azalea(ToyForest f, Random r, int px, int pz) {
        int py = 1;
        int h = height(r, 4, 2, 0);
        int[] dir = randomDirection(r);
        int i = h - 1;
        int x = px;
        int y = py;
        int z = pz;
        List<int[]> attachments = new ArrayList<>();
        for (int j = 0; j <= i; ++j) {
            if (j + 1 >= i + r.nextInt(2)) {
                x += dir[0];
                z += dir[1];
            }
            f.growLog(x, y, z, OAK, true);
            if (j >= 3) attachments.add(new int[] {x, y, z});
            y++;
        }
        int bend = 1 + r.nextInt(2);
        for (int l = 0; l <= bend; ++l) {
            f.growLog(x, y, z, OAK, true);
            attachments.add(new int[] {x, y, z});
            x += dir[0];
            z += dir[1];
        }
        for (int[] a : attachments) randomSpread(f, r, a[0], a[1], a[2], 3, 2, 50, AZALEA_LEAF);
        return TreeJudge.pack(px, py, pz);
    }

    /**
     * Mangrove: roots raise the trunk 1-3 (roots under it and on its four
     * sides, spreading down); upwards branching trunk 2,1,4 (or 4,1,9 tall),
     * branch on half the logs, 1-4 (or 1-6) steps; random spread radius 3,
     * height 2, 70 tries.
     */
    static long mangrove(ToyForest f, Random r, int px, int pz, boolean tall) {
        int rise = 1 + r.nextInt(3);
        int py = 1 + rise;
        f.ground(px, py - 1, pz);
        for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            for (int step = 1; step <= rise + 1; step++) f.ground(px + d[0] * step, py - step + 1, pz + d[1] * step);
            for (int y = 1; y < py - 1; y++) f.ground(px + d[0] * (rise + 1), y, pz + d[1] * (rise + 1));
        }
        for (int y = 1; y < py - 1; y++) f.ground(px, y, pz);

        int h = tall ? height(r, 4, 1, 9) : height(r, 2, 1, 4);
        int maxSteps = tall ? 6 : 4;
        List<int[]> attachments = new ArrayList<>();
        for (int i = 0; i < h; ++i) {
            int y = py + i;
            if (f.growLog(px, y, pz, MANGROVE, true) && i < h - 1 && r.nextFloat() < 0.5F) {
                int[] dir = randomDirection(r);
                int len = r.nextInt(2);
                int branchPos = Math.max(0, len - r.nextInt(2) - 1);
                int steps = 1 + r.nextInt(maxSteps);
                int top = y + branchPos;
                int bx = px;
                int bz = pz;
                for (int l = branchPos; l < h && steps > 0; ++l, --steps) {
                    if (l >= 1) {
                        int by = y + l;
                        bx += dir[0];
                        bz += dir[1];
                        top = by;
                        if (f.growLog(bx, by, bz, MANGROVE, true)) top = by + 1;
                        attachments.add(new int[] {bx, by, bz});
                    }
                }
                if (top - y > 1) {
                    attachments.add(new int[] {bx, top, bz});
                    attachments.add(new int[] {bx, top - 2, bz});
                }
            }
            if (i == h - 1) attachments.add(new int[] {px, y + 1, pz});
        }
        for (int[] a : attachments) randomSpread(f, r, a[0], a[1], a[2], 3, 2, 70, leafOf(MANGROVE));
        return TreeJudge.pack(px, py, pz);
    }

    // ------------------------------------------------------------------ cherry

    /** Cherry: cherry trunk 7,1,0, 1-3 branches out 2-4; cherry foliage radius 4, height 5. */
    static long cherry(ToyForest f, Random r, int px, int pz) {
        int py = 1;
        int h = height(r, 7, 1, 0);
        int i = Math.max(0, h - 1 + (-4 + r.nextInt(2)));
        int j = Math.max(0, h - 1 + (-4 + r.nextInt(2)));
        if (j >= i) ++j;
        int count = 1 + r.nextInt(3);
        boolean three = count == 3;
        boolean two = count >= 2;
        int l = three ? h : two ? Math.max(i, j) + 1 : i + 1;
        for (int i1 = 0; i1 < l; ++i1) f.growLog(px, py + i1, pz, CHERRY, true);
        List<int[]> attachments = new ArrayList<>();
        if (three) attachments.add(new int[] {px, py + l, pz});
        int[] dir = randomDirection(r);
        attachments.add(cherryBranch(f, r, h, px, py, pz, dir, i, i < l - 1));
        if (two) attachments.add(cherryBranch(f, r, h, px, py, pz, new int[] {-dir[0], -dir[1]}, j, j < l - 1));
        ToyForest.Skip skip = (rr, sx, sz, x, y, z, range, large) -> {
            if (y == -1 && (x == range || z == range) && rr.nextFloat() < 0.25F) return true;
            boolean corner = x == range && z == range;
            return range > 2
                    ? corner || x + z > range * 2 - 2 && rr.nextFloat() < 0.5F
                    : corner && rr.nextFloat() < 0.5F;
        };
        for (int[] a : attachments) {
            int radius = 3;
            f.leavesRow(r, a[0], a[1], a[2], radius - 2, 2, false, leafOf(CHERRY), skip);
            f.leavesRow(r, a[0], a[1], a[2], radius - 1, 1, false, leafOf(CHERRY), skip);
            f.leavesRow(r, a[0], a[1], a[2], radius, 0, false, leafOf(CHERRY), skip);
            f.leavesRow(r, a[0], a[1], a[2], radius, -1, false, leafOf(CHERRY), skip);
            f.leavesRow(r, a[0], a[1], a[2], radius - 1, -2, false, leafOf(CHERRY), skip);
        }
        return TreeJudge.pack(px, py, pz);
    }

    private static int[] cherryBranch(ToyForest f, Random r, int h, int px, int py, int pz, int[] dir,
                                      int start, boolean doubleBranch) {
        int x = px;
        int y = py + start;
        int z = pz;
        int endY = h - 1 + (-1 + r.nextInt(2));
        boolean longer = doubleBranch || endY < start;
        int out = 2 + r.nextInt(3) + (longer ? 1 : 0);
        int ex = px + dir[0] * out;
        int ey = py + endY;
        int ez = pz + dir[1] * out;
        int first = longer ? 2 : 1;
        for (int n = 0; n < first; ++n) {
            x += dir[0];
            z += dir[1];
            f.growLog(x, y, z, CHERRY, false);
        }
        int up = ey > y ? 1 : -1;
        while (true) {
            int manhattan = Math.abs(ex - x) + Math.abs(ey - y) + Math.abs(ez - z);
            if (manhattan == 0) return new int[] {ex, ey + 1, ez};
            float chance = (float) Math.abs(ey - y) / (float) manhattan;
            boolean vertical = r.nextFloat() < chance;
            if (vertical) {
                y += up;
            } else {
                x += dir[0];
                z += dir[1];
            }
            f.growLog(x, y, z, CHERRY, vertical);
        }
    }

    // ------------------------------------------------------------------ 2x2 trees

    /** Dark oak: dark oak trunk 6,2,1 (top leans up to 2, side columns hang round the first square); dark oak foliage. */
    static long darkOak(ToyForest f, Random r, int px, int pz) {
        int py = 1;
        int h = height(r, 6, 2, 1);
        int[] dir = randomDirection(r);
        int i = h - r.nextInt(4);
        int j = 2 - r.nextInt(3);
        int j1 = px;
        int k1 = pz;
        int l1 = py + h - 1;
        for (int i2 = 0; i2 < h; ++i2) {
            if (i2 >= i && j > 0) {
                j1 += dir[0];
                k1 += dir[1];
                --j;
            }
            int y = py + i2;
            if (f.isAirOrLeaf(j1, y, k1)) {
                f.growLog(j1, y, k1, DARK_OAK, true);
                f.growLog(j1 + 1, y, k1, DARK_OAK, true);
                f.growLog(j1, y, k1 + 1, DARK_OAK, true);
                f.growLog(j1 + 1, y, k1 + 1, DARK_OAK, true);
            }
        }
        List<int[]> attachments = new ArrayList<>();
        attachments.add(new int[] {j1, l1, k1, 1});
        for (int l2 = -1; l2 <= 2; ++l2) {
            for (int i3 = -1; i3 <= 2; ++i3) {
                if ((l2 < 0 || l2 > 1 || i3 < 0 || i3 > 1) && r.nextInt(3) <= 0) {
                    int length = r.nextInt(3) + 2;
                    for (int k2 = 0; k2 < length; ++k2) f.growLog(px + l2, l1 - k2 - 1, pz + i3, DARK_OAK, true);
                    attachments.add(new int[] {j1 + l2, l1, k1 + i3, 0});
                }
            }
        }
        for (int[] a : attachments) {
            boolean large = a[3] == 1;
            ToyForest.Skip skip = (rr, sx, sz, x, y, z, range, lg) -> {
                if (y == 0 && lg && (sx == -range || sx >= range) && (sz == -range || sz >= range)) return true;
                if (y == -1 && !lg) return x == range && z == range;
                return y == 1 && x + z > range * 2 - 2;
            };
            if (large) {
                f.leavesRow(r, a[0], a[1], a[2], 2, -1, true, leafOf(DARK_OAK), skip);
                f.leavesRow(r, a[0], a[1], a[2], 3, 0, true, leafOf(DARK_OAK), skip);
                f.leavesRow(r, a[0], a[1], a[2], 2, 1, true, leafOf(DARK_OAK), skip);
                if (r.nextBoolean()) f.leavesRow(r, a[0], a[1], a[2], 0, 2, true, leafOf(DARK_OAK), skip);
            } else {
                f.leavesRow(r, a[0], a[1], a[2], 2, -1, false, leafOf(DARK_OAK), skip);
                f.leavesRow(r, a[0], a[1], a[2], 1, 0, false, leafOf(DARK_OAK), skip);
            }
        }
        return TreeJudge.pack(px, py, pz);
    }

    /** {@code GiantTrunkPlacer}: four columns, the first one block taller. Returns the height. */
    private static int giantTrunk(ToyForest f, int px, int py, int pz, int h, int family) {
        for (int i = 0; i < h; ++i) {
            f.growLog(px, py + i, pz, family, true);
            if (i < h - 1) {
                f.growLog(px + 1, py + i, pz, family, true);
                f.growLog(px + 1, py + i, pz + 1, family, true);
                f.growLog(px, py + i, pz + 1, family, true);
            }
        }
        return h;
    }

    /** Mega spruce: giant trunk 13,2,14; mega pine foliage radius 0, crown 13-17 (3-7 for mega pine). */
    static long megaSpruce(ToyForest f, Random r, int px, int pz, boolean pine) {
        int py = 1;
        int h = giantTrunk(f, px, py, pz, height(r, 13, 2, 14), SPRUCE);
        int foliageHeight = pine ? 3 + r.nextInt(5) : 13 + r.nextInt(5);
        int ay = py + h;
        int previous = 0;
        ToyForest.Skip skip = (rr, sx, sz, x, y, z, range, large) -> x + z >= 7 || x * x + z * z > range * range;
        for (int j = ay - foliageHeight; j <= ay; ++j) {
            int k = ay - j;
            int l = (int) Math.floor((float) k / (float) foliageHeight * 3.5F);
            int radius = k > 0 && l == previous && (j & 1) == 0 ? l + 1 : l;
            f.leavesRow(r, px, j, pz, radius, 0, true, leafOf(SPRUCE), skip);
            previous = l;
        }
        return TreeJudge.pack(px, py, pz);
    }

    /** Mega jungle: giant trunk 10,2,19 plus branches from inside the trunk out and up; mega jungle foliage. */
    static long megaJungle(ToyForest f, Random r, int px, int pz) {
        int py = 1;
        int h = giantTrunk(f, px, py, pz, height(r, 10, 2, 19), JUNGLE);
        List<int[]> attachments = new ArrayList<>();
        attachments.add(new int[] {px, py + h, pz, 0, 1});
        for (int i = h - 2 - r.nextInt(4); i > h / 2; i -= 2 + r.nextInt(4)) {
            float angle = r.nextFloat() * (float) (Math.PI * 2);
            int bx = 0;
            int bz = 0;
            for (int l = 0; l < 5; ++l) {
                bx = (int) (1.5F + Math.cos(angle) * l);
                bz = (int) (1.5F + Math.sin(angle) * l);
                f.growLog(px + bx, py + i - 3 + l / 2, pz + bz, JUNGLE, true);
            }
            attachments.add(new int[] {px + bx, py + i, pz + bz, -2, 0});
        }
        ToyForest.Skip skip = (rr, sx, sz, x, y, z, range, large) -> x + z >= 7 || x * x + z * z > range * range;
        for (int[] a : attachments) {
            boolean large = a[4] == 1;
            int rows = large ? 2 : 1 + r.nextInt(2);
            for (int j = 0; j >= -rows; --j) {
                f.leavesRow(r, a[0], a[1], a[2], 2 + a[3] + 1 - j, j, large, leafOf(JUNGLE), skip);
            }
        }
        return TreeJudge.pack(px, py, pz);
    }

    /** Jungle bush: one log, bush leaves round it. */
    static long jungleBush(ToyForest f, Random r, int px, int pz) {
        f.growLog(px, 1, pz, JUNGLE, true);
        for (int y = 0; y <= 2; y++) {
            int radius = 2 - y;
            f.leavesRow(r, px, 1, pz, radius, y, false, leafOf(OAK),
                    (rr, sx, sz, x, ly, z, range, large) -> x == range && z == range && rr.nextInt(2) == 0);
        }
        return TreeJudge.pack(px, 1, pz);
    }
}
