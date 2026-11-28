# Setworked

Setworked displays supported mods' equipment set bonuses in Setworks tooltips and lets pack authors customize the presentations and add bonuses with Setworks scripts.

## Requirements

Setworked targets Minecraft 1.12.2 on [Cleanroom](https://github.com/CleanroomMC/Cleanroom). It requires [Setworks](https://www.curseforge.com/minecraft/mc-mods/setworks/files/9434914) 1.1.0 or newer and [MixinBooter](https://www.curseforge.com/minecraft/mc-mods/mixin-booter) 12.1 or newer. Install Setworks and the same Setworked release on the dedicated server and each connecting client. The release was tested with Setworks 1.1.0 and the MixinBooter supplied by Cleanroom 0.7.14-alpha.

## Pack configuration

`config/setworked.cfg` has one entry per supported set under `integrations`. In multiplayer, use the server's copy. Restart to apply changes.

- **Integrated** uses the unified set tooltip when the original equipment and bonus can be verified. This is the default.
- **Hide original only** hides recognized original set-bonus lines and keeps the set ID and equipment requirements for a pack-authored replacement.
- **Disabled** leaves the source tooltip in place and turns off Setworked's registration for that set.

Source mods still apply their original bonuses. An unsupported source version or configuration can leave the original tooltip in place. See the [supported sets, compatibility notes, and scripts](SCRIPTING.md) for IDs, provider requirements, and examples of editing descriptions and adding gameplay bonuses.

[Player-facing description](MOD-PAGE.md) · [Changelog](CHANGELOG.md) · [MIT License](LICENSE) · [Third-party notices](THIRD-PARTY-NOTICES.md)
