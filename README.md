# CSCI 301 Maze Game

## Introduction
This is a maze game app created using Java and Android Studio. It features 3 methods of random maze generation (DFS, Prim and Brouvka), a ghost bride themed UI, and an option to choose between manual/autoplay mode. 

## Player Options
On the title screen you can choose the "skill level" (this determines the size of the maze), the maze generation method, and whether or not you want the maze to have rooms. To start the game with the maze customizations you have chosen, select the "Explore" button. If you would like to revisit the last maze you played, select the "Revisit" button. Clicking the Explore/Revisit button will take you to the generating screen. While you wait for the maze to generate, you can choose to navigate the maze (manual mode) or select a driver, wallflower or wizard (autoplay mode), to complete the maze for you. If you select one of the two autoplay options, you must also make a selection for the state of the robot/driver sensors. A robot/driver is equipped with 4 sensors, one in each of the cardinal directions, that allows it to sense how far it can move in the corresponing direction before hitting a wall.

<div style="display: flex; justify-content: center; gap: 20px;">
  <figure>
    <img src="images/title_screen.png" alt="Title Screen" height="500"/>
    <figcaption>Title Screen</figcaption>
  </figure>
  <figure>
    <img src="images/generating_screen.png" alt="Generating Screen" height="500"/>
    <figcaption>Generating Screen</figcaption>
  </figure>
</div>

## Manual Mode
Map Options (if you are struggling to solve the maze):
* Show Walls: shows the surrounding walls relative to your position
* Show Full Map: shows the entire maze
* Show Solution: shows the solution (yellow line) - show walls and show full map must be toggled on for this option
* Zoom In/ Zoom Out

Movement:
* Left/Right: used to rotate left or right
* Forward: move forward by 1
* Jump: move forward by 1, regardless of any walls

<figure>
    <img src="images/manual.png" alt="Manual Mode" height="500"/>
    <figcaption>Play Mode: Manual</figcaption>
</figure>

## Auto-Play Mode

Animation Options:
* Play/Pause
* Animation Speed

Robot/Driver State:
* Energy Level: The driver/robot has limited battery power. Distance sensing, moving, rotating, and jumping all take up energy. If the robot is unable to find the exit before it runs out of battery, then you lose.
* Sensor State: This tells you which sensors on the robot are currently working

<figure>
    <img src="images/autoplay.png" alt="Autoplay Mode" height="500"/>
    <figcaption>Play Mode: Automatic</figcaption>
</figure>

## Other Notes
The JUnit tests for the random maze generation and autoplay functionality can be found at the following: [https://github.com/rachelzheng03/csci-301-maze-logic](https://github.com/rachelzheng03/csci-301-maze-logic).