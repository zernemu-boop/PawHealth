# Paw Health Official UI/UX Realization Plan

This plan aligns the entire application with the **Official UI/UX Direction** provided, while adding layers of complexity to move away from a "boring" look.

## User Review Required

> [!IMPORTANT]
> - I will enforce the `#2E7D32 Emerald`, `#42A5F5 Sky Blue`, and `#FFB300 Amber` palette globally.
> - **Complexity Pass**: I will add subtle background patterns, gradient overlays, and complex component structures (layered cards) to all screens.
> - **Theme Sync**: I will ensure Dark Mode correctly maps these "premium" colors to their dark-friendly counterparts.

## Proposed Changes

### [1. Color & Theme Alignment]

#### [MODIFY] [Color.kt](file:///C:/Users/hp/AndroidStudioProjects/PawHealth/app/src/main/java/com/zerlina/pawhealth/ui/theme/Color.kt)
- Standardize all hex codes to match the official direction.
- Add `PawSoftBackground` (#F5F5F5).

#### [MODIFY] [Theme.kt](file:///C:/Users/hp/AndroidStudioProjects/PawHealth/app/src/main/java/com/zerlina/pawhealth/ui/theme/Theme.kt)
- Map `primary` to Emerald, `secondary` to Sky Blue, and `tertiary` to Amber.
- Use `PawSoftBackground` for subtle section contrasts.

---

### [2. Enhancing Visual Complexity]

#### [MODIFY] [DashboardScreen](file:///C:/Users/hp/AndroidStudioProjects/PawHealth/app/src/main/java/com/zerlina/pawhealth/ui/screens/dashboard/DashboardScreen.kt)
- **Layered Cards**: Stat cards will use a layered effect (e.g., a background gradient + an inner blurred shape).
- **Activity Graph**: Add a decorative clinic activity line chart using `Canvas`.
- **Micro-animations**: Add `AnimatedVisibility` for card entrance.

#### [MODIFY] List Screens (Pets, Owners)
- **Glassmorphism effect**: Use a semi-transparent surface with a subtle blur or gradient stroke for list items.
- **Rich Metadata**: Display more "at-a-glance" info (e.g., last visit date, status badges).

#### [MODIFY] [SplashScreen](file:///C:/Users/hp/AndroidStudioProjects/PawHealth/app/src/main/java/com/zerlina/pawhealth/ui/screens/splash/SplashScreen.kt)
- Refine the **Orbit System** to use the Emerald/Sky Blue/Amber colors for the particles.

---

### [3. Global Design Consistency]

#### [MODIFY] Forms (Add Pet, Add Owner)
- Use custom input field decorations with floating labels and soft shadows.
- Group fields into "Information Blocks" with soft background containers.

## Verification Plan

### Manual Verification
1. **Palette Check**: Verify Emerald is used for key actions and Sky Blue for informational cards.
2. **Complexity Check**: Ensure dashboards feel "richer" with the graph and layered card effects.
3. **Responsive Check**: Test the new dense layouts on small screens to ensure no overflow.
4. **Dark Mode Check**: Verify the Sky Blue and Amber accents remain legible on dark backgrounds.
