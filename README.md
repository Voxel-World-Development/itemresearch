# Item Research

Item research and creative reproducibility in voxel worlds.

## Concept

Item Research introduces a progression system through which players can acquire the ability to reproduce items by sacrificing previously acquired examples of those items.

Rather than granting unrestricted access to creative resources, the system allows creative reproducibility to develop progressively through gameplay.

The mod adapts the research methodology of EmptyStar's Researcher mod for Luanti to Minecraft.

Item Research is developed within the [Voxel World Development](https://github.com/Voxel-World-Development) project, with an emphasis on conceptual and thematic consistency across voxel world environments.

## Current implementation

- Minecraft Java Edition 26.3
- Fabric Loader 0.20.1
- Fabric API 0.170.0+26.3
- Java 25
- Mod version 1.0.0

The current implementation uses Minecraft commands for player interaction.

## Research methodology

Players sacrifice items to accumulate research points toward ten progressive research levels.

Research requirements are influenced by:

- Item stack capacity.
- Craftability.
- References in world generation resources.

Research efficiency can increase through consecutive research of identical or related items and through previously completed research levels within related item groups.

Upon completing research, the item becomes available for unlimited reproduction through the duplication command, subject to inventory capacity.

## Commands

Hold an item in your main hand when examining or sacrificing it.

| Command | Function |
|---|---|
| `/research` | Display research progress, estimated remaining requirements and item classification. |
| `/research sacrifice <amount>` | Sacrifice a specified quantity of the held item, up to the amount required to complete research. |
| `/research sacrifice all` | Sacrifice items from the held stack until research is completed or the stack is exhausted. |
| `/research list` | Display the first page of the research catalogue. |
| `/research list <page>` | Display a specified catalogue page. |
| `/research duplicate <item>` | Reproduce up to one stack of a successfully researched item. |

The duplication command provides suggestions for previously unlocked items.

## Research persistence

Research progress and completed achievements are stored persistently through Minecraft's saved data system.

Research records are associated with individual player UUIDs.

Completed research is explicitly recorded so that previously unlocked items remain reproducible even if their calculated research requirements subsequently change.

Research records are associated with the server's saved data and are not automatically transferred between independent server installations.

## Current limitations

- Research requirements and bonuses are not yet externally configurable.
- Research applies to registered item types rather than individual item components, enchantments or other unique characteristics.
- Recipe and world generation classifications are established at server startup.
- World generation classification is based on resource references rather than direct observation of generated terrain.
- Compatibility with arbitrary third-party mods has not been comprehensively tested.
- The current implementation does not include a graphical research interface or research table blocks.

## Building from source

A Java 25 development environment is required.

On Windows:

```powershell
.\gradlew.bat build
```

On Linux:

```bash
./gradlew build
```

Compiled artifacts are produced in `build/libs/`.

## Development direction

Item Research is intended to maintain a conceptual identity independent of its particular game engine.

Potential future development includes improved configurability, alternative player interfaces, broader compatibility and corresponding implementations for other voxel world environments.

These are developmental possibilities rather than commitments to particular features or release schedules.

## Intellectual provenance

Item Research adapts concepts and calculations from [Researcher](https://github.com/EmptyStar/researcher), developed by EmptyStar for Luanti.

See [CREDITS.md](CREDITS.md) for contributor information, intellectual provenance and acknowledgment of AI-assisted development.

## Licensing

Original contributions are dedicated to the public domain under CC0 1.0 Universal.

Applicable material adapted from Researcher retains the MIT License.

See [LICENSE](LICENSE) and the [LICENSES](LICENSES/) directory for further information.

## Preservation and citation

Item Research is preserved through Software Heritage and Zenodo.

- [Software Heritage — initial archived source revision](https://archive.softwareheritage.org/swh:1:rev:56a800fcd3c47be15fa520cdb2314663c5a5ef69/)
- [Zenodo — version 1.0.0](https://doi.org/10.5281/zenodo.25583117)
- [Zenodo — all preserved versions](https://doi.org/10.5281/zenodo.25583116)

These records preserve developmental states of Item Research independently of its continuing development on GitHub.

## Repository

https://github.com/Voxel-World-Development/itemresearch
