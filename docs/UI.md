# UI rules

Pehle `docs/ui-reference/` ki images dekho (ho to).

## Theme
- `Theme.App` (Material3 DayNight) hi base; ek hi jagah se style
- Sirf Light aur Dark (+ system follow); `DynamicColors` parent hatao (Phase 0)
- Colors sirf theme attr se, taaki nayi theme = naya style + settings mein ek entry
- Shape: rounded square, radius `dimens.xml` + `shapeAppearance` theme mein ek jagah. Buttons, cards, dialogs, FAB, icons sab. Pill/circle nahi
- Layout mein `?attr/colorSurface` jaise attr, raw hex nahi
- `values/dimens.xml`: spacing 4, 8, 16, 24dp
- Light aur dark dono check

## Screen sizes
- ConstraintLayout / RecyclerView; fixed width/height se bacho
- Phone: ek pane. 600dp+ (`layout-sw600dp`) aur zarurat par landscape: do pane
- Grid columns width se calculate
- Rotate par current folder, selection aur playback position bacha rahe
- Edge-to-edge: system bar, cutout aur keyboard insets handle karo
- Test: chhota phone, tablet, landscape, split-screen, bada font size. Dialog/form scroll ho sakein

## TV
- Sab kuch D-pad se chale, focus saaf dikhe
- Manifest: LEANBACK_LAUNCHER, banner, touchscreen `required="false"`
- Long-press ke saath menu button ka rasta bhi

## Har list screen
Loading, empty, error (retry), permission-denied states.

## Text
Saara text `strings.xml` mein; count ke liye `plurals`; lambe text par layout na toote.
