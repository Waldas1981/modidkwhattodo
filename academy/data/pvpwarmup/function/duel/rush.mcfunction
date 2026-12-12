scoreboard players set @s pwa_rush 1
effect give @e[tag=pwa_rival] minecraft:speed 6 0 true
playsound minecraft:block.note_block.bass master @s ~ ~ ~ 0.7 0.7
tellraw @s {text:"Rook is quicker for 6 seconds!",color:"gold"}
