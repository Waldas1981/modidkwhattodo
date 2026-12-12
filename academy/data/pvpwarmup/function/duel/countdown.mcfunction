scoreboard players add @s pwa_dbg2 1
scoreboard players remove @s pwa_pause 1
execute if score @s pwa_pause matches 60 run playsound minecraft:block.note_block.hat master @s ~ ~ ~ 0.7 1
execute if score @s pwa_pause matches 40 run playsound minecraft:block.note_block.hat master @s ~ ~ ~ 0.7 1.2
execute if score @s pwa_pause matches 20 run playsound minecraft:block.note_block.hat master @s ~ ~ ~ 0.7 1.4
execute if score @s pwa_refresh matches 0 run title @s actionbar {text:"Get ready   /   Rival appears on the chime",color:"yellow"}
execute if score @s pwa_pause matches 0 run function pvpwarmup:duel/begin
