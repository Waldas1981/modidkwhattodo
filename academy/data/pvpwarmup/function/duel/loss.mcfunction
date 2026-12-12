scoreboard players set @s pwa_result 2
scoreboard players add @s pwa_losses 1
scoreboard players set @s pwa_streak 0
title @s actionbar {text:"ROOK WINS   /   Try again",color:"red"}
function pvpwarmup:duel/finish
