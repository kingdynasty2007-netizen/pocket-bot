# Pocket Bot — Project Plan

## Product goal
A small Android robot companion that floats above other apps. It should feel lightweight, stay out of the user's way, and remain usable on modest Android phones.

## V1 scope
1. Floating robot overlay with Android overlay permission.
2. Foreground service so the overlay can remain active while switching apps.
3. Manual dragging with screen-boundary protection.
4. Tap-to-open panel.
5. Quick Notes and Quick Timer.
6. Hide and restore controls.
7. Save robot position and preferences.
8. Basic idle animation and safe, occasional autonomous movement.

## Implementation stages

### Stage 1 — Overlay foundation
- [x] Native Kotlin Android project.
- [x] Overlay permission setup screen.
- [x] Foreground service and draggable overlay.
- [x] Tap-to-toggle status panel.
- [ ] Build and install the first APK on a physical phone.
- [ ] Verify behaviour on Android 13 and fix device-specific issues.

### Stage 2 — Robot behaviour
- [ ] Idle animation.
- [ ] Pause movement while touched or while the panel is open.
- [ ] Bounded autonomous movement with a cooldown.
- [ ] Hide and restore.

### Stage 3 — Useful actions
- [ ] Quick Notes with local persistence.
- [ ] Quick Timer with Android notifications.

### Stage 4 — Reliability and polish
- [ ] Save and restore robot position.
- [ ] Handle service restarts and Android battery restrictions.
- [ ] Replace placeholder drawing with lightweight custom animation frames.

## Architecture boundaries
- `MainActivity`: permission onboarding and start/stop controls.
- `FloatingRobotService`: foreground-service lifecycle and overlay window/gesture coordination.
- `RobotView`: robot drawing and panel presentation only.

Keep drawing, window management, and feature logic separate as the project grows.

## Device-first testing
The first target is Android 13. Test on the physical phone before adding libraries or a full 3D engine. GitHub Actions produces a debug APK so development does not depend on compiling on the phone.
