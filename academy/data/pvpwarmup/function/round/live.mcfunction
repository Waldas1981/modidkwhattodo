scoreboard players add @s pwa_clock 1
scoreboard players add @s pwa_split 1
execute if score @s pwa_motion matches 1.. run scoreboard players remove @s pwa_motion 1
execute if score @s pwa_motion matches 0 run scoreboard players set @s pwa_hold 0
execute if score @s pwa_lane matches 1 as @e[tag=pwa_dummy] at @s run function pvpwarmup:target/strafe
execute if score @s pwa_refresh matches 0 run function pvpwarmup:ui/cue
# A dropped item, walk-off or defeated dummy should never strand a learner.
execute unless entity @e[tag=pwa_dummy] run return run function pvpwarmup:round/reset
execute if score @s pwa_split matches 320.. run return run function pvpwarmup:round/reset
execute if score @s pwa_lane matches 3 if entity @s[z=-22,dz=6] run return run function pvpwarmup:round/reset
execute if score @s pwa_lane matches 4 if score @s pwa_split matches 20.. if entity @s[y=65,dy=0] run return run function pvpwarmup:round/reset
execute if score @s pwa_lane matches 5 if score @s pwa_wind matches 1.. run scoreboard players add @s pwa_flight 1
execute if score @s pwa_lane matches 5 if score @s pwa_flight matches 12.. if entity @s[y=65,dy=0] run return run function pvpwarmup:round/reset
