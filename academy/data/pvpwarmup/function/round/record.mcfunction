execute unless score @s pwa_record matches 1.. run scoreboard players operation @s pwa_record = @s pwa_total
scoreboard players operation @s pwa_record < @s pwa_total
scoreboard players operation @s pwa_secs = @s pwa_record
function pvpwarmup:ui/pb
scoreboard players operation @s pwa_secs = @s pwa_total
function pvpwarmup:ui/time
tellraw @s [{text:"CIRCUIT   /   15 CLEAN   /   ",color:"yellow",bold:true},{score:{name:"@s",objective:"pwa_secs"}},{text:"."},{score:{name:"@s",objective:"pwa_tenth"}},{text:" s   /   Best: "},{score:{name:"@s",objective:"pwa_pbsec"}},{text:"."},{score:{name:"@s",objective:"pwa_pbtenth"}},{text:" s",color:"gray"}]
title @s actionbar {text:"CIRCUIT COMPLETE   /   15 CLEAN",color:"yellow",bold:true}
