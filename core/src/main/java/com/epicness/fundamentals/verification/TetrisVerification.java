package com.epicness.fundamentals.verification;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.epicness.fundamentals.logic.fallingblocks.SrsPlusKickTable;
import com.epicness.fundamentals.logic.fallingblocks.TetrisChecks;
import com.epicness.fundamentals.logic.fallingblocks.TetrisPresets;

public final class TetrisVerification {

    private static final String SUCCESS =
        "Passed seeded bags, SRS+ kicks, line clears, hold, resize, timing, attack and custom-rules checks";

    private TetrisVerification() {
    }

    /**
     * Runs after libGDX initializes and the bundled assets are available.
     */
    public static void verify() {
        TetrisChecks.run(TetrisPresets.leagueInspired());
        Gdx.app.log("Verification", SUCCESS);
    }

    /**
     * Runs from the headless Gradle task with the filesystem path to the kick table.
     */
    public static void main(String[] args) {
        String table = new FileHandle(args[0]).readString("UTF-8");
        TetrisChecks.run(TetrisPresets.leagueInspired(new SrsPlusKickTable(table)));
        System.out.println(SUCCESS);
    }
}