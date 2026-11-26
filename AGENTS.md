# Tuna Town — Project Notes for Contributors and Agents

## Scope and evidence

These notes describe the repository as inspected on 2026-11-26. They distinguish
facts present in the working tree from unknowns. Do not infer game mechanics,
art direction, controls, or architecture from the repository name: none are
implemented or specified here.

## Current state at a glance

- This is a very early Java game scaffold, not a playable game.
- Maven identifies the artifact as `com.game:my-game:1.0-SNAPSHOT`.
- Java source is compiled with release 17 and UTF-8 encoding.
- FXGL `17.3` is declared as the only direct dependency.
- The only production source is an FXGL `Main` application that opens a window.
- There are no test source files, test resources, runtime resources, assets,
  CI configuration, launch configuration, or game documentation.
- The repository has one commit: `774c76f Initial project setup`.

## Repository map

| Path | Status / purpose |
| --- | --- |
| `src/main/java/game/Main.java` | Only production source file. Declares `package game;` and provides the FXGL application entry point. |
| `pom.xml` | Maven project definition; compiles for Java 17, declares FXGL, and configures the Exec Maven Plugin for launching the application. |
| `README.md` | Uncustomized VS Code Java starter text. It does not describe Tuna Town. |
| `.vscode/settings.json` | VS Code Java extension settings: Maven-aligned source path `src/main/java`, output path `bin`, and optional `lib/**/*.jar` references. |
| `.mvn/wrapper/maven-wrapper.properties` | Maven Wrapper configuration for Maven `3.10.2`, script-only distribution. |
| `mvnw`, `mvnw.cmd` | Maven Wrapper launchers. |
| `LICENSE` | MIT License, copyright 2026 Parth. |
| `bin/` | IDE-generated compiled output. `bin/main/java/game/Main.class` is currently tracked in Git. |
| `target/` | Maven-generated output currently present but untracked. Includes a JAR, compiled class, and compiler status files. |

## Source and package layout

### Existing code

`src/main/java/game/Main.java` is the application entry point. It extends FXGL's
`GameApplication`, configures an 800×600 window titled `Tuna Town`, and launches
FXGL from `main`:

```java
package game;

public class Main extends GameApplication {
    // window configuration and a main method are implemented here
}
```

The source location and declared package follow Maven convention:
`src/main/java/game/Main.java` declares `package game;`.

## Build and dependencies

### Maven configuration

`pom.xml` sets:

- `groupId`: `com.game`
- `artifactId`: `my-game`
- `version`: `1.0-SNAPSHOT`
- compiler release: `17`
- project source encoding: `UTF-8`
- direct dependency: `com.github.almasb:fxgl:17.3`

The build configures `org.codehaus.mojo:exec-maven-plugin:3.5.0` with
`game.Main` as its main class. There is still no executable-JAR
configuration, JavaFX launcher configuration, test plugin customization,
shading/assembly setup, code formatting, linting, or dependency locking.

The Maven compiler status records show FXGL resolved locally along with its
transitive JavaFX 20, Jackson 2.14.2, Kotlin 1.8.10, and Gluon Attach
dependencies. This is evidence of a previous successful compile in this local
environment, not a cross-platform compatibility guarantee.

### Existing artifacts

`target/my-game-1.0-SNAPSHOT.jar` contains the compiled class and Maven metadata.
Its contents contain no application manifest entry that names a `Main-Class`.
Consequently, it should not be assumed runnable via `java -jar`.

The existing class file reports the fully qualified class name
`game.Main` and exposes the public no-argument constructor plus `main(String[])`.

## Running and validation

There is no test suite at present. Use the Maven Wrapper from the repository
root rather than assuming a globally installed Maven:

```powershell
.\mvnw.cmd compile exec:java
.\mvnw.cmd test
.\mvnw.cmd package
```

The first command compiles and opens the FXGL window. The project has no test
sources, and no automated test results are present.

## Git and working-tree notes

- Remote `origin`: `https://github.com/Coffee-sudo123/Tuna_Town`
- Current tracked baseline includes the original empty `Main.java`, generic
  README, `bin` class file, Maven POM, VS Code settings, and MIT license.
- `.gitignore` exists but is empty. Generated `bin/` is tracked and generated
  `target/` is not ignored, so build output can easily appear as accidental
  changes. Decide intentionally whether generated output belongs in version
  control before changing ignore rules or deleting artifacts.
- At inspection time, `pom.xml` is modified relative to `HEAD`: FXGL was changed
  from version `25` to `17.3` (and its leading blank line was removed). Treat
  this as an existing user change; do not overwrite or revert it without
  explicit direction.
- `.mvn/`, `mvnw`, `mvnw.cmd`, and `target/` are currently untracked. Preserve
  them unless asked to clean or commit them.

## Development guidance

1. Keep production classes under the Maven source root (`src/main/java`) and
   make each `package` declaration match its directory. The current entry point
   uses `package game;` at `src/main/java/game/Main.java`.
2. Establish one FXGL bootstrap/launch strategy before adding gameplay code.
   The codebase currently provides no precedent for application lifecycle,
   scenes, entities, input, assets, or persistence.
3. Keep source, tests, and resources in Maven-standard roots:
   `src/main/java`, `src/test/java`, `src/main/resources`, and
   `src/test/resources`.
4. Add tests alongside behavior. No testing framework is declared explicitly;
   choose and configure one rather than assuming it is available.
5. Update the generic README as soon as the project has a real run command,
   prerequisites, or game description.
6. Avoid modifying `target/` or `bin/` by hand. They are compiler outputs and
   can become stale relative to source.

## Known unknowns (do not invent)

The repository does not specify:

- the game design, genre, story, gameplay loop, controls, art, audio, or assets;
- a supported operating-system matrix or distribution method;
- the desired FXGL version or reason for the `25` → `17.3` change;
- the intended Java installation or whether JavaFX native dependencies are
  expected to work beyond the local Windows environment;
- test, formatting, linting, release, or CI standards;
- a preferred license contribution process, branching strategy, or commit style.

Ask before making choices in these areas that would materially shape the game.
