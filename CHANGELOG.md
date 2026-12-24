# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [21.1.0] - 2026-12-24
### Additions
- Supports ParCool 4.0.2.0 and Epic Fight 21.18.0, by arslan1510 (#18, #21). Older versions of both no longer work.
- Climbing poles and swinging on the grappling hook now have an Epic Fight pose.

### Changes
- The stamina source setting now asks before throwing away changes, and can only be edited in your own world.

### Fixes
- Grabbing ledges, chains and bars is now smooth, without snapping or bouncing up and down.
- Vaulting no longer throws you forward or into the block, and keeps your running speed.
- Moving along ledges, corners and chains no longer stutters.
- Parkour animations now start right away, instead of waiting for the server.
- Fixed right click not working while fast running, so you can block, eat and use bows (#16).
- Fixed the dodge costing no stamina.
- Fixed the stamina source setting being lost after a restart.
- Fixed the server logging an error about a client class on every start (#19).

## [21.0.0] - 2026-01-19
### Additions
- Ported from Minecraft 1.20.1.
