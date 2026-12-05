# Fundamentals

A [libGDX](https://libgdx.com/) project generated with [gdx-liftoff](https://github.com/tommyettinger/gdx-liftoff).

This template contains the fundamentals package which comes packed with a ton of time-saving code for:
- Asset management
- Screen management
- Game object organization
- Game logic organization
- Rendering pipeline
- Input handling
- Various useful utils
- And much more

## Platforms

- `core`: Main module with the application logic shared by all platforms.
- `lwjgl3`: Primary desktop platform using LWJGL3.
- `android`: Android mobile platform. Needs Android SDK.
- `html`: Web platform using GWT and WebGL. Supports only Java projects.

## Library assets

The Fundamentals JAR contains the shared assets for desktop. In HTML builds, the `com.epicness.Fundamentals` GWT module registers them for preloading.

In the Android module, add the companion AAR using the same coordinates and version as your Fundamentals dependency, with the `android-assets` classifier. For example, with the Maven publication in this repository:

```groovy
implementation "io.github.raxorg:fundamentals:0.1.0:android-assets@aar"
```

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

This project uses [Gradle](http://gradle.org/) to manage dependencies.
The Gradle wrapper was included, so you can run Gradle tasks using `gradlew.bat` or `./gradlew` commands.
Useful Gradle tasks and flags:

- `build`: builds sources and archives of every project.
- `clean`: removes `build` folders, which store compiled classes and built archives.
- `html:dist`: compiles GWT sources. The compiled application can be found at `html/build/dist`: you can use any HTTP server to deploy it.
- `html:superDev`: compiles GWT sources and runs the application in SuperDev mode. It will be available at [localhost:8080/html](http://localhost:8080/html). Use only during development.
- `lwjgl3:jar`: builds application's runnable jar, which can be found at `lwjgl3/build/libs`.
- `lwjgl3:run`: starts the application.

Note that most tasks that are not specific to a single project can be run with `name:` prefix, where the `name` should be replaced with the ID of a specific project.
For example, `core:clean` removes `build` folder only from the `core` project.