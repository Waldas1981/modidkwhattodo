# Shared clock: introduction, short between-rep reset or five-second results card.
scoreboard players remove @s pwa_pause 1
execute if score @s pwa_pause matches 1.. if score @s pwa_hits matches 0 if score @s pwa_refresh matches 0 run function pvpwarmup:ui/cue
execute if score @s pwa_pause matches 1.. run return 0
execute if score @s pwa_hits matches 3.. run return run function pvpwarmup:round/advance
function pvpwarmup:round/place
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.6 1.5
scoreboard players set @s pwa_refresh 9
