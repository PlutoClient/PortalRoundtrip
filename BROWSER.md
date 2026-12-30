# PortalRoundtrip

Model Minecraft Java portal networks in both directions. Compare nearest exits, diagnose one-way routes and preview a move before rebuilding.

**[Download the ZIP](https://github.com/PlutoClient/PortalRoundtrip/archive/refs/heads/main.zip)** · [Report a problem](https://github.com/PlutoClient/PortalRoundtrip/issues)

Extract the entire folder, then open **index.html** in a current desktop Chrome, Edge or Firefox. Keep **engine.js** beside it. The demo loads automatically. No server, game installation, sign-in or network connection is required. This is a companion tool, so it stays outside your mods folder.

## Diagnose a one-way portal

Use a unique label for each frame followed by O (Overworld) or N (Nether), X, Y and Z. Enter integer coordinates of one portal block. One point represents the whole frame.

```text
Base,O,0,64,0
Farm,O,80,64,0
Hub,N,0,64,0
Roof,N,10,120,0
```

Choose **Check routes**. In the example, Farm sends you to Hub but Hub takes you to Base. Select Roof and preview moving it to Y 64. Review which routes change before applying the edit. Copy the updated input list to save it. Applying a move only edits the text in the page and normalizes it, dropping comment lines. CSV exports the last checked route report.

The Java model scales X and Z by 8 or floors the division by 8. It considers points within a square of ±16 blocks in the Nether or ±128 in the Overworld, then ranks by squared 3D distance. Equal distances are flagged instead of guessing. Limit of 250 points.

This is an estimate for existing portals. Actual entity position, individual portal blocks, server rules, world borders and generation can differ. No world inspection or editing.

[Portal mechanics reference](https://minecraft.wiki/w/Nether_portal#Portal_linkage_between_Overworld_and_Nether)

## Development

The calculations live in `engine.js`. The page contains the interface and local export logic. Run the tests with Node.js 22 or newer from the extracted folder.

```sh
node --test test.cjs
```

When reporting a bug, include your browser, the steps and a small synthetic example. Keep private world data and third-party assets out of issues. Pull requests with a regression test are welcome.

MIT licensed. Independent project, unaffiliated with Mojang or Microsoft.
