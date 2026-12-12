function pvpwarmup:target/clear
scoreboard players set @s pwa_lane 0
scoreboard players set @s pwa_session 0
scoreboard players set @s pwa_total 0
scoreboard players set @s pwa_pause 0
scoreboard players set @s pwa_hits 0
scoreboard players set @s pwa_exit 0
scoreboard players set @s pwa_again 0
scoreboard players set @s pwa_refresh 0
scoreboard players set @s pwa_back 0
gamemode adventure @s
spawnpoint @s 0 65 21 180 0
tp @s 0.5 65 21.5 180 6
item replace entity @s hotbar.0 with minecraft:air
item replace entity @s hotbar.1 with minecraft:air
execute unless entity @e[type=minecraft:text_display,tag=pwa_board] run function pvpwarmup:ui/boards
tellraw @s [{text:"ACADEMY  ",bold:true,color:"aqua"},{text:"Walk onto a coloured pad. Hold Sneak for 1.5s to return.",color:"white"}]
tellraw @s [{text:"1 Tempo   ",color:"green"},{text:"2 Jab   ",color:"aqua"},{text:"3 Charge   ",color:"gold"},{text:"4 Drop   ",color:"light_purple"},{text:"5 Wind   ",color:"red"},{text:"6 Circuit",color:"yellow"}]
