# Stinky Mod

A hilarious Minecraft Fabric mod that adds a hygiene system to the game. Stay clean or face the consequences!

## Features

### Stink Meter
- Your stink level builds up over time when you're not in water
- A HUD bar shows your current stink level
- Get in water to wash off and reduce your stink

### Green Stink Particles
- As you get stinkier, green odor particles rise from your body
- The stinkier you are, the more intense the particles

### Annoying Flies
- When your stink reaches a certain level, flies start buzzing around your head
- More stink = more flies (up to 5)
- Custom fly buzzing sounds that alternate

### Mob Reactions
- When your stink exceeds 50%, villagers and passive mobs will flee from you
- They can smell you coming from a distance!

### Fart Ability
- When your stink reaches 60% or higher, press **K** to unleash a powerful fart
- Creates an explosive green cloud of particles
- Damages hostile mobs (4 damage)
- Applies slowness and nausea to nearby mobs
- Knocks back all mobs in range
- Two alternating fart sounds for variety

## Installation

1. Install [Fabric Loader](https://fabricmc.net/) for Minecraft 1.21.1
2. Install [Fabric API](https://modrinth.com/mod/fabric-api)
3. Download the latest `stinkymod-x.x.x.jar` from releases
4. Place it in your `.minecraft/mods` folder
5. Launch Minecraft!

## Controls

| Key | Action |
|-----|--------|
| K | Fart (requires 60%+ stink) |

## Building from Source

```bash
./gradlew build
```

The compiled JAR will be in `build/libs/`.

## Requirements

- Minecraft 1.21.1
- Fabric Loader 0.16.0+
- Fabric API

## License

MIT License - See [LICENSE](LICENSE) for details.

---

*Made by Orca*
