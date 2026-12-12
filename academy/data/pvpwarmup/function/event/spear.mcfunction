advancement revoke @s only pvpwarmup:spear
execute unless entity @s[scores={pwa_lane=2..3,pwa_pause=0}] run return 0
# A jab needs a live hit from the range band, not a held-use collision.
execute if score @s pwa_lane matches 2 if score @s pwa_hold matches 0 if block ~ ~-1 ~ light_blue_concrete run return run function pvpwarmup:round/point
execute if score @s pwa_lane matches 2 run return run scoreboard players set @s pwa_tip 2
# Charge must have passed wind-up and the player must actually have sprinted.
execute if score @s pwa_hold matches 11.. if score @s pwa_sprint matches 200.. run return run function pvpwarmup:round/point
scoreboard players set @s pwa_tip 3
