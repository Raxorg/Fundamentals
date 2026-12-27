# Fundamentals

Fundamentals is a [libGDX](https://libgdx.com/) library for managing screens, assets, input, game logic and rendering. It includes shared flow fields for grid navigation, a [falling-block engine](core/src/main/java/com/epicness/fundamentals/logic/fallingblocks/readme.md) and a runnable demo.

## Install with Gradle

Add JitPack to the dependency repositories used by your modules.

```groovy
repositories {
    mavenCentral()
    maven { url 'https://jitpack.io' }
}
```

Align the library and backend versions in your project's `gradle.properties`. Use the numeric version without a `v` prefix.

```properties
fundamentalsVersion=0.4.0
gdxVersion=1.14.2
gdxControllersVersion=2.2.4
```

Add Fundamentals to your core module's dependencies. Use `api` so platform modules can access its classes.

```groovy
dependencies {
    api "com.github.Raxorg:Fundamentals:$fundamentalsVersion"
}
```

Upgrading from 0.3.0? See the [migration notes](CHANGELOG.md#upgrading-from-030) for shader paths and line drawing.

Upgrading from 0.2.0? See the [migration notes](CHANGELOG.md#upgrading-from-020) for changes to viewports, ray hits and polygon drawing.

### Platform setup

**Desktop** loads shared assets from the JAR. No extra asset dependency is required.

**Android** needs the companion AAR in the Android module's `dependencies` block.

```groovy
implementation "com.github.Raxorg:Fundamentals:$fundamentalsVersion:android-assets@aar"
```

**HTML** needs the sources JAR in the HTML module's `dependencies` block.

```groovy
implementation "com.github.Raxorg:Fundamentals:$fundamentalsVersion:sources"
```

Add `<inherits name="com.epicness.Fundamentals" />` to your GWT module to preload the shared assets. See the [HTML build](html/build.gradle) and [GWT module](html/src/main/java/com/epicness/fundamentals/GdxDefinition.gwt.xml) for the corresponding backend and dependency sources.

## Platforms

- `core`: Main module with the application logic shared by all platforms.
- `lwjgl3`: Primary desktop platform using LWJGL3.
- `android`: Android mobile platform. Needs Android SDK.
- `html`: Web platform using GWT and WebGL. Supports only Java projects.
- `automation`: Generates Java asset descriptors and paths for the library.

## Shared flow fields

Use `com.epicness.fundamentals.logic.navigation.FlowField` for four-direction movement at one unit per cell. Keep one field and one input buffer per map. Rebuild when the host changes the map or goals, then share the result across agents.

```java
FlowField field = new FlowField();
FlowField.Inputs inputs = new FlowField.Inputs();
GridPoint2 waypoint = new GridPoint2();

// On map changes, supply inclusive rectangles and goals in priority order.
inputs.clear();
inputs.block(0, -2, 0, 2);
inputs.block(3, 1);
inputs.goal(6, 0);
inputs.goal(6, 3, 7, 4);
field.rebuild(-8, -5, 16, 11, inputs); // left, bottom, width, height

// Reuse the output for each agent when it reaches its current waypoint.
if (field.nextWaypoint(x, y, waypoint)) {
    agent.moveTo(waypoint.x, waypoint.y);
}
```

`selectedGoal(x, y)` returns the zero-based goal index, with earlier goals winning ties. Blockers override goals. At a goal or an unreachable cell, `nextWaypoint` returns false. Use `isGoal` to distinguish arrival.

For sparse maps, call `field.rebuild(columns, rows, inputs)` with two strictly increasing libGDX `IntArray` axes. Retain obstacle and goal boundaries, adjacent open lanes, and all query coordinates. Lookup is exact. The host must keep every represented edge between walkable endpoints clear along its entire length. Each edge costs its Manhattan length, so follow a waypoint all the way across any skipped cells. Use `columnCount()`, `columnAt(i)`, `rowCount()` and `rowAt(i)` to visit retained coordinates.

## Gradle

The platform builds follow [GDX-Liftoff 1.14.2.5](https://github.com/libgdx/gdx-liftoff/releases/tag/v1.14.2.5). Core targets Java 11 and packages the shared assets for library consumers. The HTML demo loads those resources through the same GWT module as a consuming game.

Use JDK 17 to build this repository. `./gradlew :core:publishToMavenLocal` publishes `io.github.raxorg:fundamentals` locally using `fundamentalsVersion`. When releasing, tag the commit with the exact value of `fundamentalsVersion` so the JitPack dependency uses the same version.
The Gradle wrapper was included, so you can run Gradle tasks using `gradlew.bat` or `./gradlew` commands.
Useful Gradle tasks and flags:

- `build`: builds sources and archives of every project.
- `clean`: removes `build` folders, which store compiled classes and built archives.
- `html:dist`: compiles GWT sources. The compiled application can be found at `html/build/dist`: you can use any HTTP server to deploy it.
- `html:superDev`: compiles GWT sources and runs the application in SuperDev mode. It will be available at [localhost:8080](http://localhost:8080/index.html). Use only during development.
- `lwjgl3:jar`: builds the runnable desktop JAR in `lwjgl3/build/libs`.
- `lwjgl3:jarWin`, `lwjgl3:jarLinux` and `lwjgl3:jarMac` build platform-specific JARs.
- `lwjgl3:run` starts the application.
- `automation:jar` builds the asset code generator without running it.

Note that most tasks that are not specific to a single project can be run with `name:` prefix, where the `name` should be replaced with the ID of a specific project.
For example, `core:clean` removes `build` folder only from the `core` project.

## License

Luis Frontanilla licenses the Fundamentals code and documentation under the [MIT License](LICENSE). This grant covers all releases, including `v0.1.0` and `v0.2.0`.

Third-party libraries such as libGDX, gdx-controllers, gdx-vfx and ShapeDrawer retain their own licenses. Any third-party assets remain subject to their original terms.