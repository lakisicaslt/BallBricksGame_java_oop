# Ball Game 🏓

A Breakout-style game built with Java AWT. The player controls a paddle at the bottom of the screen and launches a ball to destroy bricks.

This game was developed as part of a homework assignment for the OOP2 course at the School of Electrical Engineering, University of Belgrade.

## Project Structure

| Class | Description |
|---|---|
| `IgraLoptica` | Main `Frame` — creates the scene, player, bricks, menu, and listeners |
| `Scena` | `Canvas` with double-buffering and a game-loop thread that updates balls |
| `Figura` | Abstract base class for all figures (position, color, rendering) |
| `AktFigura` | Abstract active figure with its own thread and `azuriraj()` (update) method |
| `Igrac` | Player-controlled paddle that moves left/right and launches balls |
| `Loptica` | Active figure that bounces off walls, the player, and bricks |
| `Cigla` | Brick that changes color and falls down after being hit |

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
- **Menu → Nova igra (Ctrl+N)** — start a new game
- **Menu → Zatvori (Ctrl+Z)** — close the application

## Game Mechanics

- The ball bounces off walls and the top edge of the screen
- When it hits a brick, the brick turns gray and starts falling
- Once a brick falls below the screen, it is removed
- Every collision increments a counter; every 100 collisions the ball speed increases by 10%
- If the ball falls below the bottom edge, it is removed from the game
