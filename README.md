# CPS Limiter - Minecraft 1.7.10 Anticheat Plugin

A simple and reliable CPS (Clicks Per Second) limiter plugin for Minecraft 1.7.10 servers.

## Features

- **Event-based CPS limiter**: Reliable and simple, uses `PlayerInteractEvent` to detect and limit clicks
- **Optional packet-based limiter**: More accurate detection using ProtocolLib (counts clicks even when they miss)
- **Rolling window**: Uses a configurable time window (default 1 second) to calculate CPS
- **Fully configurable**: All settings and messages can be customized in `config.yml`
- **Minimal dependencies**: Uses local JAR files to avoid dependency issues with 1.7.10

## Setup

1. **Place required JAR files in `libs/` folder:**
   - `spigot-1.7.10-R0.1.jar` - Your Spigot server JAR
   - `ProtocolLib-3.6.5.jar` - Only needed if you want to use packet-based limiter

2. **Build the plugin:**
   ```bash
   ./gradlew build
   ```
   (or `gradlew.bat build` on Windows)

3. **The compiled JAR will be in `build/libs/cps-limiter.jar`**

4. **Install:**
   - Copy `cps-limiter.jar` to your server's `plugins/` folder
   - If using packet-based mode, make sure ProtocolLib is installed
   - Restart your server

## Configuration

Edit `plugins/CpsLimiter/config.yml` after first run:

```yaml
event-based:
  enabled: true
  
packet-based:
  enabled: false  # Requires ProtocolLib

cps-limit: 15
cps-window: 1000  # milliseconds

messages:
  cps-exceeded: "&cYou are clicking above 15 CPS"
  reload-success: "&aCPS Limiter reloaded successfully!"
  reload-error: "&cError reloading config!"
```

## Commands

- `/cpslimiter reload` - Reload the plugin configuration (requires `cpslimiter.admin` permission)

## How It Works

The plugin tracks clicks in a rolling time window. When a player clicks above the configured limit, their attack is cancelled and they receive a warning message.

- **Event-based mode**: Checks `PlayerInteractEvent` for left-clicks (attacks). Simple and reliable.
- **Packet-based mode**: Uses ProtocolLib to intercept attack packets directly. More accurate but requires ProtocolLib.

## Building

This project uses Gradle with Kotlin DSL. Make sure you have:
- Java 8 JDK
- Gradle (or use the included wrapper)

Build command:
```bash
./gradlew build
```

## License

You can modify and use this plugin as needed for your server.

