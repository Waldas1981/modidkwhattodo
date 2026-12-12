# Reset the attempt, never the running set time. The target changes sides on later reps.
scoreboard players set @s pwa_split 0
scoreboard players set @s pwa_motion 0
scoreboard players set @s pwa_hold 0
scoreboard players set @s pwa_sprint 0
scoreboard players set @s pwa_wind 0
scoreboard players set @s pwa_flight 0
function pvpwarmup:target/clear
kill @e[type=minecraft:item,x=-26,y=62,z=-23,dx=52,dy=22,dz=49]
effect give @s minecraft:saturation 1 5 true
item replace entity @s hotbar.1 with minecraft:air
execute if score @s pwa_lane matches 1 run item replace entity @s hotbar.0 with minecraft:iron_sword
execute if score @s pwa_lane matches 2..3 run item replace entity @s hotbar.0 with minecraft:iron_spear
execute if score @s pwa_lane matches 4 run item replace entity @s hotbar.0 with minecraft:mace
execute if score @s pwa_lane matches 5 run item replace entity @s hotbar.0 with minecraft:wind_charge 16
execute if score @s pwa_lane matches 5 run item replace entity @s hotbar.1 with minecraft:mace
execute if score @s pwa_lane matches 1 run tp @s -19.5 65 -7.8 180 8
execute if score @s pwa_lane matches 2 run tp @s -9.5 65 -7.0 180 7
execute if score @s pwa_lane matches 3 run tp @s 0.5 65 -2.5 180 3
execute if score @s pwa_lane matches 4 run tp @s 10.5 70 -6.5 180 52
execute if score @s pwa_lane matches 5 run tp @s 20.5 65 -7.8 180 82
execute if score @s pwa_lane matches 1 positioned -19.5 65 -10.5 summon minecraft:mannequin run function pvpwarmup:target/setup
execute if score @s pwa_lane matches 2 positioned -9.5 65 -10.5 summon minecraft:mannequin run function pvpwarmup:target/setup
execute if score @s pwa_lane matches 3 positioned 0.5 65 -14.5 summon minecraft:mannequin run function pvpwarmup:target/setup
execute if score @s pwa_lane matches 4 positioned 10.5 65 -10.5 summon minecraft:mannequin run function pvpwarmup:target/setup
execute if score @s pwa_lane matches 5 positioned 20.5 65 -10.5 summon minecraft:mannequin run function pvpwarmup:target/setup
execute if score @s pwa_lane matches 2..5 if score @s pwa_hits matches 1 as @e[tag=pwa_dummy] at @s run tp @s ~-1.5 ~ ~
execute if score @s pwa_lane matches 2..5 if score @s pwa_hits matches 2 as @e[tag=pwa_dummy] at @s run tp @s ~1.5 ~ ~
