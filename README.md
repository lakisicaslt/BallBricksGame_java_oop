# Ball Game 🏓

A Breakout-style brick breaker game built with Java AWT / Graphics2D. Features a dark space-themed background, gradient-rendered game objects, 3D beveled bricks, ball trail effects, score tracking, and a lives system.

This game was developed as part of a homework assignment for the OOP2 course at the School of Electrical Engineering, University of Belgrade.

## Project Structure

| Class | Description |
|---|---|
| `IgraLoptica` | Main `Frame` — creates the scene, player, 5 colorful rows of bricks, menu, and listeners |
| `Scena` | `Canvas` with double-buffering, game-loop thread, dark gradient background with stars, HUD (score + lives), and game-over / victory overlays |
| `Figura` | Abstract base class for all figures (position, color, rendering) |
| `AktFigura` | Abstract active figure with its own thread and `azuriraj()` (update) method |
| `Igrac` | Player-controlled paddle with gradient fill and rounded shape; angle-based ball deflection |
| `Loptica` | Ball with gradient fill, highlight spot, and trailing ghost effect; bounces off walls and deflects based on paddle hit position |
| `Cigla` | Brick with 3D beveled edges and gradient fill; supports multi-hit (top rows take 2 hits), darkens on damage, then falls with gravity acceleration |

## How to Run

```bash
cd src
javac igraLoptica/*.java -d ../bin
cd ../bin
java igraLoptica.IgraLoptica
```

## Controls

- **Left / Right arrow** — move the paddle
- **Mouse click** — launch a ball from the paddle's position
- **Menu → Nova igra (Ctrl+N)** — start a new game (full reset)
- **Menu → Zatvori (Ctrl+Z)** — close the application

## Game Mechanics

- **5 rows of colored bricks** — red, orange, yellow, green, cyan (top rows are worth more points and take 2 hits)
- **Ball trail** — fading green ghost trail follows the ball
- **Angle-based deflection** — ball bounce angle depends on where it hits the paddle (edges → steeper angle)
- **Lives system** — 3 lives (shown as ♥ hearts); lose one when the ball falls below the screen
- **Score system** — displayed on the HUD; top-row bricks = 50 pts, bottom = 10 pts
- **Speed ramp** — every 100 collisions the ball speed increases by 10%
- **Falling bricks** — destroyed bricks turn gray and fall with gravity acceleration before being removed
- **Win condition** — destroy all bricks to see the victory screen
- **Game Over** — lose all 3 lives; press Ctrl+N to restart

## Visual Features

- Dark space-themed gradient background with twinkling stars and subtle grid
- Neon-blue side borders and red death-zone indicator at the bottom
- Anti-aliased rendering via `Graphics2D`
- 3D beveled bricks with highlight/shadow edges and gradient fill
- Gradient rounded-rect paddle with highlight shine
- Ball with gradient shading, specular highlight, and alpha-blended trail
- Semi-transparent game-over and victory overlays with score display
