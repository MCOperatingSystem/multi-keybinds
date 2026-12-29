# Keybind Mods

Two client-side mods for Minecraft. They work on their own and together, and they are built for every
release from **1.3.1 to 26.4.1** (98 Minecraft versions). They need nothing but Fabric Loader: no Fabric
API.

- 1.14 – 26.4.1: [Fabric](https://fabricmc.net) (`-fabric` jars).
- 1.3.1 – 1.13.2: [Ornithe](https://ornithemc.net), which is Fabric Loader for old versions (`-ornithe`
  jars). Ornithe Standard Libraries are not needed.
- Beta, alpha and classic are not supported yet: key binds there are only a name and a key, with no
  shared press handling a mod can hook into.

## Multi Keybinds

Lets one key or mouse button activate any number of actions at once, without unbinding the actions' own keys.

Options > Controls > Key Binds > **Multi Keybinds...** — add a trigger key, then add the actions it should activate. The settings button next to Multi Keybinds in Mod Menu (1.14+) opens the same screen.

The same action can be added more than once. Each action has a **wait** box: the time in milliseconds before that step runs, counted from the step above it (0 = together with it). Waits are rounded to game ticks (50 ms). If the trigger key is let go before a waiting step runs, that step is pressed as a short tap.

Saved in `config/multikeybinds.json`.

## Keybind Profiles

Saves your key binds as named profiles and switches between them.

Options > Controls > Key Binds > **Profile: ...** — create, rename, delete and switch profiles (also from the settings button next to Keybind Profiles in Mod Menu). The active profile always follows the changes you make to your key binds. Three hotkeys (next profile, previous profile, open profiles) are unbound by default and stay the same in every profile.

With Multi Keybinds installed, each profile also keeps its own multi keybinds.

Saved in `config/keybindprofiles.json`.

## Sharing profiles between instances and versions

Both files use the same format on every Minecraft version, so they can be copied or synced between
instances (MC OS does this). On start, Keybind Profiles applies the active profile from the file, so a
profile made in one instance shows up in the next. Key mappings and keys that a version does not have
(a newer action, a mod that is not installed, a key older versions cannot bind) are kept in the file
untouched, so a profile survives a trip through an older or newer version.

## Downloads

Each [release](../../releases) has one jar per mod and Minecraft version, named
`multi-keybinds-<mod version>+<Minecraft version>-<loader>.jar` (and the same for `keybind-profiles`).
`builds.json` in the release lists every Minecraft version with its files and SHA-512 checksums.

## Building

Needs JDK 25 (it compiles for older Java versions itself).

```
./gradlew build
```

The jars end up in `multi-keybinds/versions/<Minecraft version>/build/libs` and the same under
`keybind-profiles/`. Versions before 1.14 are a separate build: run `./gradlew build` in `legacy/` too.
`python3 scripts/collect_release.py <mod version>` gathers both into `dist/` with `builds.json`.

### Layout

- `lib/` — shared library, bundled inside both mods: settings files, the screens (drawn with a few
  primitives so the same screens work on every version), and the thin layer that talks to each
  Minecraft version.
- `multi-keybinds/`, `keybind-profiles/` — the mods. Code under `core/` is plain Java with no Minecraft
  classes; the rest is per-version glue.
- Version differences are handled with [Stonecutter](https://stonecutter.kikugie.dev) comments
  (`//? if >=1.20 {`). The list of versions lives in `versions.py`, which writes `settings.gradle.kts`
  and `stonecutter.properties.toml`.
- `legacy/` — the Ornithe build for 1.3.1 – 1.13.2. It compiles the same `core/` code and shared screens
  with its own per-version glue (`legacy` packages) and its own `versions.py`.

### Smoke test

`./smoketest.sh 1.21.1 26.4 1.8.9 ...` starts the game for each version with both mods (headless, needs
Xvfb and Mesa; versions before 1.13 also need xrandr and a Java 8 runtime), opens every mod screen, checks that a multi keybind presses its actions and that profiles
switch and keep other versions' keys, then quits and prints PASS or FAIL. `SMOKE_SHOTS=1` also saves a
screenshot of each screen in `build/smoketest/`.

## Licence

GNU General Public License v3.0 or later. See [LICENSE](LICENSE).
