execute if score @s pwa_refresh matches 0 run title @s actionbar [{text:"Arrange kit: ",color:"yellow"},{keybind:"key.inventory",color:"aqua"},{text:"   /   Step off gold to start"}]
execute unless block ~ ~-1 ~ minecraft:gold_block run scoreboard players set @s pwa_pause 80
