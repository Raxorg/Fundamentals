package com.epicness.fundamentals.verification;

import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.utils.IntArray;
import com.epicness.fundamentals.logic.navigation.FlowField;

/**
 * Public API checks on a plain grid, independent of any game's world or terrain.
 */
public final class FlowFieldVerification {

    public static void verify() {
        FlowField dense = new FlowField(), sparse = new FlowField();
        FlowField.Inputs inputs = new FlowField.Inputs();
        inputs.block(0, -1, 0, 1);
        inputs.block(-8, 0);
        inputs.goal(-8, 0);
        inputs.goal(6, -1, 7, 1);
        inputs.goal(-6, -1, -6, 1);
        IntArray columns = IntArray.with(-9, -8, -7, -6, -5, -1, 0, 1, 5, 6, 7, 8);
        IntArray rows = IntArray.with(-3, -2, -1, 0, 1, 2, 3);
        dense.rebuild(-9, -3, 18, 7, inputs);
        sparse.rebuild(columns, rows, inputs);
        columns.clear();
        rows.clear();
        GridPoint2 step = new GridPoint2();
        for (int j = 0; j < sparse.rowCount(); j++) {
            for (int i = 0; i < sparse.columnCount(); i++) {
                int x = sparse.columnAt(i), y = sparse.rowAt(j);
                require(dense.isReachable(x, y) == sparse.isReachable(x, y)
                    && dense.distance(x, y) == sparse.distance(x, y)
                    && dense.selectedGoal(x, y) == sparse.selectedGoal(x, y), "Dense and sparse routes differ");
                checkStep(dense, x, y, step);
                checkStep(sparse, x, y, step);
            }
        }
        require(sparse.selectedGoal(0, 2) == 1 && sparse.distance(0, 2) == 7, "Goal tie or blocked priority");
        require(!sparse.isGoal(-8, 0) && !sparse.isReachable(-8, 0), "Blocked goal");
        require(!sparse.isReachable(3, 0) && sparse.selectedGoal(3, 0) == -1, "Skipped coordinate");
        require(sparse.nextWaypoint(1, 0, step) && step.x == 5 && step.y == 0, "Long waypoint");

        inputs.clear();
        inputs.goal(2, 0);
        inputs.block(0, -1, 0, 1);
        dense.rebuild(-2, -2, 5, 5, inputs);
        require(dense.distance(-2, 0) == 8, "Obstacle detour");
        inputs.block(0, -2, 0, 2);
        dense.rebuild(-2, -2, 5, 5, inputs);
        require(!dense.isReachable(-2, 0) && dense.selectedGoal(-2, 0) == -1, "Unreachable goal");
        inputs.clear();
        dense.rebuild(-2, -2, 5, 5, inputs);
        require(!dense.isGoal(2, 0) && !dense.nextWaypoint(1, 0, step)
            && dense.distance(1, 0) == Long.MAX_VALUE, "Empty rebuild");
        inputs.goal(Integer.MAX_VALUE, 0);
        sparse.rebuild(IntArray.with(Integer.MIN_VALUE, Integer.MAX_VALUE), IntArray.with(0), inputs);
        require(sparse.distance(Integer.MIN_VALUE, 0) == 4294967295L, "Overflow in edge length");
        checkInvalidGrids(dense, inputs);
        System.out.println("Flow field verification passed");
    }

    private static void checkInvalidGrids(FlowField field, FlowField.Inputs inputs) {
        inputs.clear();
        try {
            field.rebuild(0, 0, 65536, 65536, inputs);
            throw new AssertionError("Accepted overflowing dimensions");
        } catch (IllegalArgumentException expected) {
            // The product must be checked before allocating axes or grid buffers.
        }
        try {
            field.rebuild(Integer.MAX_VALUE, 0, 2, 1, inputs);
            throw new AssertionError("Accepted overflowing coordinates");
        } catch (IllegalArgumentException expected) {
            // A valid cell count can still overflow the last coordinate.
        }
        try {
            field.rebuild(IntArray.with(-1, 0, 0), IntArray.with(1), inputs);
            throw new AssertionError("Accepted duplicate axis");
        } catch (IllegalArgumentException expected) {
            // Zero-length edges are invalid.
        }
    }

    private static void checkStep(FlowField field, int x, int y, GridPoint2 step) {
        boolean moves = field.nextWaypoint(x, y, step);
        require(moves == (field.isReachable(x, y) && !field.isGoal(x, y)), "Unexpected waypoint");
        if (!moves) return;
        int length = Math.abs(step.x - x) + Math.abs(step.y - y);
        require((step.x == x || step.y == y) && length > 0
            && field.distance(x, y) == field.distance(step.x, step.y) + length
            && field.selectedGoal(x, y) == field.selectedGoal(step.x, step.y), "Invalid waypoint");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}