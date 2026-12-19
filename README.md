# NEXUS Client

A lightweight Fabric client-side PvP HUD for Minecraft **1.21.1**.

## Included
- FPS, ping, CPS and XYZ HUD rows
- Live WASD + jump keystrokes
- H key toggles the HUD
- Configurable colours, opacity, scale, position and module visibility
- No server-side installation required

## Build the JAR with GitHub
1. Create a GitHub account and sign in.
2. Create a new repository named `nexus-client`.
3. Upload the contents of this project (not the outer folder) to the repository.
4. Open the repository's **Actions** tab.
5. Select **Build NEXUS Client** and click **Run workflow**. A push to `main` also starts a build.
6. Open the completed workflow run.
7. Scroll to **Artifacts** and download `nexus-client-1.21.1`.
8. Extract the ZIP. The `.jar` inside is the mod.

## Install
1. Install Fabric Loader for Minecraft 1.21.1.
2. Install the matching Fabric API for 1.21.1.
3. Put `nexus-client-1.0.0.jar` in your Minecraft `mods` folder.
4. Launch the Fabric 1.21.1 profile.

## Customisation
Launch once to create `config/nexus.properties` in the Minecraft game directory. Close Minecraft, edit the file, then relaunch.

Example:
```properties
hud.fps=true
hud.ping=true
hud.coords=true
hud.keystrokes=true
hud.cps=true
hud.x=8
hud.y=8
hud.scale=1.0
hud.alpha=175
color.accent=65B8FF
color.background=10131B
color.text=F2F5FA
```

Colours are six-digit hexadecimal RGB values without `#`. Scale is clamped between 0.6 and 2.0; opacity is clamped between 40 and 255. Press **H** in-game to toggle the HUD.

## Notes
This is a lightweight starter client mod, not a replacement Minecraft launcher or a guaranteed FPS-boosting engine. Actual FPS depends mainly on hardware, graphics settings, drivers and other installed mods. The HUD avoids expensive per-frame calculations and only draws enabled modules.

The project is provided as source. GitHub Actions compiles the distributable JAR.
