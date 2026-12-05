# Pocket Bot UI design specification

## Visual direction

- Direction: futuristic minimal blend.
- Density: balanced.
- Base: deep navy / charcoal.
- Accents: electric blue and violet, with green and amber reserved for status.
- Components: rounded cards, restrained glow, readable labels, clear spacing.
- Platform: native Android UI, designed for a 720 x 1608 phone display.

## Mascot: Friendly Tech

The selected mascot is the Friendly Tech robot with a signature blue scarf.

- Compact rounded white-and-blue shell.
- Dark glossy face plate with cyan eyes and a small smile.
- Small side ear modules and antenna.
- Blue scarf around the neck, with a tail flowing to one side.
- No wheels, tyres, tracks, or rolling base.
- The character floats with a subtle hover animation.
- Blink animation is lightweight and should not interfere with touch handling.

## Mascot states

Idle, Listening, Thinking, Working, Waiting for approval, Happy, and Error.

The robot's expression should eventually be driven by the real assistant/task state. The current implementation provides the visual idle/blink/hover foundation only.

## Primary navigation

Bottom navigation:
1. Home
2. Activity
3. Library
4. Tools
5. Settings

The navigation drawer provides new chat, search chats, and the same workspace destinations.

## Screen inventory

- Home / Chat: welcome state, suggested prompts, composer, model selector entry, attachment and voice entry points.
- Activity: running, awaiting approval, completed and failed task overview.
- Library: notes, memories, knowledge/documents, projects and saved chats.
- Tools: device information, files/documents, internet/search, integrations, automation and code sandbox.
- Settings: providers/models, personality, voice, memory, permissions, appearance, privacy/security and companion settings.
- Task details: progress, steps, tools, result and cancellation.
- Approval dialog: explain the proposed sensitive action and let the user reject or review.
- File manager: folder and file browsing entry points.
- Model/provider screen: cloud providers only; local GGUF models are excluded.
- Memory screen: review, edit and permission controls.

## Scope guardrails

The following were not confirmed in the feature selection and must not be treated as approved: SMS, calls, contacts, OTP reading, NFC, cellular information, Wi-Fi controls, flashlight/brightness/volume controls, location/sensors, Telegram remote control, and media recording controls.

## Implementation status

This milestone is an interface preview. Backend services, real model connections, persistent conversation storage, file access, tool execution, and voice services are separate implementation milestones. UI labels must not imply that an unconnected feature is already operational.
