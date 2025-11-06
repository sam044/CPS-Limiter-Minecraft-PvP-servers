# Setup Instructions

## Prerequisites

1. **Java 8 JDK** - Required for compilation
2. **Gradle** - Will be auto-installed via wrapper (or install manually)

## Step 1: Add Required JAR Files

Place the following JAR files in the `libs/` folder:

1. **spigot-1.7.10-R0.1.jar**
   - Your Spigot server JAR file
   - **Required** for compilation

2. **ProtocolLib-3.6.5.jar** (optional)
   - Only needed if you want to use packet-based CPS limiting
   - Download from: https://www.spigotmc.org/resources/protocollib.1997/
   - Version 3.6.5 is compatible with Minecraft 1.7.10
   - If you don't have this, the plugin will work with event-based mode only

## Step 2: Initialize Gradle Wrapper (First Time Only)

On Windows:
```batch
gradlew.bat wrapper
```

On Linux/Mac:
```bash
chmod +x gradlew
./gradlew wrapper
```

## Step 3: Build the Plugin

On Windows:
```batch
gradlew.bat build
```

On Linux/Mac:
```bash
./gradlew build
```

The compiled JAR will be in `build/libs/cps-limiter.jar`

## Step 4: Install on Server

1. Copy `build/libs/cps-limiter.jar` to your server's `plugins/` folder
2. If using packet-based mode, make sure ProtocolLib is installed on your server
3. Start your server
4. The plugin will create a `config.yml` file automatically

## Step 5: Configure

Edit `plugins/CpsLimiter/config.yml`:

```yaml
event-based:
  enabled: true  # Use event-based CPS limiting (recommended, works without ProtocolLib)

packet-based:
  enabled: false  # Use packet-based limiting (requires ProtocolLib, more accurate)

cps-limit: 15  # Maximum clicks per second

cps-window: 1000  # Time window in milliseconds (1000 = 1 second)

messages:
  cps-exceeded: "&cYou are clicking above 15 CPS"
  reload-success: "&aCPS Limiter reloaded successfully!"
  reload-error: "&cError reloading config!"
```

Then reload with: `/cpslimiter reload`

## Troubleshooting

- **Compilation errors**: Make sure `spigot-1.7.10-R0.1.jar` is in the `libs/` folder
- **ProtocolLib errors**: Packet-based mode requires ProtocolLib 3.6.5. If you don't have it, set `packet-based.enabled: false` in config
- **Plugin not loading**: Check server logs for errors. Make sure you're using Java 8 and Spigot 1.7.10

## Note on Packet-Based Mode

The packet-based CPS limiter uses reflection to work with ProtocolLib without requiring it as a compile-time dependency. Due to ProtocolLib's architecture, the implementation may need adjustment when you actually test it with ProtocolLib installed. The event-based mode is simpler and more reliable, and is recommended for most use cases.

