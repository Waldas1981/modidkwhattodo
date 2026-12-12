execute if score @s pwa_lane matches 1..2 run scoreboard players set @s pwa_tip 6
execute if score @s pwa_lane matches 3 run scoreboard players set @s pwa_tip 3
execute if score @s pwa_lane matches 4 run scoreboard players set @s pwa_tip 4
execute if score @s pwa_lane matches 5 run scoreboard players set @s pwa_tip 5
playsound minecraft:block.note_block.bass master @s ~ ~ ~ 0.6 0.8
function pvpwarmup:round/place
function pvpwarmup:ui/cue
