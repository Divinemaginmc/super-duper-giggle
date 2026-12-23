<div align="center">
  <img src="docs/showcase.png" width="100%" alt="Zovex Kaze — AI Companion Showcase" />

  # Zovex Kaze

  **An Android AI companion built for quiet speed, persistent memory, and hands-on device control.**

  <p>
    <a href="https://github.com/Divinemaginmc/super-duper-giggle/releases">
      <img src="https://img.shields.io/github/v/release/Divinemaginmc/super-duper-giggle?include_prereleases&style=flat-square&label=release&color=blue" alt="Release" />
    </a>
    <a href="https://github.com/Divinemaginmc/super-duper-giggle/releases">
      <img src="https://img.shields.io/github/downloads/Divinemaginmc/super-duper-giggle/total?style=flat-square&color=brightgreen" alt="Downloads" />
    </a>
    <a href="https://github.com/Divinemaginmc/super-duper-giggle/stargazers">
      <img src="https://img.shields.io/github/stars/Divinemaginmc/super-duper-giggle?style=flat-square&color=yellow" alt="Stars" />
    </a>
  </p>
</div>

---

## Overview

**Zovex Kaze** is the `v1.x` (Awakening) release line from **Vexia Studio** in [`super-duper-giggle`](https://github.com/Divinemaginmc/super-duper-giggle). It focuses on a pure dark mobile workspace, low-friction voice and text chat, context-aware overlays, and repeatable automation workflows without visual clutter.

## Interface & Capabilities

| Module | Focus | What It Delivers |
| :--- | :--- | :--- |
| **Companion Canvas** | Primary conversation view | Live waveform feedback, screen-context prompts, and instant replies |
| **Overlay Bubbles** | Floating quick actions | On-demand triggers and task cards without leaving your active app |
| **Command Deck** | Process & learning view | Live telemetry, task routing, tool toggles, and memory controls |
| **System Controls** | Execution guardrails | Background switches, ADB/Shizuku-style helpers, and profile states |

## Architecture & Workflow

- **Package Identity:** `dev.vexia.zovex` (`v1.x` Kaze line; major rewrites evolve in place through Kagura, Susanoo, and Absolvex).
- **Cloud-First Builds:** Target `ubuntu-latest` GitHub Actions runners with Node 24, `Bun` (where web UI assets apply), and the pre-installed Android SDK rather than heavy local device compilations.
- **Sync Discipline:** Keep `.github/` workflows intact and exclude `README.md` during upstream mirrors so documentation stays consistent.

## Setup & Releases

1. **Upload visuals:** Add `docs/showcase.png` (and an optional square `docs/icon.png`) to `main` so header media resolves.
2. **Configure signing:** Store release keystore secrets under **Settings → Secrets and variables → Actions** before running APK release jobs.
3. **Ship builds:** Publish tagged APKs to the [Releases](https://github.com/Divinemaginmc/super-duper-giggle/releases) page via [Actions](https://github.com/Divinemaginmc/super-duper-giggle/actions).

## License

Review `LICENSE` in this repository and confirm any third-party component obligations before distributing builds.
