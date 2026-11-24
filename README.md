# meta-nxp-demo-experience

Yocto Project meta layer that integrates *GoPoint for i.MX Applications Processors* into the NXP i.MX Linux BSP.

[![License badge](https://img.shields.io/badge/License-MIT-green)](./licenses/MIT.txt)
[![Target badge](https://img.shields.io/badge/Target-i.MX_Applications_Processors-blue)](https://www.nxp.com/products/processors-and-microcontrollers/arm-processors/i-mx-applications-processors:IMX_HOME)
![Type badge](https://img.shields.io/badge/Type-Yocto_meta_layer-orange)
![Build badge](https://img.shields.io/badge/Build-BitBake-064F8C)

> **NOTE:** The NXP Demo Experience is now GoPoint for i.MX Applications Processors.

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Architecture](#architecture)
- [Process Flow](#process-flow)
- [Repository Structure](#repository-structure)
- [Supported boards](#supported-boards)
- [Releases](#releases)
- [Dependencies](#dependencies)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Installation](#installation)
- [Configuration](#configuration)
- [Building the Project](#building-the-project)
- [Running the Project](#running-the-project)
- [Examples](#examples)
- [Command Reference](#command-reference)
- [Troubleshooting](#troubleshooting)
- [Related Documentation](#related-documentation)
- [Support](#support)
- [Contributing](#contributing)
- [Licensing](#licensing)

## Overview

This repository holds the BitBake recipes and layer configuration needed to build and install the
*GoPoint for i.MX Applications Processors* package for i.MX MPUs. It is the Yocto integration point for
GoPoint: it fetches the launcher and the example applications, builds them for the target machine,
selects the per-SoC set of demos, and wires the launcher into the Weston desktop.

NXP's *GoPoint for i.MX Applications Processors* is a user-friendly application that launches pre-built
examples shipped with the Linux BSP, giving you hands-on experience with the capabilities of your i.MX
SoC. GoPoint targets anyone who wants to showcase the features of NXP SoCs. The examples are easy to run
for users of all skill levels, which makes complex use cases accessible to everyone. Some examples
require basic knowledge of Evaluation Kit (EVK) setup, such as changing Device Tree Blob (DTB) files.

For more information about GoPoint, see the
[GoPoint for i.MX Applications Processors User Guide (GPNTUG)](https://www.nxp.com/doc/GPNTUG).

This layer does not contain the launcher source code or the example applications themselves. Those live
in separate repositories. See [Dependencies](#dependencies) and
[Related Documentation](#related-documentation).

## Features

- Yocto meta layer compatible with the i.MX Linux BSP release structure.
- `packagegroup-imx-gopoint` package group that pulls in the launcher and the per-SoC demo set.
- `imx-gopoint` recipe that cross-compiles the Qt 6 / QML GoPoint launcher with CMake.
- `gopoint-base-apps` recipe that installs the example applications package into `/opt/gopoint-apps`.
- Per-machine demo selection driven by BSP machine overrides, such as `mx8mp-nxp-bsp` and `mx93-nxp-bsp`.
- `imx-image-full.bbappend` that adds the GoPoint launcher icon to `weston.ini` and sets the Weston
  session environment.
- Recipes for the bundled example applications, including Smart Kitchen, Smart Fitness, E-Bike,
  NNStreamer examples, EdgeLock Secure Enclave, Wi-Fi Selector, LLM Edge Studio, VLM Edge Studio,
  Ara2 Vision Examples, and Smart Device Gateway.

## Architecture

The diagram below is derived from the recipes and the layer configuration in this repository.

```mermaid
graph TD
    A["conf/layer.conf<br/>BBFILE_COLLECTIONS = imx-demo<br/>GPNT_APPS_FOLDER = /opt/gopoint-apps"] --> B["recipes-gopoint/"]
    B --> B1["packagegroup-imx-gopoint.bb<br/>per-machine DEMOS selection"]
    B --> B2["imx-gopoint_git.bb<br/>builds the launcher"]
    B --> B3["imx-image-full.bbappend<br/>weston.ini launcher entry"]
    B1 --> C["recipes-examples/<br/>example application recipes"]
    B1 --> C0["gopoint-base-apps.bb<br/>example applications package"]
    B2 --> D["nxp-demo-experience<br/>(launcher source, external repo)"]
    C0 --> E["nxp-demo-experience-demos-list<br/>(demo catalog, external repo)"]
    C --> F["/opt/gopoint-apps on target"]
    C0 --> F
    B2 --> G["/usr/bin/gopoint on target"]
```

*Figure 1. Layer structure. The package group selects which demo recipes are built for a given machine,
while the launcher recipe and the example applications package recipe fetch their sources from the
companion repositories.*

## Process Flow

The following flow shows how GoPoint reaches a target image when you build it from source.

```mermaid
graph LR
    S1["Set up the i.MX Yocto<br/>build environment"] --> S2["Add meta-nxp-demo-experience<br/>to bblayers.conf"]
    S2 --> S3["Select the fsl-imx-xwayland<br/>distribution"]
    S3 --> S4["Add packagegroup-imx-gopoint<br/>or build imx-image-full"]
    S4 --> S5["bitbake the image"]
    S5 --> S6["Flash the image<br/>to the EVK"]
    S6 --> S7["Launch GoPoint from the<br/>Weston launcher or the TUI"]
```

*Figure 2. End-to-end build and run flow for GoPoint through this meta layer.*

After the image boots, the launcher icon added by `imx-image-full.bbappend` appears in the Weston panel.
Click it to start GoPoint. See [Running the Project](#running-the-project).

## Repository Structure

```text
meta-nxp-demo-experience/
├── conf/
│   └── layer.conf                       # Layer definition, BBFILE priority, GPNT_APPS_FOLDER
├── recipes-gopoint/                     # Core GoPoint integration
│   ├── imx-gopoint/
│   │   ├── imx-gopoint_git.bb           # Builds the GoPoint launcher (Qt 6 / CMake)
│   │   └── nxp-demo-experience_git.bb   # Legacy recipe name for the launcher
│   ├── imx-image-full/
│   │   └── imx-image-full.bbappend      # Adds the launcher icon to weston.ini
│   └── packagegroup/
│       └── packagegroup-imx-gopoint.bb  # Per-machine demo selection
├── recipes-examples/                    # Recipes for the bundled example applications
│   ├── gopoint-base-apps/               # Example applications package (demo catalog and scripts)
│   ├── imx-ara2-vision-examples/
│   ├── imx-camera-rotation/
│   ├── imx-ebike/
│   ├── imx-ele-app/
│   ├── imx-lane_detection/
│   ├── imx-llm-edge-studio/
│   ├── imx-nnstreamer-examples/
│   ├── imx-smart-device-gateway/
│   ├── imx-smart-fitness/
│   ├── imx-smart-kitchen/
│   ├── imx-vlm-edge-studio/
│   └── imx-voice-player/
├── recipes-extended/
│   └── qhull/                           # qhull bbappend required by example dependencies
├── licenses/
│   └── MIT.txt                          # MIT license text for this layer
├── LICENSE.txt                          # NXP Online Code Hosting license for GoPoint content
├── SW-Content-Register.txt              # Software content register
└── SBOM-*.spdx.json                     # Software bill of materials
```

## Supported boards

| i.MX Series | Product |
|----|----|
| i.MX 9 | i.MX 91 EVK<br>i.MX 91 FRDM<br>i.MX 93 EVK<br>i.MX 93 FRDM<br>i.MX 943 EVK<br>i.MX 95 EVK<br>i.MX 95 FRDM |
| i.MX 8 | i.MX 8M Mini EVK<br>i.MX 8M Nano EVK<br>i.MX 8M Plus EVK<br>i.MX 8M Plus FRDM<br>i.MX 8ULP EVK<br>i.MX 8M Quad EVK<br>i.MX 8QuadMax MEK<br>i.MX 8QuadXPlus MEK |
| i.MX 7 | i.MX 7ULP EVKB |

> **NOTE:** This table is referenced by the GoPoint User Guide and by the companion repositories through
> the `#supported-boards` anchor. Keep the heading text unchanged so those links keep working.

## Releases

Releases are tracked against the i.MX Linux software releases. Supported releases are listed below.

| Release | Yocto Project Version | Linux Software Release |
|----|----|----|
| Wrynose | 5.4 | 6.18.20_2.0.0<br>6.18.37_2.1.0<br>6.18.54_2.2.0 |
| Whinlatter | 5.3 | 6.18.2_1.0.0 |
| Walnascar | 5.2 | 6.12.20_2.0.0<br>6.12.34_2.1.0<br>6.12.49_2.2.0 |
| Styhead | 5.1 | 6.12.0_1.0.0 |
| Scarthgap | 5.0 | 6.6.23_2.0.0<br>6.6.36_2.1.0<br>6.6.52_2.2.0 |
| Nanbield | 4.3 | 6.6.3_1.0.0 |
| Mickledore | 4.2 | 6.1.22_2.0.0<br>6.1.36_2.1.0<br>6.1.55_2.2.0 |
| Langdale | 4.1 | 6.1.1_1.0.0 |
| Kirkstone | 4.0 | 5.15.32_2.0.0<br>5.15.52_2.1.0<br>5.15.71_2.2.0 |
| Honister | 3.4 | 5.15.5_1.0.0 |
| Hardknott | 3.3 | 5.10.35_2.0.0<br>5.10.52_2.1.0<br>5.10.72_2.2.0 |
| Gatesgarth | 3.2 | 5.10.9_1.0.0 |
| Zeus | 3.0 | 5.4.47_2.2.0<br>5.4.70_2.3.0<br>5.4.70_2.3.1 |

Each release of this layer uses a Yocto codename branch, for example `wrynose-6.18.54-2.2.0`, while the
companion repositories use `lf-*` branches.

The table below lists the GoPoint framework components for the `lf-6.18.54_2.2.0` release.

| Name | Branch |
|---|---|
| `nxp-demo-experience` | `lf-6.18.54_2.2.0` |
| `nxp-demo-experience-demos-list` | `lf-6.18.54_2.2.0` |
| `nxp-demo-experience-assets` | `lf-6.18.54_2.2.0` |
| `meta-nxp-demo-experience` | `wrynose-6.18.54-2.2.0` |

### Changes in the lf-6.18.54_2.2.0 release

- Removed the `imx-wifi-selector`, `imx-video-to-texture`, and `imx-car-navigation` recipes, together with
  the Python recipes that only served Car Navigation. Wi-Fi configuration is available from the GoPoint
  home page.
- Pinned the `imx-gopoint` and `gopoint-base-apps` recipes to the `lf-6.18.54_2.2.0` release commits of the
  launcher and the example applications package.
- Added `whinlatter` and `wrynose` to `LAYERSERIES_COMPAT`.
- Added the Python, Cairo, GObject, and Pango runtime dependencies that `imx-smart-device-gateway` needs,
  and fixed its espeak-ng installer path.
- Added `boost` and `opencv` to the build dependencies of `imx-ara2-vision-examples`.
- Updated `imx-voice-player` to the current `INSANE_SKIP` override syntax.

### Changes in the lf-6.18.37_2.1.0 release

- Updated the `imx-gopoint` recipe to build the launcher with CMake, install the `gopoint` binary, and
  install the launcher's Wi-Fi helper scripts.
- Updated the `imx-smart-device-gateway` recipe to install its scripts from the upstream source instead of
  local patches and files.
- Updated the launcher, example applications, and Ara2 Vision Examples, LLM Edge Studio, and VLM Edge
  Studio recipes to the `lf-6.18.37_2.1.0` revisions.

## Dependencies

| Dependency | Purpose | Location |
|---|---|---|
| `nxp-demo-experience` | GoPoint launcher source code, built by `imx-gopoint_git.bb` | [nxp-demo-experience](https://github.com/nxp-imx-support/nxp-demo-experience) |
| `nxp-demo-experience-demos-list` | Example applications package and demo catalog, installed by `gopoint-base-apps.bb` | [nxp-demo-experience-demos-list](https://github.com/nxp-imx-support/nxp-demo-experience-demos-list) |
| `nxp-demo-experience-assets` | Models, videos, and other large assets downloaded at runtime by the demos | [nxp-demo-experience-assets](https://github.com/nxp-imx-support/nxp-demo-experience-assets) |
| `meta-imx` | NXP i.MX BSP layers that this layer extends | [meta-imx](https://github.com/nxp-imx/meta-imx/) |

This layer must be added on top of a working i.MX Yocto build environment. It relies on the
`*-nxp-bsp` machine overrides and on the `imx-image-full` image recipe provided by `meta-imx`.

## Prerequisites

| Requirement | Notes |
|---|---|
| Linux build host | A host supported by the i.MX Yocto Project release you are building |
| i.MX Yocto build environment | Set up as described in the [i.MX Yocto Project User's Guide (UG10164)](https://www.nxp.com/doc/UG10164) |
| `repo`, `git`, and BitBake host packages | Installed as required by UG10164 for your host distribution |
| Distribution | `fsl-imx-xwayland`, because GoPoint requires a Wayland and Qt 6 capable image |
| Supported machine | See [Supported boards](#supported-boards) |
| Disk space and time | A full i.MX image build requires a large amount of both. See UG10164 for current figures. |

## Getting Started

If you build a released i.MX BSP, this layer is already part of the manifest and no manual step is
needed. Continue with [Building the Project](#building-the-project).

To use this layer standalone, clone it next to your other Yocto layers.

1. Clone the repository.

   ```bash
   git clone https://github.com/nxp-imx-support/meta-nxp-demo-experience.git
   cd meta-nxp-demo-experience
   ```

2. Check out the branch that matches your BSP release. Use a Yocto codename branch such as
   `wrynose-6.18.54-2.2.0`.

   ```bash
   git checkout wrynose-6.18.54-2.2.0
   ```

3. Confirm which branch you are on before building.

   ```bash
   git status
   ```

4. Continue with [Installation](#installation).

## Installation

*GoPoint for i.MX Applications Processors* is part of the i.MX Linux software releases as of
`5.4.47_2.2.0`. To install a released BSP, follow the
[i.MX Yocto Project User's Guide (UG10164)](https://www.nxp.com/doc/UG10164) for that release.

You can also obtain GoPoint without building it. Prebuilt images that include GoPoint are published as
binary demo files on [Embedded Linux for i.MX Applications Processors (IMXLINUX)](https://www.nxp.com/IMXLINUX).

### Add the layer to an existing build

From your build directory, add the layer with `bitbake-layers`. Adjust the path so that it points at
your clone.

```bash
source imx-setup-release.sh -b build
bitbake-layers add-layer ../sources/meta-nxp-demo-experience
```

Confirm that the layer is active. The layer reports itself as `imx-demo` with priority `7`.

```bash
bitbake-layers show-layers
```

## Configuration

### Layer variables

These variables are defined in `conf/layer.conf` and in the recipes. Override them in `local.conf` when
you need to change the defaults.

| Variable | Default | Purpose |
|---|---|---|
| `GPNT_APPS_FOLDER` | `/opt/gopoint-apps` | Install location on the target for the example applications package |
| `NXP_DEMO_SRC` | `git://github.com/nxp-imx-support/nxp-demo-experience.git;protocol=https` | Launcher source repository |
| `NXP_DEMO_BRANCH` | Launcher release branch | Launcher branch fetched by `imx-gopoint_git.bb` |
| `NXP_DEMO_LIST_SRC` | `git://github.com/nxp-imx-support/nxp-demo-experience-demos-list.git;protocol=https` | Example applications package repository |
| `BBFILE_PRIORITY_imx-demo` | `7` | Layer priority |

For example, to pin the launcher to a specific release branch, add the following to `conf/local.conf`.

```text
NXP_DEMO_BRANCH = "lf-6.18.54_2.2.0"
```

### Per-machine demo selection

`packagegroup-imx-gopoint.bb` appends demo recipes to the `DEMOS` variable based on the BSP machine
override. The table below reflects the current contents of that recipe.

| Machine override | Additional demo recipes |
|---|---|
| all machines | `gopoint-base-apps` |
| `mx8qm-nxp-bsp` | `imx-nnstreamer-examples` |
| `mx8mm-nxp-bsp` | `imx-smart-kitchen`, `imx-voice-player`, `imx-nnstreamer-examples`, `imx-ebike`, `imx-camera-rotation` |
| `mx8mp-nxp-bsp` | `imx-smart-kitchen`, `imx-voice-player`, `imx-smart-fitness`, `imx-nnstreamer-examples`, `imx-ebike`, `imx-lane-detection`, `imx-camera-rotation`, `imx-ara2-vision-examples`, `imx-llm-edge-studio`, `imx-vlm-edge-studio`, `imx-smart-device-gateway` |
| `mx8ulp-nxp-bsp` | `imx-camera-rotation` |
| `mx93-nxp-bsp` | `imx-voice-player`, `imx-smart-kitchen`, `imx-nnstreamer-examples`, `imx-ebike`, `imx-ele-app`, `imx-smart-fitness` |
| `mx95-nxp-bsp` | `imx-nnstreamer-examples`, `imx-camera-rotation`, `imx-ara2-vision-examples`, `imx-llm-edge-studio`, `imx-vlm-edge-studio`, `imx-smart-device-gateway` |

### Image integration

`imx-image-full.bbappend` runs a rootfs post-process command that adds two launcher entries to
`/etc/xdg/weston/weston.ini`, one for GoPoint and one for the Weston terminal, and appends the Weston
session environment below to `/etc/default/weston`.

```text
HOME=/root/
QT_QPA_PLATFORM=wayland
```

On i.MX 93, the launcher entry additionally sets `QMLSCENE_DEVICE=softwarecontext`, because that SoC has
no 3D GPU.

## Building the Project

Set up the i.MX Yocto build environment as described in
[UG10164](https://www.nxp.com/doc/UG10164), selecting the `fsl-imx-xwayland` distribution and a machine
from [Supported boards](#supported-boards).

```bash
DISTRO=fsl-imx-xwayland MACHINE=imx95-19x19-lpddr5-evk source imx-setup-release.sh -b build
```

GoPoint is already part of `imx-full-image` when the `fsl-imx-xwayland` distribution is selected on
supported devices, so building that image is usually all you need.

```bash
bitbake imx-image-full
```

To add GoPoint to a different image, include the package group in `conf/local.conf`.

```text
IMAGE_INSTALL:append = " packagegroup-imx-gopoint"
```

You can also build just the package group or an individual recipe, which is useful when you are
iterating on this layer.

```bash
bitbake packagegroup-imx-gopoint
bitbake imx-gopoint
bitbake gopoint-base-apps
```

To inspect what the package group resolves to for the machine you selected, run the following.

```bash
bitbake -e packagegroup-imx-gopoint | grep "^DEMOS="
```

## Running the Project

This layer produces packages. Flash the resulting image to your EVK by following
[UG10164](https://www.nxp.com/doc/UG10164) and the
[i.MX Linux User's Guide (UG10163)](https://www.nxp.com/docs/en/user-guide/UG10163.pdf), then start
GoPoint on the board.

> **NOTE:** If prompted for a login, the default user name is `root` and no password is required.

### Graphical user interface

On boards where GoPoint is available, an NXP logo appears in the top left-hand corner of the screen.
Click this logo to start the demo launcher. This entry is the one added by `imx-image-full.bbappend`.

Only one demo can run at a time. For internet access, use the Wi-Fi Selector on supported boards to
connect to a Wi-Fi network.

### Text user interface

You can also launch demos from the command line, either by logging in to the board remotely or through
the onboard serial debug console. Most demos still require a display to run successfully.

```console
# gopoint tui
```

For full instructions on both interfaces, see the
[GoPoint for i.MX Applications Processors User Guide (GPNTUG)](https://www.nxp.com/doc/GPNTUG) and the
[nxp-demo-experience](https://github.com/nxp-imx-support/nxp-demo-experience) repository.

### Verify the installation on the target

Confirm that the launcher and the example applications package landed in the expected locations.

```console
root@imx95evk:~#  which gopoint
root@imx95evk:~#  ls /opt/gopoint-apps/
```

## Examples

A minimal end-to-end flow, from cloning this layer to a flashable image, looks like this.

```bash
# 1. Clone this layer next to your other Yocto layers
git clone https://github.com/nxp-imx-support/meta-nxp-demo-experience.git
cd meta-nxp-demo-experience
git checkout wrynose-6.18.54-2.2.0
cd ..

# 2. Set up the build environment for your machine
DISTRO=fsl-imx-xwayland MACHINE=imx95-19x19-lpddr5-evk source imx-setup-release.sh -b build

# 3. Make sure the layer is part of the build
bitbake-layers add-layer ../sources/meta-nxp-demo-experience
bitbake-layers show-layers

# 4. Build an image that includes GoPoint
bitbake imx-image-full
```

To pin the launcher to a specific release branch, set `NXP_DEMO_BRANCH` in `conf/local.conf` before
step 4.

```text
NXP_DEMO_BRANCH = "lf-6.18.54_2.2.0"
```

For the list of demos included in GoPoint and per-demo instructions, see the
[GoPoint for i.MX Applications Processors User Guide (GPNTUG)](https://www.nxp.com/doc/GPNTUG) and the
[example applications package](https://github.com/nxp-imx-support/nxp-demo-experience-demos-list).

## Command Reference

| Task | Command |
|---|---|
| Clone this layer | `git clone https://github.com/nxp-imx-support/meta-nxp-demo-experience.git` |
| Switch to a release branch | `git checkout wrynose-6.18.54-2.2.0` |
| Check working tree state | `git status` |
| Set up the build environment | `DISTRO=fsl-imx-xwayland MACHINE=<machine> source imx-setup-release.sh -b build` |
| Add this layer to the build | `bitbake-layers add-layer ../sources/meta-nxp-demo-experience` |
| List active layers | `bitbake-layers show-layers` |
| Build a full image with GoPoint | `bitbake imx-image-full` |
| Build only the GoPoint package group | `bitbake packagegroup-imx-gopoint` |
| Build only the launcher | `bitbake imx-gopoint` |
| Build only the example applications package | `bitbake gopoint-base-apps` |
| Show the resolved demo list for the machine | `bitbake -e packagegroup-imx-gopoint \| grep "^DEMOS="` |
| Show the recipe that provides a package | `bitbake-layers show-recipes imx-gopoint` |
| Clean a recipe before rebuilding | `bitbake -c cleansstate imx-gopoint` |
| Force a refetch of an `AUTOREV` recipe | `bitbake -c cleanall imx-gopoint` |
| Start the text user interface on the board | `gopoint tui` |

## Troubleshooting

| Symptom | Likely cause | Suggested action |
|---|---|---|
| `Nothing PROVIDES 'packagegroup-imx-gopoint'` | The layer is not in `bblayers.conf` | Run `bitbake-layers add-layer` and confirm with `bitbake-layers show-layers` |
| `Nothing RPROVIDES` a demo recipe | The demo is not enabled for your machine override | Check the [per-machine demo selection](#per-machine-demo-selection) table and your `MACHINE` value |
| BitBake reports that the layer is not compatible with your Yocto series | `LAYERSERIES_COMPAT_imx-demo` in `conf/layer.conf` does not list your Yocto codename | Use the layer branch that matches your BSP release |
| No GoPoint icon on the Weston desktop | The image was not built from `imx-image-full`, so the `bbappend` did not run | Build `imx-image-full`, or replicate the `weston.ini` launcher entry in your own image recipe |
| GoPoint starts but the demo list is empty | The example applications package is missing on the target | Confirm `gopoint-base-apps` is installed and that `/opt/gopoint-apps` is populated |
| The launcher builds an unexpected revision | The launcher recipes use `AUTOREV`, so they track the tip of `NXP_DEMO_BRANCH` | Pin `NXP_DEMO_BRANCH`, or run `bitbake -c cleanall imx-gopoint` to refetch |
| GoPoint window is blank on i.MX 93 | i.MX 93 has no 3D GPU and requires the software QML backend | Use the `imx-image-full` launcher entry, which sets `QMLSCENE_DEVICE=softwarecontext` |

For general BitBake and image build failures, see the
[i.MX Yocto Project User's Guide (UG10164)](https://www.nxp.com/doc/UG10164).

## Related Documentation

### GoPoint repositories

| Repository | Contents |
|---|---|
| [meta-nxp-demo-experience](https://github.com/nxp-imx-support/meta-nxp-demo-experience) | This repository. Yocto meta layer, recipes, and the supported boards table. |
| [nxp-demo-experience](https://github.com/nxp-imx-support/nxp-demo-experience) | GoPoint launcher source code, build instructions, and UI documentation. |
| [nxp-demo-experience-demos-list](https://github.com/nxp-imx-support/nxp-demo-experience-demos-list) | Example applications package, demo catalog, and the per-demo supported SoC tables. |
| [nxp-demo-experience-assets](https://github.com/nxp-imx-support/nxp-demo-experience-assets) | Models, videos, and other large assets downloaded by the demos at runtime. |

### NXP documentation

| Reference | Link |
|---|---|
| GoPoint for i.MX Applications Processors User Guide (GPNTUG) | [https://www.nxp.com/doc/GPNTUG](https://www.nxp.com/doc/GPNTUG) |
| Embedded Linux for i.MX Applications Processors (IMXLINUX) | [https://www.nxp.com/IMXLINUX](https://www.nxp.com/IMXLINUX) |
| i.MX Yocto Project User's Guide (UG10164) | [https://www.nxp.com/doc/UG10164](https://www.nxp.com/doc/UG10164) |
| i.MX Linux User's Guide (UG10163) | [https://www.nxp.com/docs/en/user-guide/UG10163.pdf](https://www.nxp.com/docs/en/user-guide/UG10163.pdf) |
| TSN 802.1Qbv Demonstration using i.MX 8M Plus (AN13995) | [https://www.nxp.com/doc/AN13995](https://www.nxp.com/doc/AN13995) |
| i.MX 8M Plus Gateway for Machine Learning Inference Acceleration (AN13650) | [https://www.nxp.com/doc/AN13650](https://www.nxp.com/doc/AN13650) |
| 8-microphone array board (8MIC-RPI-MX8) | [https://www.nxp.com/part/8MIC-RPI-MX8](https://www.nxp.com/part/8MIC-RPI-MX8) |
| i.MX 8MIC-RPI-MX8 Board Quick Start Guide | [https://www.nxp.com/webapp/Download?colCode=IMX-8MIC-QSG](https://www.nxp.com/webapp/Download?colCode=IMX-8MIC-QSG) (requires an nxp.com sign-in) |
| i.MX Applications Processors product page | [https://www.nxp.com/products/processors-and-microcontrollers/arm-processors/i-mx-applications-processors:IMX_HOME](https://www.nxp.com/products/processors-and-microcontrollers/arm-processors/i-mx-applications-processors:IMX_HOME) |
| Voice technology alternatives (VOICE) | [https://www.nxp.com/design/software/embedded-software/voice-technology:VOICE](https://www.nxp.com/design/software/embedded-software/voice-technology:VOICE) |

### In this repository

- [SW-Content-Register.txt](./SW-Content-Register.txt) for the software content register.
- [`licenses/`](./licenses) for license texts.
- `SBOM-*.spdx.json` for the software bill of materials.

## Support

Use the [NXP Community](https://community.nxp.com/) forums for all questions and issue reports about
i.MX Linux and GoPoint, including defects in this layer. The NXP Community forums are the supported
channel for this project.

When you report a build issue, include the following so it can be reproduced:

- Your board and SoC, for example i.MX 95 EVK, and the `MACHINE` value you used.
- The BSP release you are building, for example `lf-6.18.54_2.2.0`.
- The branch of this layer that you built from.
- The `DISTRO` and image target, for example `fsl-imx-xwayland` and `imx-image-full`.
- The exact BitBake command you ran and the full BitBake error output, including the failing task log.

## Contributing

This repository is not open to external contributions. It is released by NXP as part of the i.MX Linux
BSP, and changes are made through the internal NXP release process.

If you have found a defect or want to request a change, report it on the
[NXP Community](https://community.nxp.com/) forums rather than opening a pull request. See
[Support](#support) for the information to include.

## Licensing

The recipes and layer configuration in this repository are licensed under the
[MIT](./licenses/MIT.txt) license. See [SW-Content-Register.txt](./SW-Content-Register.txt), which
records MIT as the outgoing license for the `meta-nxp-demo-experience` package.

*GoPoint for i.MX Applications Processors* itself, which this layer fetches and builds, is licensed
under the [LA_OPT_Online Code Hosting NXP_Software_License](./LICENSE.txt) license.

Third-party components pulled in by the recipes keep their own licenses, which are declared in the
individual recipes and recorded in the SBOM files.
