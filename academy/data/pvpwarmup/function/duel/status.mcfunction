scoreboard players operation @s pwa_secs = @s pwa_clock
scoreboard players operation @s pwa_secs /= #tps pwa_secs
title @s actionbar [{text:"ROOK   ",color:"red"},{score:{name:"@s",objective:"pwa_npc"},color:"white"},{text:" HP    /    "},{score:{name:"@s",objective:"pwa_secs"},color:"aqua"},{text:" / 90 s"}]
