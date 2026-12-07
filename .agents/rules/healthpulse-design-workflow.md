---
trigger: model_decision
description: Apply this workflow whenever a request concerns UI/UX, visual design, accessibility, or animation/motion in this project.
---

# HealthPulse UI and Motion Workflow

For a UI, visual-design, or motion request in this project:

1. Read and follow the project design system:

@[HealthPulse design system](../../DESIGN.md)

2. Inspect the specific screen/component and its current interactions before editing. Limit changes to the scope the user requested; preserve existing behavior, navigation, authentication, data handling, and integrations. Do not remove or simplify features. Ask before a design request would require a behavior, architecture, dependency, backend, or data change.
3. This project’s Android interface uses Kotlin, Jetpack Compose, and Material 3. Use its existing native components and Compose animation APIs; do not introduce web animation libraries or another UI framework. Preserve the app’s existing fonts unless the user explicitly requests a font change.
4. Consult `.agents/skills/impeccable/SKILL.md` for relevant UI/UX work and the most relevant Emil motion skill(s) under `.agents/skills/` for animation work. Use only the skills relevant to the request; do not apply unrelated redesigns.
5. After implementation, run focused validation appropriate to the changed files (build/tests where practical), and report exactly what changed and what was or was not verified. Do not claim runtime or device verification unless it was performed.
