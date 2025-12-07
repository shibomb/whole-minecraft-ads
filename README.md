# Adsmanager

PaperMC Advertisement Plugin (formerly WholeAdServer).
Delivers messages and ads to players via Chat, Title, Action Bar, and Boss Bar.

## Features
- **Multi-format**: Supports Chat, Title, Action Bar, and Boss Bar.
- **Flexible Triggers**: Display on Login, when entering a Bed, or via regular scheduled intervals.
- **Rich Text Support**: Full support for [MiniMessage](https://docs.advntr.dev/minimessage/format.html) (gradients, events, etc.).

## Installation
1. Place `target/Adsmanager-x.x.x.jar` into your server's `plugins` folder.
2. Restart the server.

## Configuration (config.yml)

### Content Examples
This plugin supports the **MiniMessage** format.

#### Basic Colors and Decorations
```yaml
content: "<red>This is red text</red>"
content: "<blue>Blue</blue> and <green>Green</green>"
content: "<bold>Bold</bold> and <italic>Italic</italic>"
```

#### Gradients
```yaml
content: "<gradient:red:blue>Gradient from red to blue</gradient>"
content: "<gradient:#ff0000:#00ff00:#0000ff>RGB Gradient</gradient>"
```

#### Rainbow
```yaml
content: "<rainbow>Gaming Text</rainbow>"
```

#### Events / Links
**Recommended:** Use MiniMessage to create clickable links.
```yaml
# Click to join Discord
content: "<click:open_url:'https://discord.gg/example'><hover:show_text:'Click to join'>Click here to join Discord!</hover></click>"
```

### Full Configuration Example
```yaml
# If multiple ads match the trigger, one will be selected randomly.
triggers:
  login: true      # Show on login
  bed_enter: true  # Show when entering bed
  interval: 300    # Interval in seconds (0 to disable)

ads:
  - id: "welcome_sub"
    triggers: ["LOGIN_SUB"] # Shows at the same time as LOGIN
    type: "CHAT"
    content: "Don't forget to read rules!"

  - id: "welcome"
    triggers: ["LOGIN", "WORLD_CHANGE"]  # Optional: Limit when this ad shows (ALL, LOGIN, BED_ENTER, INTERVAL, WORLD_CHANGE, DEATH)
    type: "TITLE"
    content: "<gradient:gold:yellow>Welcome!</gradient>"
    subtitle: "Enjoy your stay"
    duration: 5

  - id: "discord"
    type: "CHAT"
    content: "<blue>[Info]</blue> <white>Join Discord: <underlined><click:open_url:'https://discord.gg/xxx'>https://discord.gg/xxx</click></underlined>"

  - id: "sale"
    type: "BOSSBAR"
    content: "<red><bold>SALE NOW!</bold></red>"
    duration: 10
    color: "RED"
    style: "SOLID"
```

## Development
### Build
```bash
mvn clean package
```
