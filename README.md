# Auto Totem v1.2.0 — with diagnostic logging

Same mod, auto-swaps totem to offhand every tick when offhand is empty.
Toggle with **K**.

## This version adds logging

Open `.minecraft/logs/latest.log` after launching and search for `autototem`.
You should see these lines in order:

```
[autototem] initializing
[autototem] keybind registered, tick handler registered
```

If you DON'T see these lines at all → **the mod is not loading.** Causes,
in order of likelihood:
- Fabric API is missing from `mods/` (download it from Modrinth, must match
  Minecraft 1.21.1)
- Your Minecraft profile is not actually running Fabric Loader (check the
  launcher profile — it must say "fabric-loader" not "vanilla")
- Wrong Minecraft version — this build targets 1.21.1 exactly
- The jar is corrupted or didn't build correctly — rebuild with `./gradlew clean build`

If you DO see those two lines, the mod is alive. Press K in-game and
check the action bar (bottom of screen, not chat) for "Auto Totem: ON/OFF".
Also check the log for:

```
[autototem] toggled -> true
```

If that line never appears when you press K, the keybind isn't reaching
the game — check Options → Controls → "Auto Totem" category for a
conflicting bind.

Once it's ON and you have a totem in your inventory with empty offhand,
look for:

```
[autototem] swapping totem from slot X
```

If this line appears but the totem doesn't visually move to offhand,
that's a different bug (UI desync) — report back with this line present
and I'll adjust the packet handling.

## Build — easiest way of all: GitHub Actions (no install on your PC at all)

1. Go to https://github.com and log in (you already have an account).
2. Click the **+** icon top-right → **"New repository"**.
3. Name it anything (e.g. `autototem`), leave it **Public**, don't check
   any of the "Add README" boxes, click **"Create repository"**.
4. On the new empty repo page, look for a link that says
   **"uploading an existing file"** (it's in the quick-setup text on the
   page) and click it.
5. Drag this **entire folder's contents** (everything inside `autototem2`,
   not the folder itself — `src`, `build.gradle`, `.github`, etc.) into
   the upload box. GitHub will warn about the `.github` folder being
   hidden — that's fine, drag it in too, or if your file browser hides
   dotfiles, show hidden files first (Windows: View → Hidden items).
6. Scroll down, click **"Commit changes"**.
7. Click the **"Actions"** tab at the top of your repo.
8. You'll see a workflow run start automatically (or click
   **"Build mod"** on the left, then **"Run workflow"** if it didn't).
9. Wait 2-3 minutes for the yellow dot to turn into a green checkmark.
10. Click into that finished run, scroll down to **"Artifacts"**,
    click **`autototem-jar`** to download a zip containing your real,
    compiled `.jar`.
11. Unzip that, take the `.jar` file, put it in `.minecraft/mods/`.

This compiles entirely on GitHub's servers — nothing to install on your
machine, no PATH, no Gradle locally.

## Build — easiest way (Windows, local)

**One-time setup (only needed once, ever, for any mod project):**

1. Install JDK 21: https://adoptium.net/temurin/releases/?version=21
2. Install Gradle: https://gradle.org/install/ — download the
   "Binary-only" ZIP, unzip it to e.g. `C:\gradle`, then add `C:\gradle\bin`
   to your Windows PATH (search "Edytuj zmienne środowiskowe" in the
   Start menu → System variables → Path → Edit → New → paste the path).
   Close and reopen any terminal windows after this.

**Every time after that:**

1. Double-click **`build-and-install.bat`** in this folder.
2. It builds the mod and copies the finished jar straight into
   `%APPDATA%\.minecraft\mods\` for you.
3. Still need Fabric API as a separate jar in the same `mods` folder —
   get it from Modrinth, matching Minecraft 1.21.1.

The project doesn't ship a Gradle wrapper (`gradlew.bat`) — generating
one requires running Gradle itself, so there's no way around installing
it once system-wide. After that one-time step, every future mod project
you build will just work with the same install.

## Build — manual way (any OS)

```
gradle build
```

Jar lands in `build/libs/autototem-1.2.0.jar`. Put it in `.minecraft/mods/`
alongside the Fabric API jar.

## What changed from v1.1.0

- Dropped split source sets (`src/client` + `src/main`) in favor of a
  single source set — fewer moving parts if your Loom setup wasn't
  configured for the split.
- Added SLF4J logging at every key step so a broken install shows exactly
  where it breaks, instead of silently doing nothing.
