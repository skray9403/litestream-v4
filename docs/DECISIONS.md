# Project Decisions Log (`DECISIONS.md`)

| ID | Date | Stage | Decision | Rationale | Approved By |
| --- | --- | --- | --- | --- | --- |
| DEC-001 | 2026-11-29 | Stage 0 | Selected **Full** track (`0–15`, `14A–14J`) with HTML design-source mode and Pixel 8a primary target. | User requested full end-to-end execution ("Do everything") on public `skray9403/litestream-v4`. | Human |
| DEC-002 | 2026-11-29 | Stage 2 | Enforced Stage 2 UX Audit before Stage 3 Competitive Research per Global Preamble Rule 1. | Ensured every Stage 3 recommendation maps to verified `UX_AUDIT.md` findings. | Human |
| DEC-003 | 2026-11-30 | Stage 8 | Moved `Cast`, `Audio & CC`, and `Settings` out of the portrait bottom-right dock capsule into a `48dp`-tall horizontal action pill strip below the show title; widened the portrait player dock to a roomy 2-capsule bar (`[58dp Back] + [296dp Transport]`). | Eliminates cramped `38dp` targets (`UX-03`), keeps 16:9 video frame unobstructed, and supersedes `PRD.md` §5 #4 wording (`DQA-01`). | Human |
| DEC-004 | 2026-11-30 | Stage 10 | Approved & **FROZEN** `docs/DESIGN_SPEC.md` for Stage 11 Jetpack Compose implementation. | Zero open Critical/High issues in `DESIGN_APPROVAL_REPORT.md`; all future design changes must go through `CHANGE_REQUESTS.md`. | Human |
| DEC-005 | 2026-11-30 | Post-Stage 11 | Approved locked change-request set `CR-001`–`CR-010` across dependency-ordered Batches A–D (`CR-002->001`, `CR-004->003`, `CR-005->007->006`, Stage 12 evidence-only `CR-008–010`). | Consolidates navigation ownership, removes unimplemented P2 chrome & Cast dead controls, adds deterministic local source failover, and enforces Stage 12 device evidence before any new feature work. | Human |
