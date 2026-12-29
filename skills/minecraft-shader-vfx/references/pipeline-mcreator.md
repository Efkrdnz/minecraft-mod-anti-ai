# In an MCreator workspace

MCreator has no element for a core shader with a `RenderType`, so this part is hand-written. It fits next
to generated code without locking much.

## Where the files go

| File | Place in the workspace folder |
|---|---|
| `scar.json`, `.vsh`, `.fsh` | `src/main/resources/assets/<modid>/shaders/core/` |
| masks and frames | `src/main/resources/assets/<modid>/textures/vfx/` |
| Java | `src/main/java/`, in a package **outside** the mod's generated package |

MCreator owns the package set in the workspace settings, for example `net.mcreator.examplemod`. Versions before
2025.2 can delete files in it (and in its subpackages) when code is regenerated. From 2025.2 it keeps files that
you added. A package of your own, such as `yourname.examplemod.vfx`, is safe in every version.

Whether MCreator ever removes extra files under `assets/` is not in its wiki. Keep the project in Git, or keep a copy.

## No lock needed

The `@EventBusSubscriber` classes of `minecraft-client-vfx` are found by the loader through their annotation, so nothing
generated has to be edited for them. Set `modid` to the workspace's mod id, or the class is ignored.
`VfxShaderEvents.init(modBus)` needs one call on the client. Either call it from the user code block of the main class,
or give your own package a small `@EventBusSubscriber(bus = MOD, value = Dist.CLIENT)` class that does what `init` does.

If something does have to go into the main class, use its user code blocks, the marked start and end comments that
survive regeneration. Lock an element only when you changed its own generated file; a locked element can
no longer be edited in the UI and does not get fixes when the version changes.

## Starting the effect from a procedure

The effect lives on the client, and most procedures run on the server. In order of preference:

1. **The procedure already runs client-side** (key press on the client, client tick, a client-side world check):
   use a *custom code snippet* block with
   `yourname.examplemod.vfx.AttackEffects.add(...)` or your own effect's start method, inside a client-side check.
2. **It runs on the server** (an ability, a hit): `ServerVfx.play(level, VfxKind.CUT_MARK, pos, yaw, pitch)` from
   `minecraft-client-vfx`. It sends one small packet to the players nearby.
3. **No packet yet**: spawn a custom particle or a short-lived entity from the procedure and draw the effect in its
   renderer. The game does the syncing.

Never call a client class such as `VfxManager` or `AttackEffects` directly from a server-side procedure. It works in single player by accident and crashes a dedicated
server.

## Fabric

MCreator's Fabric support comes from a community generator. The client entrypoint is generated, so add your
`VfxFabricClient` as a second entry under `"client"` in `fabric.mod.json`, and check after each regeneration that it is still
there.

## The Shaders Utils plugin

It adds procedure blocks for **full-screen** shaders (one at a time, Forge and NeoForge). It does not do shaders on
quads. Users report black screens when a shader file from another version is used, so match the version.

## Asking an AI for it

Tell it the MCreator version, the generator (for example Forge 1.20.1), the mod id, and "put hand-written code in
package X, do not edit generated files".
