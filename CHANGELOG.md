# Changelog

## 0.3.0 — Building Blocks

### Highlights

- Build one `FlowField` for many agents. Dense and sparse grids support obstacles, multiple goals and deterministic tie breaking.
- Create falling-block games with seeded piece bags, SRS+ kicks, hold, scoring and customizable rules. See the [engine guide](core/src/main/java/com/epicness/fundamentals/logic/fallingblocks/readme.md).
- Configure the viewport per game, clip sprites to polygons, and use Dual Kawase bloom while preserving alpha.
- Use the new camera and profiler handlers, ray casting utilities, `NinePatchPlus` and controller demo.
- Load shared assets from the desktop JAR, the GWT preloader or the Android assets AAR. See [platform setup](README.md#platform-setup).

### Upgrading from 0.2.0

Set `fundamentalsVersion=0.3.0` in `gradle.properties`. Keep the JitPack coordinates `com.github.Raxorg:Fundamentals`. Recompile your game after making these changes.

**Viewports.** For the original 800 × 800 minimum world size, keep `new SharedResources()`. If you construct the screen directly, replace `new SharedScreen()` with `new SharedScreen(SharedConstants.DEFAULT_VIEWPORT_SIZE)`. For a custom size, use the screen's dimensions throughout the game.

```java
SharedResources resources = new SharedResources(1280f, 720f);
ViewportSize size = resources.getScreen().getViewportSize();
float centerX = size.halfWidth;
float centerY = size.halfHeight;
```

Replace `VIEWPORT_WIDTH`, `VIEWPORT_HEIGHT`, `VIEWPORT_HALF_WIDTH` and `VIEWPORT_HALF_HEIGHT` with `size.width`, `size.height`, `size.halfWidth` and `size.halfHeight` respectively.

**Ray hits.** Register `new RayHitHandler()` with `logic.registerHandler(...)` before the normal logic setup. Wait until `initialLogic()` has initialized the handler before using it. Set any custom ray length after initialization and again after a restart.

**Polygons.** Replace `polygon.drawFilled(drawer)` with `polygon.drawFill(drawer)`. Both `drawFill` and `drawBorder` now take a `ShapeDrawerPlus`.