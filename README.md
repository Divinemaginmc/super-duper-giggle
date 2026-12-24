<div align="center">
  <img src="docs/rolent-vs-divinemaginmc.jpg" width="100%" alt="Rolent & Divinemaginmc — The Legend of the Forgotten Spark" />

  <h1>ZOVEX KAZE — THE ORIGIN LORE</h1>
  <p><strong>One guy dropped the idea. One guy actually built it in the dark.</strong></p>

  <p>
    <img src="https://img.shields.io/badge/IDEA%20BY-ROLENT%20(AFK)-555555?style=flat-square" alt="Idea by Rolent" />
    <img src="https://img.shields.io/badge/FORGED%20BY-DIVINEMAGINMC-00d4ff?style=flat-square" alt="Forged by Divinemaginmc" />
    <img src="https://img.shields.io/badge/STATUS-TEMPORARY%20LORE%20DROP-ff4444?style=flat-square" alt="Temporary Lore Drop" />
  </p>
</div>

---

## The Chronicles of Two Creators

Every legend starts with a spark. Unfortunately, sometimes the guy holding the matches immediately walks away and forgets he ever lit a fire.

### Act I: The Prophecy of Rolent
On a quiet day in history, **Rolent** looked into the void, casually tossed out a brilliant idea, and achieved immediate inner peace—by **completely forgetting it existed**.

* **Contribution:** Dropped the spark.
* **Follow-up Rate:** Occasionally cares when reminded.
* **Current Location:** Somewhere in the mist, blissfully unaware that a whole Android app now exists because of a sentence he forgot he said.

### Act II: The Forge of Divinemaginmc
Meanwhile, in a pitch-black OLED studio, **Divinemaginmc** (Founder of **Vexia Studio**) caught that stray spark before it hit the floor and refused to let it die.

Armed with zero paid API keys, pure Termux grit, and GitHub Actions cloud builds, that forgotten idea was hammered into **`dev.vexia.zovex`** — the `v1.x` **Kaze** release line.

| Role | Creator | What Actually Happened |
| :--- | :--- | :--- |
| **The Spark** | **Rolent** | Gave the idea, vanished into the fog, might check back later |
| **The Forge** | **Divinemaginmc** | Built the UI, wired the AI, shipped the APKs, wrote this README |

---

## Why Is This Here?
Because when someone asks *"Any recent apps you're making?"* you send them the link — and they deserve to know the truth behind the code.

> *"Ideas are free. Shipping `v1.0 — Kaze` from a phone is a lifestyle."*  
> — **Divinemaginmc**

*(Don't worry — the real technical README is safely backed up for the Uno Reverse card.)*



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
