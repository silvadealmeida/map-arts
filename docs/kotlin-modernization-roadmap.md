# Martp Kotlin-First Modernization Roadmap

This branch keeps Martp as an Android/Kotlin project and treats the web ideas as product inspiration, not as a platform rewrite.

## Direction

The goal is to modernize Martp without losing the current codebase, the existing Processing sketches, or the Android distribution path.

## Stack Translation

The original "dream stack" can be translated into native Android pieces:

- UI layer: Jetpack Compose + Material 3
- Motion and transitions: Compose Animation APIs
- Map engine: MapLibre Android SDK in a later phase
- Art engine: keep Processing in the short term, evaluate OpenGL/AGSL/GPU shaders incrementally
- Persistence: Room already exists locally; Supabase can be added later as an optional sync/gallery backend
- Architecture: keep Hilt + ViewModel + repository, migrating screens gradually

## Suggested Phases

### Phase 1: UI modernization

- Move the highest-visibility screens to Compose
- Introduce a stronger visual system for immersive, art-first screens
- Keep current map generation flow working

### Phase 2: Editor evolution

- Turn the art creation screen into a full-screen editor
- Add style presets, filter controls, and export options
- Decouple the editor chrome from the rendering engine

### Phase 3: Rendering upgrade

- Replace static-map-only assumptions with a map rendering abstraction
- Prototype MapLibre-based rendering while preserving current sketches as compatible styles
- Introduce animated or shader-driven styles where hardware support is adequate

### Phase 4: Social and cloud features

- Add optional authentication and cloud sync
- Save style metadata as shareable JSON
- Build a remix/gallery flow without blocking offline use

## Guardrails

- Kotlin remains the source of truth
- New UI work should prefer Compose
- Existing Processing-based styles should keep working during migration
- Platform rewrites should only happen if they unlock something Android cannot realistically provide

## Commit Strategy

Keep changes grouped by intent:

- `docs:` product and architecture direction
- `feat(ui):` visual or interaction changes
- `feat(render):` rendering pipeline changes
- `feat(data):` persistence or sync changes
- `test:` verification improvements
