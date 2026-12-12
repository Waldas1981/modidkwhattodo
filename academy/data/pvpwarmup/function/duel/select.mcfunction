scoreboard players operation @s pwa_kit = @s pwa_duel
execute unless score @s pwa_map matches 1..3 run scoreboard players set @s pwa_map 1
execute unless score @s pwa_tier matches 1..3 run scoreboard players set @s pwa_tier 1
# Recreate the lobby triggers locked so an old chat link cannot change the tier mid-fight.
scoreboard players operation #map pwa_lane = @s pwa_map
scoreboard players operation #tier pwa_lane = @s pwa_tier
scoreboard players reset @s pwa_map
scoreboard players reset @s pwa_tier
scoreboard players reset @s pwa_duel
scoreboard players operation @s pwa_map = #map pwa_lane
scoreboard players operation @s pwa_tier = #tier pwa_lane
function pvpwarmup:duel/start
