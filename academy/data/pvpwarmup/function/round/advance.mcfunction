execute unless score @s pwa_session matches 1 run return run function pvpwarmup:hub
execute if score @s pwa_lane matches 5 run return run function pvpwarmup:hub
scoreboard players add @s pwa_lane 1
function pvpwarmup:round/start
