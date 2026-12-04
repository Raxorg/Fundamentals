# Falling-block games

After libGDX initializes, use `TetrisPresets.leagueInspired()` and a fresh `TetrisPresets.newBag()` for each `FallingBlocksEngine`. The preset loads the default SRS+ offsets from [`fundamentals/tetris/srs-plus.properties`](../../../../../../../../../assets/fundamentals/tetris/srs-plus.properties). To supply your own rotation policy or use the engine outside libGDX, pass a kick policy to `TetrisPresets.leagueInspired(kicks)`.

The core JAR includes the table. For HTML/GWT, copy it to `assets/fundamentals/tetris/srs-plus.properties` in your app so libGDX can preload it.

Run `./gradlew :core:verifyTetris` for headless checks of the engine and bundled kick table.
To run the same checks with an active libGDX backend, call `TetrisVerification.verify()` after libGDX initializes.