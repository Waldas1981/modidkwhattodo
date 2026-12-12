scoreboard players add @s pwa_dbg1 1
execute if score @s pwa_again matches 1.. run return run function pvpwarmup:duel/start
execute if score @s pwa_result matches 1.. run return run function pvpwarmup:duel/review
execute if score @s pwa_deaths matches 1.. run return run function pvpwarmup:duel/loss
execute unless entity @s[x=-13,y=-36,z=-2,dx=26,dy=22,dz=26] run return run function pvpwarmup:hub
execute if score @s pwa_pause matches -1 run return run function pvpwarmup:duel/custom
execute if score @s pwa_pause matches 1.. run return run function pvpwarmup:duel/countdown
scoreboard players add @s pwa_clock 1
execute if score @s pwa_motion matches 1.. run scoreboard players remove @s pwa_motion 1
execute if score @s pwa_motion matches 0 run scoreboard players set @s pwa_hold 0
execute if entity @e[type=minecraft:end_crystal,x=-13,y=-36,z=-2,dx=26,dy=22,dz=26] run scoreboard players set @s pwa_crystals 1
execute if score @s pwa_crystals matches 1 unless entity @e[type=minecraft:end_crystal,x=-13,y=-36,z=-2,dx=26,dy=22,dz=26] run scoreboard players set @s pwa_crystals 2
execute unless entity @e[tag=pwa_rival] unless score @s pwa_spawn matches 2 run return 0
execute unless entity @e[tag=pwa_rival] run return run function pvpwarmup:duel/win
execute if score @s pwa_clock matches 1800.. run return run function pvpwarmup:duel/draw
execute store result score @s pwa_npc run data get entity @e[tag=pwa_rival,limit=1] Health 1
execute if score @s pwa_tier matches 2.. if score @s pwa_npc matches 1..10 if score @s pwa_rush matches 0 run function pvpwarmup:duel/rush
execute if score @s pwa_refresh matches 0 run function pvpwarmup:duel/status
