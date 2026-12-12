scoreboard players set @s pwa_result 1
scoreboard players set @s pwa_npc 0
scoreboard players add @s pwa_wins 1
scoreboard players add @s pwa_streak 1
scoreboard players operation @s pwa_high > @s pwa_streak
execute if score @s pwa_kit matches 1 run scoreboard players operation @s pwa_rank1 > @s pwa_tier
execute if score @s pwa_kit matches 2 run scoreboard players operation @s pwa_rank2 > @s pwa_tier
execute if score @s pwa_kit matches 3 run scoreboard players operation @s pwa_rank3 > @s pwa_tier
execute if score @s pwa_kit matches 4 run scoreboard players operation @s pwa_rank4 > @s pwa_tier
execute if score @s pwa_kit matches 5 run scoreboard players operation @s pwa_rank5 > @s pwa_tier
execute if score @s pwa_kit matches 6 run scoreboard players operation @s pwa_rank6 > @s pwa_tier
execute if score @s pwa_kit matches 7 run scoreboard players operation @s pwa_rank7 > @s pwa_tier
execute if score @s pwa_kit matches 8 run scoreboard players operation @s pwa_rank8 > @s pwa_tier
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 0.7 1.4
title @s actionbar {text:"VICTORY   /   Rook defeated",color:"green",bold:true}
function pvpwarmup:duel/finish
