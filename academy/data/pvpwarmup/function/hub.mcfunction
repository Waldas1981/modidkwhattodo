function pvpwarmup:target/clear
execute if score @s pwa_lane matches 6 run function pvpwarmup:duel/clean
scoreboard players set @s pwa_duel 0
scoreboard players set @s pwa_result 0
execute unless score @s pwa_map matches 1..3 run scoreboard players set @s pwa_map 1
execute unless score @s pwa_tier matches 1..3 run scoreboard players set @s pwa_tier 1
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
tellraw @s [{text:"MASTERY  ",bold:true,color:"aqua"},{text:"Side pads: NPC duels. Front gates: drills. Pick your settings below.",color:"white"}]
function pvpwarmup:ui/choices
