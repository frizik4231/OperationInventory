# OperationInventory — Forge 1.20.1

**Version:** 0.6.0-alpha · **Java:** 17 · **Forge:** 47.3.0+

DayZ-inspired tactical inventory and compact survival HUD. This is a source project; it is not a prebuilt JAR.

## Implemented

- `I` opens a three-column tactical inventory: vicinity loot, hands/quickbar/equipment status, and clothing grids.
- Grid storage is server-authoritative and saved persistently.
- Vest storage (6×4) is attached to the equipped chest armor item when it is in `#operationinventory:container_vests`.
- Pants storage (4×3) is attached to equipped leggings when in `#operationinventory:container_pants`.
- Backpack storage (6×5) uses an offhand adapter when the item is in `#operationinventory:backpacks`. A dedicated Curios slot is not included in this build.
- Existing player-side virtual contents migrate into the matching gear item when it is first equipped/accessed.
- Footprints: 1×1 default; 2×1, 1×2 and 2×2 can be assigned through item tags.
- Grid placement checks bounds and overlap on the server. Items can be moved by drag or click-select/click-destination, and returned to an empty player slot.
- Nearby dropped item entities (including ordinary vanilla death drops) appear in VICINITY. Clicking one transfers it into the selected grid if there is room. Server checks distance and entity validity. Block containers and third-party corpse entities are not yet enumerated.
- Weight estimate, held item preview, quickbar selection, armor durability status and durability bars on damageable grid items.
- Compass/azimuth HUD; health and food HUD; optional reflection-only reads for J3v's Stamina and Thirst Was Reclaimed.
- Optional item-tag presets recognize FPV To Minecraft and Skyfront drone/electronics items; FPV To Minecraft’s `opener` vest is accepted as a vest container. No third-party mod code, textures or models are bundled.

## Controls

- `I`: open/close the tactical inventory.
- Click a vicinity drop to transfer it into the selected compartment (first available grid position).
- Click an item in the player inventory, then release/click a grid cell to store it.
- Click a grid item and then another cell to move it; click a grid item and an empty player slot to take it out.
- Use the three tabs to switch vest, backpack and pants storage.
- Click a visible quickbar cell to select that hotbar slot.

## Included optional item compatibility

When the matching mods are installed, the data tags assign larger footprints to several drone/electronics items from `fpvdrone` and `skyfront`. Entries are marked optional, so either mod can be absent. `fpvdrone:opener` is included in the vest-container tag. You can remove or override these entries in your own datapack. This is inventory/UI compatibility only; OperationInventory does not control or change either mod’s drone behavior.

## Configure gear item tags

Add your gear item IDs to datapack item tags:

- `data/operationinventory/tags/items/container_vests.json`
- `data/operationinventory/tags/items/container_pants.json`
- `data/operationinventory/tags/items/backpacks.json`

Example file content:

```json
{
  "replace": false,
  "values": ["yourmod:assault_vest"]
}
```

For footprints, use `footprint_2x1`, `footprint_1x2`, or `footprint_2x2` tags in the same namespace.

**Important:** contents are saved in the gear ItemStack's NBT. If a tagged container item is destroyed or its NBT is stripped by another mod, its stored contents may be lost. Keep backups while testing.

## Build with GitHub Actions

1. Upload this project to a GitHub repository and keep `.github/workflows/build.yml`.
2. Open the repository's **Actions** tab.
3. Select **Build OperationInventory** and press **Run workflow**, or push a commit to `main`/`master`.
4. When the job succeeds, open the run and download the `OperationInventory-Forge-1.20.1` artifact from **Artifacts**. The JAR is inside that ZIP.

## Build

Requires JDK 17 and internet access for Gradle/ForgeGradle dependencies. Run `gradle build`; output should be in `build/libs/`. A Gradle wrapper is not included in this source snapshot. The current development environment did not have Gradle or a populated dependency cache, so a full Forge compile has not been verified here.

## Known limitations

- This is an alpha source snapshot, not a tested release JAR.
- Nearby loot currently supports dropped `ItemEntity` objects, not chest/barrel inventories or custom corpse blocks/entities.
- Backpack uses the offhand adapter; no Curios/Accessories integration yet.
- Hands preview is a 2D item icon, not a full 3D first-person model. Weapon attachment editing, waypoint management and limb-specific damage display are not implemented.
- FPV To Minecraft and Skyfront are not modified; their items can be placed in grids, but there is no custom drone control panel. Stamina and thirst are read from their own mods when their runtime APIs are available.
- The mod still needs a full client/server test in a real Forge 1.20.1 instance.
