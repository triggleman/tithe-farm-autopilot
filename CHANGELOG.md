# Changelog

## 1.2.1 (Nov 27, 2026)
- Startup work (saved laps, planner, route) now runs on the client thread, and turning the plugin
  on inside the farm picks up the patches, sack, seed table and barrels already there.
- Shutdown clears all game state on the client thread and drops the panel and sidebar button.
- Side panel buttons (reset session, planner tick boxes, move up, reset order) hand their work to
  the client thread instead of changing state from Swing.
- "Show channel buttons" moved to its own Side panel section (same setting, nothing to redo).

## 1.2.0 (Nov 26, 2026)
- All the wiki's advanced methods: Combo 20, 23x, 24x, 25x easy, 25x4, 25x recursive, 24x combo and
  Staggered (experimental).
- Fertiliser style fixed: it now tells you to use the fertiliser on each plant after watering it,
  highlights the fertiliser, and halves that plant's timer.
- Inventory highlights for fertiliser, seeds and watering cans.
- Combo and Staggered count a lap every N harvests and remind you to refill and deposit.

## 1.1.0 (Nov 26, 2026)
- Seed picker: takes the best seed for your (boosted) Farming level, warns when a boost wore off,
  suggests better seeds next visit.
- Rewards planner in the side panel: order, auto-detected owned rewards, running totals, laps and
  time left. The points goal follows the planner by default.
- Highlights the seed table, sack and nearest barrel for errand steps.

## 1.0.0 (Nov 26, 2026)
- First release: Chill (8-12 plants), Steady (basic 20 or 16) and Fertiliser (10) styles on the
  wiki's basic route; next-step box; route numbers, state colours, timers and next-patch highlight;
  red flash, notification and step jump when a plant is about to die; points goal with laps left;
  session XP/hr and points/hr; lap grades (S-F) with tips and lap history.
