# Cobblemon Raid Dens Icons

[Download on CurseForge](https://www.curseforge.com/minecraft/mc-mods/cobblemon-raid-den-icons)

Display **Cobblemon Raid Dens** on your map while exploring. Supported maps include [Xaero](https://www.curseforge.com/minecraft/mc-mods/xaeros-world-map), [JourneyMap](https://www.curseforge.com/minecraft/mc-mods/journeymap), [Diorama](https://www.curseforge.com/minecraft/mc-mods/diorama), and FTB Chunks.

Since version 1.2, JourneyMap is optional and Xaero is supported. Starting with 1.3, you can change icon size. On Fabric, this requires Cloth Config.

### Requirements

- **Cobblemon** 1.8.0+
- **Cobblemon Raid Dens** 0.13.0+

### Server configuration (1.9.0+)

Server administrators can require players to carry a specific item to see raid den icons. The server generates `config/cri-server.json`:

```json
{
  "requiredItemId": "minecraft:compass"
}
```

- `minecraft:compass`: require one specific item.
- `#c:tools`: accept any item in the specified tag.
- `""`: disable the requirement (default).

Icons automatically appear or disappear as players gain or lose the required item. This feature is enforced by the server and requires the mod on both the server and client.
