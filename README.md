![Tithe Farm Autopilot](banner.png)

# Tithe Farm Autopilot

A RuneLite plugin that walks you through the Tithe Farm minigame: which patch to plant, water or
harvest next, how long each plant has left, how many laps until your next reward, and a grade
after every lap.

Made by ToadFx.

<p>
  <a href="https://www.youtube.com/@toadfxx"><img alt="YouTube" src="https://img.shields.io/badge/YouTube-%40toadfxx-FF0000?logo=youtube&logoColor=white"></a>
  <a href="https://www.twitch.tv/toadfxx"><img alt="Twitch" src="https://img.shields.io/badge/Twitch-toadfxx-9146FF?logo=twitch&logoColor=white"></a>
  <a href="https://kick.com/toadfx"><img alt="Kick" src="https://img.shields.io/badge/Kick-toadfx-53FC18?logo=kick&logoColor=black"></a>
  <a href="https://www.tiktok.com/@toadfx"><img alt="TikTok" src="https://img.shields.io/badge/TikTok-%40toadfx-000000?logo=tiktok&logoColor=white"></a>
</p>

It never clicks or plays for you. It only shows information and reminders.

## Screenshots

![Tithe Farm Autopilot in action: next-step box, route numbers, session box and side panel](screenshots/overview.png)

| Plant | Water | Harvest |
|---|---|---|
| ![Next patch highlighted with route numbers on every patch](screenshots/plant-step.png) | ![Timer pies: yellow needs water, blue is watered](screenshots/water-timers.png) | ![Grown plants outlined green, harvest step](screenshots/harvest.png) |
| The next patch is highlighted and every patch on your route is numbered. | Timer pies on every plant: yellow needs water, blue is watered. | Grown plants turn green; combo styles replant right after. |

<p>
  <img src="screenshots/side-panel.png" alt="Side panel with play style, seed picker, points and rewards planner" width="234">
  &nbsp;&nbsp;
  <img src="screenshots/session-laps.png" alt="Session stats, last lap grade and recent laps" width="230">
</p>

The side panel: play style, seed picker, points, the rewards planner, session stats, lap grades and recent laps.

## Play styles

Every route is from the OSRS Wiki's Tithe Farm strategy tile markers.

| Style | Plants | What it is |
|---|---|---|
| **Chill** | 8-12 | Low effort on the basic route. Tithe Farm has no true AFK method, this is the closest. |
| **Steady** | 20 (or 16) | The wiki's basic method: plant + water, water, water, harvest, deposit, refill. |
| **Fertiliser** | 10 | Plant, water, then use Gricoller's fertiliser on each plant. Laps take under 2 minutes. |
| **Combo 20** | 20 | Harvest, replant and water each patch in one visit, round and round. ~107 points/hr. |
| **23x** | 23 | No tick tricks or precise clicking. 9 cans. |
| **24x** | 24 | The 25x4 route without the lone patch, practice for 25x4. 10 cans. |
| **25x easy** | 25 | No manual watering or tile markers; plants 18, 19, 22 and 23 from the side. 10+ cans. |
| **25x4** | 25 | Max XP and points: ~115k XP/hr and ~110 points/hr with Logavano. 10 cans. |
| **25x recursive** | 25 | Repeats every lap with no correction clicks. 10 cans. |
| **24x combo** | 24 | Combo on the centre three columns. Needs near-perfect play. |
| **Staggered** | 24 | Experimental: 6 groups of 4, each planted a stage apart, so it's steady and never-ending. No breaks. |

## Features

- **Next step box**: "Plant patch 4", "Water patch 11 · 0:23 left", "Harvest patch 1", "Deposit
  20 fruit", "Fill your watering cans". A dry plant with 12 seconds or less jumps to the top in red.
- **On the patches**: route numbers, colours by what each one needs (plant, water, watered,
  harvest, dead), a timer pie for every growing plant, and a highlight on the next patch.
- **Inventory highlights**: the fertiliser, seeds or a watering can light up when the step needs
  them.
- **Water maths**: counts doses in your cans plus Gricoller's can charges, and tells you to top up
  during a wait if you won't have enough for the lap. Refills during the last wait, since grown
  plants can't die.
- **Farmer's outfit reminder**: wear light gear while planting, swap to the outfit to harvest and
  deposit (where its XP boost counts).
- **Seed picker**: reads your Farming level and tells you which seed to take at the table
  (Golovanova 34, Bologano 54, Logavano 74), highlighting the table. It notices boosts ("plant
  before it wears off"), warns if a boost wore off before you finished planting, and says when a
  small boost would unlock the next seed.
- **Rewards planner**: every permanent reward from Farmer Gricoller (1,150 points in all) in the
  order you want them. Ticks off what you own automatically (bag, worn gear and bank), shows the
  running total, what you can buy now, and the points, laps and time left for each one at your
  pace. Move rewards up with ▲. The herb sack waits until you have 58 Herblore.
- **Points goal**: follow the planner (default), or pick a single reward. Shows the 75th-fruit
  bonus coming up in your sack.
- **Errand highlights**: the seed table, the sack or the nearest water barrel light up when the
  step sends you there.
- **Lap grades**: S to F from lap time and plants lost, with a tip. Session XP/hr, points/hr and
  recent laps in the side panel.
- **Alerts**: plant about to die (red screen flash + notification), all grown, goal reached.

Tip: turn off the core **Tithe Farm** plugin's timers if you don't want two pies on each plant.

## Notes

- Fertilised plants: the plugin sees you use the fertiliser on a plant and halves its timer. It also
  learns the shorter stage time if it missed the click.
- If you have Barehanded planting, tick "I have Barehanded planting" so it stops asking for a dibber.
- Numbers come from the OSRS Wiki (see NOTICE).

## License

BSD 2-Clause. See LICENSE.
