# Fundamentals

## Scope

- Keep changes focused on the request. Preserve unrelated behavior and architecture, and adapt verification to the existing design.

## Formatting

- Do not add a final newline when creating or editing files.

## Verification

- Do not create `lwjgl3/src/test`. Keep the desktop module focused on launching the application.
- Keep verification classes in `com.epicness.fundamentals.verification` alongside the `assets` and `rendering` packages in core's main sources. These classes ship with the library. Do not create a separate verification source set.
- Give verification classes a static `verify()` method that returns control to the app. Use the active backend when the check requires it, and release any resources the check acquires even if it fails.
- Temporarily call the verification class's `verify()` method at the start of `FundamentalsTest.create()`, before normal setup. Run the selected backend normally (desktop uses `./gradlew :lwjgl3:run`). Look for the check's success message in the log. The desktop task can ignore a failed exit code.
- Remove any temporary calls and imports you added after checking, including on failure. Keep launchers and normal startup unchanged.