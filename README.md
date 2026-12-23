<div align="center">
  <img src="docs/showcase.png" width="100%" alt="Zovex Kaze — AI Companion ProMax Showcase" />

  # Zovex Kaze

  **Your assistant, always present — persistent memory, companion mode, and device automation on Android.**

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

**Zovex Kaze** is an Android AI companion and agent distribution maintained under **Vexia Studio** in [super-duper-giggle](https://github.com/Divinemaginmc/super-duper-giggle). It pairs a dark, low-noise mobile interface with companion chat, screen/context awareness, overlay widgets, and device-level workflows.

## UI & Feature Breakdown (From Showcase)

| Screen / Module | What It Shows | Core Capabilities |
| :--- | :--- | :--- |
| **Companion Canvas** | AI Companion header, avatar state, live voice waveform, and composer | Conversational replies, screen-context analysis, voice/text input |
| **Overlay & Widgets** | Floating AI Assistant overlay widgets and automation bubbles | Quick-launch actions, system-wide task execution cards, app shortcuts |
| **Command & Learning Deck** | Agent Command & Learning Dashboard with real-time process chart | Process telemetry, task migration, tool integration, memory/learning toggles |
| **System Controls** | Toggleable automation rows and device routing switches | Background execution, Shizuku/ADB-style helpers, guarded action triggers |

## Architecture & Build Pipeline

* **Repository Sync:** Mirrored from `AAAelina/rikkahub-agent-ProMax` (`master`) into `main` via [Actions](https://github.com/Divinemaginmc/super-duper-giggle/actions) while preserving `.github/` workflows.
* **Target Runtime:** Android package `dev.vexia.zovex` (re-ID and keystore signing handled in CI).
* **Recommended CI Builds:** Run Gradle and `web-ui` (`Bun`) tasks on `ubuntu-latest` runners rather than local Termux compilations.

## Quick Start

### 1. Sync Upstream Source
Trigger **Sync Rikka Pro Max** from the [Actions](https://github.com/Divinemaginmc/super-duper-giggle/actions) tab (`workflow_dispatch`) to mirror the latest `master` tree into `main`.

### 2. Add Showcase Assets
Save your generated banner/screenshot to `docs/showcase.png` (and optional square icon to `docs/icon.png`) so the header renders in GitHub Markdown.

### 3. Build & Release (CI)
1. Configure release signing secrets in **Settings → Secrets and variables → Actions** if publishing signed APKs.
2. Run your Android release workflow on `ubuntu-latest` to produce and attach the APK artifact.

## License

Check the repository's `LICENSE` file and verify third-party obligations before redistribution.
