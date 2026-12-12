tp @s 0.5 -34 19.5 180 4
execute if score @s pwa_kit matches 4 run gamemode survival @s
execute if score @s pwa_kit matches 8 run gamemode survival @s
execute if score @s pwa_kit matches 6 positioned 0.5 -34 7.5 summon minecraft:skeleton run function pvpwarmup:duel/rival
execute if score @s pwa_kit matches 5 positioned 0.5 -34 7.5 summon minecraft:vindicator run function pvpwarmup:duel/rival
execute unless score @s pwa_kit matches 5..6 positioned 0.5 -34 7.5 summon minecraft:husk run function pvpwarmup:duel/rival
execute unless entity @e[tag=pwa_rival] run return run function pvpwarmup:hub
playsound minecraft:block.note_block.pling master @s ~ ~ ~ 0.8 1.6
title @s actionbar {text:"DUEL   /   GO!",bold:true,color:"green"}
