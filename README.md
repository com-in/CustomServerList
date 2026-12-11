# CustomServerList

A customizable entry management mod for Minecraft.

CustomServerList aims to let players and modpack creators add and manage custom entries in Minecraft's singleplayer and multiplayer menus, with flexible JSON configuration and an in-game editor.

> [!WARNING]
> **Work in Progress**
>
> CustomServerList is currently under active development. Some features described in the roadmap are not yet available.

## Features

- **In-game Configuration GUI** — Manage custom entries through the mod configuration screen.
- **JSON Configuration** — Store each entry in an independent JSON file.
- **Entry Management** — Create, edit, and delete custom entries.
- **Display Settings** — Configure whether an entry targets the singleplayer menu, multiplayer menu, or both.
- **Sorting Options** — Configure entry priority and pinned status.
- **Permission Controls** — Restrict editing or deletion through the in-game GUI.
- **Custom Actions** — Configure URL-opening actions for entries.

- **Custom List Entries** — Show entries with two description lines and an optional icon in Minecraft's world and server lists.

## Compatibility

| Minecraft | Loader | Java |
|---|---|---|
| 1.20.1 | Forge 47.4.x | 17 |
| 1.20.2–1.20.4 | Matching NeoForge 20.2–20.4 | 17 |
| 1.20.5–1.20.6 | Matching NeoForge 20.5–20.6 | 21 |
| 1.21–1.21.1 | Matching NeoForge 21.0–21.1 | 21 |

Install the client-side JAR named for your exact Minecraft version and loader.

The configuration screens follow the game's language setting for English and Simplified Chinese.

## Configuration

CustomServerList stores configuration files in:

```text
.minecraft/
└── config/
    └── customserverlist/
        └── entries/
            ├── example.json
            └── cmclauncher.json
```

Each JSON file represents a single custom entry. The filename should match the entry's ID.

### Example Configuration

```json
{
  "id": "cmclauncher",
  "name": "CMCLauncher",
  "descriptionLine1": "Visit the official CMCLauncher project",
  "descriptionLine2": "Opens the project on GitHub",
  "icon": "icons/cmclauncher.png",
  "display": "singleplayer",
  "pinned": true,
  "allowDelete": true,
  "allowEdit": true,
  "enabled": true,
  "sortOrder": 0,
  "action": "open_url",
  "url": "https://github.com/CMCLauncher-Dev/CMCLauncher"
}
```

### Configuration Reference

| Property | Type | Description |
|---|---|---|
| `id` | String | Unique identifier and JSON filename |
| `name` | String | Display name |
| `descriptionLine1` | String | First description line. Existing `description` fields are read as the first line. |
| `descriptionLine2` | String | Second description line |
| `icon` | String | Path to a 64×64 PNG relative to `config/customserverlist/entries`. An empty path or an unreadable icon uses the default icon. |
| `display` | String | `singleplayer`, `multiplayer`, or `both` |
| `pinned` | Boolean | Whether to show the entry above saved worlds or servers |
| `allowDelete` | Boolean | Whether deletion is allowed through the GUI |
| `allowEdit` | Boolean | Whether editing is allowed through the GUI |
| `enabled` | Boolean | Whether the entry is enabled |
| `sortOrder` | Integer | Lower values appear first among entries with the same pinned status |
| `action` | String | `none` or `open_url` |
| `url` | String | Target URL for the `open_url` action |

The `allowDelete` and `allowEdit` settings are GUI restrictions, not file-system security controls.

## In-game Configuration

To manage entries:

1. Launch Minecraft with CustomServerList installed.
2. Open the **Mods** menu.
3. Select **CustomServerList**.
4. Click **Config**.
5. Create, edit, or delete entries using the configuration interface.

Changes are saved to JSON files automatically when using the editor's save action.

In the world or server list, double-click an entry or select it and use the primary button to open its configured URL after confirmation.

## Development

### Requirements

- JDK 21 to run Gradle, plus JDK 17 for targets through Minecraft 1.20.4
- Git
- A Java IDE, such as IntelliJ IDEA
- Gradle (wrapper included in the project)

### Build

Clone the repository:

```bash
git clone https://github.com/com-in/CustomServerList.git
cd CustomServerList
```

Build the mod:

**Windows**

```powershell
.\gradlew.bat build
```

**Linux / macOS**

```bash
./gradlew build
```

The default target is Minecraft 1.21.1. Build another target with
`./gradlew assemble -PtargetMinecraft=1.20.1` or on Windows
`.\gradlew.bat assemble -PtargetMinecraft=1.20.1`. The default JAR goes in
`build/libs/`. Other targets write to `build/<minecraft>/libs/`.
For 1.20.2, 1.20.3, and 1.20.5, pass `--no-configuration-cache` when running
the older NeoGradle toolchain. Use `-Pmod_version=<version>` to set the JAR's
version for a release.

### Publishing

Before publishing a GitHub Release, attach the JARs using the name
`customserverlist-<minecraft>-<loader>-<version>.jar`. The publish workflow uses
the attached JARs and the GitHub release notes to create a corresponding version
on Modrinth and CurseForge for each Minecraft version and loader. GitHub releases
marked **Pre-release** sync as **Beta** on both platforms.

Set the repository Actions variables `MODRINTH_PROJECT_ID` and
`CURSEFORGE_PROJECT_ID` and the Actions secrets `MODRINTH_TOKEN` and
`CURSEFORGE_TOKEN` before publishing.

### Run Development Client

**Windows**

```powershell
.\gradlew.bat runClient
```

**Linux / macOS**

```bash
./gradlew runClient
```

## Roadmap

- [x] JSON-based entry configuration
- [x] In-game entry management GUI
- [x] Mod configuration screen integration
- [x] Entry creation, editing, and deletion
- [x] Display custom entries in the singleplayer world list
- [x] Display custom entries in the multiplayer server list
- [x] Custom entry icons
- [ ] Improved editor layout and field descriptions
- [x] English and Simplified Chinese localization
- [ ] Additional entry actions
- [ ] Stable public release

## Contributing

Issues, bug reports, and feature suggestions are welcome.

If you encounter a problem, please include your Minecraft version, NeoForge version, mod version, and relevant logs when opening an issue.

## Links

- **GitHub:** https://github.com/com-in/CustomServerList
- **Issues:** https://github.com/com-in/CustomServerList/issues

## License

Please refer to the `LICENSE` file in the repository for licensing information.
