# Chess Project - Phase 2

## Overview

This is our Phase 2 chess project for CS 3354.

We created a graphical chess game using Java Swing.
The game displays an 8x8 chessboard with White and Black pieces.

Players can click a piece and then click a destination
square to move it.


## Features

- 8x8 chessboard with alternating colors
- White and Black pieces in their starting positions
- Mouse-click movement
- Capturing opponent pieces
- Winner popup when a King is captured
- New Game
- Save Game and Load Game
- Move history
- Captured-pieces display
- Undo last move
- Appearance settings for board color, piece style, and size

## Java Classes

ChessPiece.java:
Stores each piece's side and type.

MoveRecord.java:
Stores completed moves and captured pieces.

GameState.java:
Manages the board, player turns, captures, Undo,
Save, and Load.

ChessBoardPanel.java:
Displays the graphical chessboard using Swing buttons.

ChessWindow.java:
Handles the GUI, mouse input, menus, history panel,
settings, and winner popup.

ChessApp.java:
Starts the graphical chess game.

## Compile and Run

Open PowerShell in the Git repository root.

Compile:

javac -encoding UTF-8 -d phase2/out (Get-ChildItem phase2/src -Recurse -File -Filter *.java).FullName

Run:

java -cp phase2/out chessphase2.ChessApp

## Team Contributions

Member 1:
Chess model, game-state handling, and automated testing.

Member 2:
Swing interface, mouse controls, menus, and GUI testing.



## Phase 3 - Integrated GUI Chess

Phase 3 builds on our earlier chess project.

The existing Swing interface is now connected
to chess movement rules through GameState
and ChessRules.

### Features

- Java Swing graphical chessboard
- Normal movement rules for all six pieces
- Legal captures
- Alternating turns
- Check detection
- Prevention of moves leaving the King in check
- Checkmate detection and winner popup
- Move history and captured pieces
- Undo
- New Game, Save Game and Load Game
- Board appearance settings

### Project Structure

ChessApp.java:
Starts the application.

ChessWindow.java:
Controls the GUI, input and game menus.

ChessBoardPanel.java:
Displays the 8x8 board.

GameState.java:
Stores the current board, turns and history.

ChessRules.java:
Validates movements, check and checkmate.

ChessPiece.java:
Stores a piece's type and color.

MoveRecord.java:
Records moves and captures.

### Compilation

Open PowerShell in the Project folder.

Compile all Java source files:

javac -encoding UTF-8 -d phase2/out (Get-ChildItem phase2/src -Recurse -File -Filter *.java).FullName

Run automated tests:

javac -encoding UTF-8 -cp phase2/out -d phase2/out phase2/tests/GameStateTest.java

java -cp phase2/out GameStateTest

Launch the game:

java -cp phase2/out chessphase2.ChessApp

### Checkmate Demonstration

White: F2 to F3
Black: E7 to E5
White: G2 to G4
Black: D8 to H4

Result: Checkmate, Black wins.

### Known Limitations

Castling, pawn promotion,
stalemate and other draw conditions are
not implemented.

Older Phase 2 save files may contain
moves that the final game would reject.

The project supports two local players
on one computer. There is no online
multiplayer or computer opponent.