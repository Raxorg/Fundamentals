# Changelog

## 0.4.0 — Solid Ground

### Highlights

- Update libGDX from 1.12.1 to 1.14.2 and gdx-controllers from 2.2.3 to 2.2.4.
- Align the demo with GDX-Liftoff 1.14.2.5, including the DocStr GWT plugin and Construo desktop packaging.
- Call `drawDebug(shapeDrawer)` on `SpritePlus`, `DualSprited` and `Text` without passing a null batch.
- Read a line's configured length with `Line.getLength()`.

### Upgrading from 0.3.0

Set `fundamentalsVersion=0.4.0` and align your platform dependencies with the [installation instructions](README.md#install-with-gradle). Recompile your game.

- **Shader paths.** The shader program loader now passes both paths in each `.sp` file to the configured asset resolver. With the default resolver, change a sibling reference such as `effect.frag` in `shaders/effect.sp` to `shaders/effect.frag`. Update the vertex path the same way.
- **Line drawing.** The width-first, single-color overload was removed from `ShapeDrawerPlus`. Change `drawer.line(x1, y1, x2, y2, width, color)` to `drawer.line(x1, y1, x2, y2, color, width)`.
- **HTML.** Use the official `com.badlogicgames.gdx:gdx-backend-gwt` binary and sources at 1.14.2 with GWT 2.11.0.
- **Android.** The demo targets SDK 36 with a minimum of 21 and uses compile SDK 36, Android Gradle Plugin 9.3.3 and Gradle 9.9.4.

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