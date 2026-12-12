function pvpwarmup:target/clear
function pvpwarmup:duel/clean
difficulty normal
# Rebuild from immutable templates. A crystal or a placed block cannot ruin the next match.
execute if score @s pwa_map matches 1 run clone -13 38 -2 13 60 24 -13 -36 -2 replace
execute if score @s pwa_map matches 2 run clone -13 14 -2 13 36 24 -13 -36 -2 replace
execute if score @s pwa_map matches 3 run clone -13 -10 -2 13 12 24 -13 -36 -2 replace
scoreboard players set @s pwa_lane 6
scoreboard players set @s pwa_session 0
scoreboard players set @s pwa_again 0
scoreboard players set @s pwa_exit 0
scoreboard players enable @s pwa_again
scoreboard players enable @s pwa_exit
scoreboard players set @s pwa_pause 80
scoreboard players set @s pwa_clock 0
scoreboard players set @s pwa_result 0
scoreboard players set @s pwa_refresh 0
scoreboard players set @s pwa_npc 0
scoreboard players set @s pwa_spawn 0
scoreboard players set @s pwa_rush 0
scoreboard players set @s pwa_deaths 0
scoreboard players set @s pwa_dealt 0
scoreboard players set @s pwa_taken 0
scoreboard players set @s pwa_blocked 0
scoreboard players set @s pwa_crystals 0
scoreboard players set @s pwa_shots 0
scoreboard players set @s pwa_wind 0
scoreboard players set @s pwa_hold 0
scoreboard players set @s pwa_motion 0
scoreboard players add @s pwa_wins 0
scoreboard players add @s pwa_losses 0
tp @s 0.5 -34 19.5 180 4
function pvpwarmup:duel/equip
execute if score @s pwa_kit matches 8 run scoreboard players set @s pwa_pause -1
tellraw @s [{text:"RIVAL   ",color:"aqua"},{text:"90 seconds. Defeat the NPC.  "},{text:"[Rematch] ",color:"green",click_event:{action:"run_command",command:"/trigger pwa_again"}},{text:"[Leave]",color:"yellow",click_event:{action:"run_command",command:"/trigger pwa_exit"}}]
