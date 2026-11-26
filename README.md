# Tuna Town

Tuna Town is a Java 17 / FXGL incremental fishing game. Fish from the dock, sell your haul for Tuna Coins and Scrap, improve your gear, and prestige for permanent Golden Tuna Tokens.

## Run it

From the project root on Windows, use the Maven Wrapper:

```powershell
.\mvnw.cmd compile exec:java
```

The project requires a JDK 17 installation. Maven downloads the declared FXGL dependency the first time it runs.

## Controls

- Hold the left mouse button over the ocean for a 2.5x Turbo Winch.
- Release the button while the green `RELEASE!` ring is visible to Power Yank: faster reeling, a stronger catch, and more Frenzy charge.
- Use the Rod & Boat, Tuna Market, and Town & Prestige tabs on the right to buy upgrades.

The game automatically drops, catches, reels, and sells fish. Tuna Frenzy gives 3x payouts for 15 seconds after its gauge fills; Crab Pots earn passive coins every three seconds; prestige resets a run for Golden Tuna Tokens.

## Verify the build

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
```
