# Verdance

A garden-territory arcade game. Kotlin + Jetpack Compose, no game engine, no third-party
rendering/physics — pure Kotlin `GameEngine` + Compose `Canvas`, built from
`KOTLIN_ARCADE_GAME_GUIDE.md`.

## The mechanic

A grid of soil plots. Tapping an empty plot plants a seed, spent from a slowly-regenerating
supply. Once planted, the player never touches that plot again: it grows on its own, unattended,
through SPROUT -> BLOOM -> MATURE over several seconds. A MATURE plot then periodically tries to
spread into one random neighboring plot — claiming it if empty, doing nothing if already the same
owner, and contesting it if it belongs to the rival Blight (which spawns and spreads by the exact
same rules, automatically, against the player). A contest only succeeds against a neighbor that
isn't itself MATURE yet — two MATURE neighbors of different owners are a permanent stalemate at
that border.

The skill is entirely architectural: where and when to plant a defensible front line before the
blight's own spread reaches it. No reflexes, no aim, no held or dragged position — the player's
input keeps acting on its own for seconds after they let go, and the whole game is about *area
ownership* rather than a score/health resource ticking down. Distinct from every other mechanic in
this portfolio.

If the blight ever owns enough of the field, the season is lost (a life is spent) and the grid
resets for the next, slightly harder season. Losing every life ends the run.

## Testing

The grid/growth system has no chaotic physics at all, so every scenario in `GameEngineTest.kt` is
fully deterministic: `debugSetCell` places an exact plot state, and `debugSpreadFrom` resolves one
spread attempt directly with no RNG involved (the real `attemptSpread` just picks a random
neighbor and calls the same resolution function `debugSpreadFrom` exposes). 18 tests, stable
across reruns.

## Structure

- `game/GameEngine.kt` — all gameplay logic, zero Compose imports.
- `game/Entities.kt` — `Owner`, `Stage`, `Cell`, particles/popups.
- `data/Upgrades.kt` — `Difficulty`, `UpgradeId`, `UpgradeState`.
- `data/GameStorage.kt` — SharedPreferences persistence (best score, coins, upgrade tiers, run
  history, settings).
- `telemetry/Telemetry.kt` — Firebase Analytics + Crashlytics wrapper.
- `audio/SoundManager.kt` — `ToneGenerator` beeps + haptics, no bundled audio assets.
- `ui/screens/` — Splash, Menu, Game, Shop, Scores, HowTo, Settings, plus `Components.kt` and
  `GameArt.kt`.
- `MainActivity.kt` — screen switching via a sealed `Screen`.

Release AAB/APK are built via GitHub Actions (`.github/workflows/build.yml`), not locally.
