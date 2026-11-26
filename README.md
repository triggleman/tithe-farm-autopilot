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

## Play styles

All three follow the OSRS Wiki's basic route (zig-zag down the two east columns, down and back up
the south-east, then up the middle). Fewer plants means more slack between waterings.

| Style | Plants | Effort |
|---|---|---|
| **Chill** | 8-12 (you pick) | Low. Lots of time between waterings. Tithe Farm has no true AFK method, this is the closest. |
| **Steady** | 20, or 16 with the wiki's cutoff | Moderate. Plant + water every patch, water them twice more, harvest, deposit, refill. |
| **Fertiliser** | 10 | Gricoller's fertiliser doubles growth speed, so laps take under 2 minutes. |

## Features

- **Next step box**: "Plant patch 4", "Water patch 11 · 0:23 left", "Harvest patch 1", "Deposit
  20 fruit", "Fill your watering cans". A dry plant with 12 seconds or less jumps to the top in red.
- **On the patches**: route numbers, colours by what each one needs (plant, water, watered,
  harvest, dead), a timer pie for every growing plant, and a highlight on the next patch.
- **Water maths**: counts doses in your cans plus Gricoller's can charges, and tells you to top up
  during a wait if you won't have enough for the lap. Refills during the last wait, since grown
  plants can't die.
- **Farmer's outfit reminder**: wear light gear while planting, swap to the outfit to harvest and
  deposit (where its XP boost counts).
- **Points goal**: Gricoller's can, farmer's outfit, seed box, herb sack or every unlock, with
  points, fruit and laps left. Shows the 75th-fruit bonus coming up in your sack.
- **Lap grades**: S to F from lap time and plants lost, with a tip. Session XP/hr, points/hr and
  recent laps in the side panel.
- **Alerts**: plant about to die (red screen flash + notification), all grown, goal reached.

Tip: turn off the core **Tithe Farm** plugin's timers if you don't want two pies on each plant.

## Notes

- Fertilised plants: the plugin learns the shorter stage time after the first stage.
- If you have Barehanded planting, tick "I have Barehanded planting" so it stops asking for a dibber.
- Numbers come from the OSRS Wiki (see NOTICE).

## License

BSD 2-Clause. See LICENSE.
