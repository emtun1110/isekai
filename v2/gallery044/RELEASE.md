# ISEKAI 0.3.44
- Integrated the verified 0.3.42 gallery code into the exact 0.3.43 runtime without replacing unrelated gameplay classes.
- Static gallery: 58 locally supplied model images; selected preview supports 512×512 source idle clips, on-demand server-to-client sync, hash cache, texture release and static fallback.
- Existing private models and rendered portraits are deliberately not included in public packages. The server owner installs their locally backed-up gallery in config/isekai-previews and config/isekai-motion. Client/server update together with the existing BAT.
- Existing world, playerdata, ownership, YSM config and local preview files preserved by the updater; see QA checks.
