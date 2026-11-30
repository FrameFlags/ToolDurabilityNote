# Tool Durability Note — modern port matrix

**Notifies u when ur tool about to break.**

Server-side, vanilla-friendly notifications. Each server tick the mod watches the
main hand, offhand, helmet, chestplate, leggings and boots. When a damageable
item crosses a durability threshold, the player receives **one** chat message —
never one per tick.

- Ordinary thresholds: **10** and **3** remaining.
- Critical countdown: at 3 remaining, every further point warns (`3`, `2`, `1`).
- Crossings are detected, so a jump from 11 → 8 still warns about 10.
- Reaching 0 produces a single `broken!` message.
- Repairing silently re-arms the item; swapping items never warns by itself.
- One message per crossed value, highest first. No duplicates.

Unofficial modern port by Itamio. All building, testing and launcher verification
happens on **GitHub Actions** — nothing is compiled or tested locally.

## Variant matrix (14)

| Version | Fabric | Forge | NeoForge |
|---|---|---|---|
| 1.20.1 | ✓ | ✓ | — |
| 1.21.1 | ✓ | ✓ | ✓ |
| 1.21.4 | ✓ | — | ✓ |
| 1.21.8 | ✓ | — | ✓ |
| 1.21.11 | ✓ | — | ✓ |
| 26.3 | ✓ | ✓ | ✓ |

## Workflows

- `build.yml` — 14 matrix legs: compile, run the `ToolDurabilityLogicTest` JUnit
  suite, verify a non-empty product JAR, upload artifacts.
- `runtime-test.yml` — 14 positive launcher legs plus 3 vanilla negative
  controls. Each positive leg boots the real Minecraft version/loader headlessly
  and asserts:
  - exactly one `TOOLDURABILITYNOTE_TEST_RESULT: PASS ...` marker,
  - exactly one init line (no repeated init spam),
  - the in-game durability probe result: `TDN_DURABILITY_TEST_RESULT: PASS ...`.

## MANDATORY: in-game test before any change ships

**Rule:** no merge, release or upload unless BOTH workflows are green AND the
in-game probe passes on every variant. Compilation + JUnit alone is not enough.

### What the mandatory in-game test proves

The CI-only probe mod runs in the real game beside the product mod:

1. It equips an iron pickaxe with **11** durability remaining.
2. It drops it to **9** — expects exactly one notification for `10`.
3. It drops to **3** — expects exactly one notification for `3`.
4. It drops to **1** — expects notifications for `2` and `1`, in that order.
5. It writes the result file; the workflow fails on any missing or unexpected
   notification.

Required result on every positive leg:

```
TDN_DURABILITY_TEST_RESULT: PASS notifications=[10, 3, 2, 1] expected=[10, 3, 2, 1]
```

Any extra, missing, duplicated or out-of-order notification fails the build.

### Checklist when adding a variant or another mod to this repo

- [ ] `src/main/java/itamio/tooldurabilitynote/DurabilityRuntime.java` — server
      tick behavior registered on the loader's **server tick** event. Forge 26.3
      uses `TickEvent.ServerTickEvent.Post.BUS.addListener(...)`; older Forge uses
      `@SubscribeEvent`; Fabric uses `ServerTickEvents.END_SERVER_TICK`;
      NeoForge uses `ServerTickEvent.Post`.
- [ ] Notifications use `ServerPlayer.sendSystemMessage(Component.literal(...))`
      and are emitted only on a downward durability crossing.
- [ ] `src/main/java/itamio/tooldurabilitynote_test/` — `DurabilityProbe.java`
      plus the loader-specific probe entrypoint.
- [ ] `src/testmod/resources/` — probe metadata (`fabric.mod.json`,
      `mods.toml`, or `neoforge.mods.toml`).
- [ ] `build.gradle` — main `jar` excludes `itamio/tooldurabilitynote_test/**`;
      add `testmodJar`. Fabric < 26.3 needs `remapTestmodJar`; Forge 1.20.1 needs
      `reobfTestmodJar`; Fabric 26.3 and Forge 1.21.1 must not.
- [ ] `runtime-test.yml` — add the variant to the matrix, stage both mod and
      probe JARs, and keep the in-game result + init-line assertions.
- [ ] Both workflows green on GitHub with the exact PASS strings above.

## Layout

One self-contained Gradle project per variant: `<version>-<loader>/`. Each has
its own wrapper, gradle.properties, source, resources, and JUnit test.

## Logic

`ToolDurabilityLogic` is pure and unit-tested on every variant: threshold
selection, countdown, duplicate suppression, and repair re-arming.
`DurabilityRuntime` applies it on the server tick with a `WeakHashMap` keyed by
player and a per-slot `EnumMap`.
