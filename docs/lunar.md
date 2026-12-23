# Lunar Client compatibility

Lunar Client changes some of the rendering, which broke the outlines (trinkets, mimics, chests, lootbags...).
Everything specific to Lunar only runs when it is detected: vanilla rendering is unchanged.

To find the Lunar specific code, search for `LunarClient` in the project.

## Detection

[`LunarClient`](../src/client/java/dev/ravennest/client/utils/LunarClient.java) looks for two classes of the
Lunar launcher whose names are not obfuscated (`com.moonsworth.lunar.genesis.Genesis`,
`com.moonsworth.lunar.ichor.api.IchorAPI`), without loading them. The log says
`Lunar Client detected, outlined displays count as glowing` when it works.

If Lunar renames them, every fix below silently stops applying: update the names there.

## Turbo entities (all versions)

Lunar bakes the entities that stay still and do not glow into cached geometry ("turbo entities"), then stops
rendering them as entities. Their outline vanished, flickered, or only showed on one piece of a chest.

Fix: [`EntityGlowingMixin`](../src/client/java/dev/ravennest/client/mixin/EntityGlowingMixin.java) makes
`isCurrentlyGlowing()` return true for outlined item displays, and Lunar does not bake glowing entities.
`ItemDisplayRendererMixin` still picks the outline color.

## Depth of the world in the outline pass (26.3 and 26.4)

Lunar gives the outline pass the depth of the world as its depth attachment. The occluded outline shader samples
that same texture to hide what is behind blocks: undefined on 26.3 (glitches on some GPUs), a crash on 26.4
(`Texture that is a RenderPass attachment cannot be bound as a sampled texture`). Lunar 26.2 does not do it.

Fix: on Lunar, `OutlineRenderType` uses a second pipeline, the vanilla outline shader with a hardware depth test
(`GREATER_THAN_OR_EQUAL`, no depth write, bias `1.0 / 10.0`), built like the one Lunar uses for its own outlines.

- [`versions/26.3/.../OutlineRenderType.java`](../versions/26.3/java/dev/ravennest/client/feature/outline/OutlineRenderType.java)
- [`versions/26.4/.../OutlineRenderType.java`](../versions/26.4/java/dev/ravennest/client/feature/outline/OutlineRenderType.java)
- `LUNAR_PIPELINE_ID` in [`OccludedOutline`](../src/client/java/dev/ravennest/client/feature/outline/OccludedOutline.java),
  shared by both versions

If a model hides part of its own outline on Lunar, raise the bias.

## Looking into Lunar

- 26.3: Lunar's classes, already transformed and mixins included, are in
  `~/.lunarclient/offline/multiver/cache/<hash>/<hash>/bake.zip`.
- 26.2 and 26.4: Lunar is split into Fabric mods, in `~/.lunarclient/shared/standalone-mods/fabric/<version>/`.

Class names are obfuscated, but mixin targets and Minecraft names are not: search the bytes for a Minecraft
method name (`executeOutline`, `isCurrentlyGlowing`...), then decompile the class.
