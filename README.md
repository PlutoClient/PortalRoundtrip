# PortalRoundtrip · Fabric

**[Download PortalRoundtrip-1.0.0+mc1.21.1.jar](https://github.com/PlutoClient/PortalRoundtrip/raw/refs/heads/main/downloads/PortalRoundtrip-1.0.0+mc1.21.1.jar)** · [Report a bug](https://github.com/PlutoClient/PortalRoundtrip/issues) · [Original browser edition](BROWSER.md)

Client-side mod for **Minecraft Java Edition 1.21.1**, Java 21. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.16.14 or newer, then place this JAR and [Fabric API 0.116.5 for 1.21.1](https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/0.116.5+1.21.1/fabric-api-0.116.5+1.21.1.jar) in your instance's `mods` directory. Launch the Fabric profile. No installation on the server is needed.

In a world, type **`/portalroundtrip`** in chat or assign **Open PortalRoundtrip** in Options → Controls → Key Binds → Miscellaneous. The shortcut starts unbound. The slash command is registered on the client. Use the wheel or arrow buttons to scroll. **Folder** opens the local `portalroundtrip/` directory under the instance root, where exports are written with unique filenames.

![PortalRoundtrip screen in Minecraft Java 1.21.1](preview.png)

## Using the mod

Check whether a trip through a Nether portal will return to your starting point. This is a planning tool for manually entered points.

1. Click **Here** to fill in your current block position in the Nether or Overworld. Edit the name and press **Add / set**. A new name replaces the initial demo. Or drop a plain text list into Minecraft with one point per line.
2. Click a route to inspect it. The map centers on the scaled destination and highlights a unique closest exit in green. Hover candidates for distance. Change coordinates under the same name and use **Preview** before applying. **Undo** restores the previous edit.
3. **Save** writes a reusable text list and commented route report. Drop the saved file to reload. The list stays in memory across world changes. Save separate lists for different worlds.

```text
Home,O,0,72,0
Farm,O,80,72,0
Hub,N,0,72,0
Roof,N,10,120,0
```

In the example, change Roof to Y 72 and preview the difference. The model scales X and Z by eight, floors division, searches ±16 blocks in the Nether or ±128 in the Overworld, and compares squared 3D distances. Equal distances are flagged. One point represents each frame. Actual entry positions, frame dimensions, borders and custom server behavior can change results. Limit 250 portals.

## Verification and development

SHA-256 of the prebuilt mod:

```text
1388a67ff72417c36e5d40de96ce7dd0fe2e3cb34f4c9a83aa9d69eb1877f5c8
```

The published JAR was compiled with Java 21 and remapped from Yarn names to Fabric intermediary with Tiny Remapper. The repository also includes a Loom build for development. With JDK 21 and Gradle 8.12, run `gradle build` for the remapped JAR under `build/libs` and `gradle runClient` for a development client. Use the regular JAR, not the sources archive.

Run the Java checks independently from the repository root with a JDK:
```sh
javac -encoding UTF-8 -d build/checks src/main/java/dev/plutoclient/portalroundtrip/Core.java src/test/java/dev/plutoclient/portalroundtrip/Checks.java
java -ea -cp build/checks dev.plutoclient.portalroundtrip.Checks
```

This independent community mod is MIT licensed. It is not affiliated with Mojang or Microsoft. Keep private world data and third-party assets out of bug reports.
