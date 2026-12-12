scoreboard players enable @s pwa_map
scoreboard players enable @s pwa_tier
scoreboard players enable @s pwa_duel
execute if entity @s[y=65,dy=1] run function pvpwarmup:duel/pads
execute if score @s pwa_duel matches 1..8 run return run function pvpwarmup:duel/select
execute if score @s pwa_refresh matches 0 run title @s actionbar [{text:"Sides: duels   /   ",color:"white"},{text:"Ahead: drills + circuit",color:"yellow"}]
execute unless entity @s[x=-17,y=65,z=4,dx=34,dy=1,dz=2] run return 0
execute if block ~ ~-1 ~ lime_concrete run scoreboard players set @s pwa_lane 1
execute if block ~ ~-1 ~ light_blue_concrete run scoreboard players set @s pwa_lane 2
execute if block ~ ~-1 ~ orange_concrete run scoreboard players set @s pwa_lane 3
execute if block ~ ~-1 ~ purple_concrete run scoreboard players set @s pwa_lane 4
execute if block ~ ~-1 ~ pink_concrete run scoreboard players set @s pwa_lane 5
execute if block ~ ~-1 ~ yellow_concrete run scoreboard players set @s pwa_session 1
execute if score @s pwa_session matches 1 run scoreboard players set @s pwa_lane 1
execute if score @s pwa_lane matches 1..5 run function pvpwarmup:round/start
