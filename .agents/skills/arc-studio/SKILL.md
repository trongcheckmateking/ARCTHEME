---
name: arc-studio
description: Develop and test this Java Android icon and widget project. Use for changes to the home catalog, themes, personal designs, group edits, live pins, Art+ export, or widget interactions.
---

# Arc Studio

Work from the root of the unpacked project. See [the project review](../../../docs/Agency-Agents.md) for the decision log, source profiles and test matrix.

## Establish the user path

Start with the requested change and a concrete sequence of taps. A typical case is opening Arc, entering Lưu Ly, trying a different style, cancelling, then setting another style on just two apps. Identify exactly which of these states should change.

- `Gallery.preview` is the open theme. It can be discarded.
- A single edited recipe per family is in `theme.studio.<family>`. A named look goes to `saved_looks`.
- `MainActivity.style` and `edits` drive the installed pack and live shortcuts. Explicit saves may trigger Live Icon sync.
- `widget_options` controls all pinned Arc widgets separately. Confirm a skin change before writing it.
- Use local files and generated test fixtures. The release signing key and the user's on-device personal signing key remain private.

## Plan a focused change

1. Start with the shortest path that reproduces the problem. Define the expected result of Back, Cancel, save, activity recreation and an absent app. Test each state affected by the change.
2. Add an entry to `Atlas` by appending family IDs and six items per new family. Keep existing IDs stable. Wire its renderer into `Surface`, give its controls honest labels, add search terms, and test dark/light, custom logo placement and a missing logo. Check `Cover` and `WidgetTheme` on the same recipe.
3. For UI changes keep a clear action hierarchy, an accessible name, a visible selected state and scalable labels. Inspect narrow 320 dp at 125% font scale, 411 dp, and landscape. Compare the actual rendered views. Respect Android motion settings. Test TalkBack separately when hardware is available.
4. For a performance claim define a reproducible baseline and a unit. Use a saved build and the same input. Use device frame metrics for frame rate. Counting new Android views measures view replacement only.
5. Check the manifest and permissions. Keep photo output opt-in. Use the app's private storage for temporary assets and local edits. The OEM launcher controls pin approval and replacement of existing icons.

## Reproduce and verify

Use the SDK layout and Java dependencies documented in README.md.

```sh
bash build.sh
bash tests/run.sh vn.luuly.arcplus.WorkspaceSpec vn.luuly.arcplus.GallerySpec vn.luuly.arcplus.FavoriteSpec
bash tests/run.sh
```

For a like-button comparison, pass the previously built 4.1 project path to `bash tests/bench/compare-favorites.sh /path/to/arc41`. Collect the native screenshots in `checks/`, verify the catalog and the current selection visually, and check the signed package with apksigner. Record exact results, failed cases and unavailable checks. Distinguish tests on Robolectric from hands-on tests on the target phone. Do not claim an OEM outcome on the strength of a desktop test.
