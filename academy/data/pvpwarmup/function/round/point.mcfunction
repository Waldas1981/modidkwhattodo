# Reward functions can occur more than once per tick. Consume just one clean hit per rep.
execute unless score #online pwa_lane matches 1 run return 0
execute unless entity @s[scores={pwa_lane=1..5,pwa_pause=0,pwa_hits=0..2}] run return 0
scoreboard players set @s pwa_pause 14
scoreboard players operation @s pwa_slowest > @s pwa_lap
execute if score @s pwa_tip matches 1.. run scoreboard players operation @s pwa_review = @s pwa_tip
scoreboard players set @s pwa_tip 0
scoreboard players add @s pwa_hits 1
execute at @e[tag=pwa_dummy] run particle minecraft:happy_villager ~ ~1.8 ~ 0.3 0.3 0.3 0.05 12
playsound minecraft:entity.experience_orb.pickup master @s ~ ~ ~ 0.7 1.4
title @s actionbar [{text:"CLEAN   ",color:"green",bold:true},{score:{name:"@s",objective:"pwa_hits"},color:"white"},{text:" / 3"}]
execute if score @s pwa_hits matches 3 run return run function pvpwarmup:round/finish
# Tempo is continuous: preserve the moving target and let the real attack cooldown run.
execute if score @s pwa_lane matches 1 run scoreboard players set @s pwa_pause 1
execute if score @s pwa_lane matches 2 run scoreboard players set @s pwa_pause 6
