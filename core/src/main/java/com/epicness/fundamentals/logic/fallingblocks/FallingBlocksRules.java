package com.epicness.fundamentals.logic.fallingblocks;

import java.util.Objects;

/** Configure before creating a board. Time settings use simulation ticks and gravity uses cells per tick. */
public final class FallingBlocksRules<P extends BlockPiece> implements Cloneable {
    private static final int[] IN_PLACE = {0, 0};

    @FunctionalInterface
    public interface Kicks<P extends BlockPiece> {
        /** Returns read-only, ordered dx,dy pairs. An empty array disallows the turn. */
        int[] offsets(P piece, int from, int to);
    }

    public Kicks<P> kicks = (piece, from, to) -> IN_PLACE;
    public int ticksPerSecond = 60, bufferRows = 4, minColumns = 1;
    public int spawnColumnOffset = 0, spawnRowOffset = 1;
    public int lockTicks = 30, moveResetLimit = 15;
    public double spawnFallFraction = 0, gravity = 0.02, gravityIncreasePerSecond = 0;
    public int gravityMarginTicks = 0;
    public int dasTicks = 10, arrTicks = 2, softDropFactor = 6;
    public double softDropMinimum = 0.05;
    public int extraRotationLimit = 0;
    public double extraRotationGravity = 0;
    public boolean clutchClear, immobileMinis;
    public P cornerSpinPiece;
    public int fullSpinKick = -1;

    public int[] clearAttack = {0}, miniAttack = {0}, spinAttack = {0};
    public int extraLineAttack = 0, difficultClearRows = 4;
    public int allClearAttack = 0, backToBackBonus = 0, surgeThreshold = Integer.MAX_VALUE, surgeBase = 0;
    public int attackMarginTicks = 0;
    public double attackIncreasePerSecond = 0, comboMultiplier = 0, comboMinimumLog = 0;

    @SuppressWarnings("unchecked")
    FallingBlocksRules<P> snapshot() {
        Objects.requireNonNull(kicks, "kicks");
        if (ticksPerSecond < 1 || minColumns < 1 || bufferRows < 0 || lockTicks < 1 ||
            moveResetLimit < 0 || dasTicks < 0 || arrTicks < 0 || softDropFactor < 1 ||
            extraRotationLimit < 0 || difficultClearRows < 1 || gravityMarginTicks < 0 || attackMarginTicks < 0 ||
            !nonnegative(spawnFallFraction) || !nonnegative(gravity) || !nonnegative(gravityIncreasePerSecond) ||
            !nonnegative(softDropMinimum) || !nonnegative(extraRotationGravity) ||
            !nonnegative(attackIncreasePerSecond) || !nonnegative(comboMultiplier) || !nonnegative(comboMinimumLog)) {
            throw new IllegalArgumentException("Invalid falling-block rules");
        }
        try {
            FallingBlocksRules<P> copy = (FallingBlocksRules<P>) super.clone();
            copy.clearAttack = copyTable(clearAttack);
            copy.miniAttack = copyTable(miniAttack);
            copy.spinAttack = copyTable(spinAttack);
            return copy;
        } catch (CloneNotSupportedException impossible) {
            throw new AssertionError(impossible);
        }
    }

    private static int[] copyTable(int[] table) {
        if (table.length == 0) throw new IllegalArgumentException("Attack tables require an entry for zero lines");
        return table.clone();
    }

    private static boolean nonnegative(double value) {
        return Double.isFinite(value) && value >= 0;
    }
}