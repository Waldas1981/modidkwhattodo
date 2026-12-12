scoreboard players set @s pwa_pause 100
scoreboard players operation @s pwa_total += @s pwa_clock
scoreboard players operation @s pwa_best = @s pwa_clock
execute if score @s pwa_lane matches 1 if score @s pwa_pb1 matches 1.. run scoreboard players operation @s pwa_best < @s pwa_pb1
execute if score @s pwa_lane matches 2 if score @s pwa_pb2 matches 1.. run scoreboard players operation @s pwa_best < @s pwa_pb2
execute if score @s pwa_lane matches 3 if score @s pwa_pb3 matches 1.. run scoreboard players operation @s pwa_best < @s pwa_pb3
execute if score @s pwa_lane matches 4 if score @s pwa_pb4 matches 1.. run scoreboard players operation @s pwa_best < @s pwa_pb4
execute if score @s pwa_lane matches 5 if score @s pwa_pb5 matches 1.. run scoreboard players operation @s pwa_best < @s pwa_pb5
execute if score @s pwa_lane matches 1 run scoreboard players operation @s pwa_pb1 = @s pwa_best
execute if score @s pwa_lane matches 2 run scoreboard players operation @s pwa_pb2 = @s pwa_best
execute if score @s pwa_lane matches 3 run scoreboard players operation @s pwa_pb3 = @s pwa_best
execute if score @s pwa_lane matches 4 run scoreboard players operation @s pwa_pb4 = @s pwa_best
execute if score @s pwa_lane matches 5 run scoreboard players operation @s pwa_pb5 = @s pwa_best
scoreboard players operation @s pwa_secs = @s pwa_best
function pvpwarmup:ui/pb
scoreboard players operation @s pwa_secs = @s pwa_clock
function pvpwarmup:ui/time
tellraw @s [{text:"SET ",color:"aqua"},{score:{name:"@s",objective:"pwa_lane"}},{text:"   /   3 clean   /   "},{score:{name:"@s",objective:"pwa_secs"}},{text:"."},{score:{name:"@s",objective:"pwa_tenth"}},{text:" s   /   Best: "},{score:{name:"@s",objective:"pwa_pbsec"}},{text:"."},{score:{name:"@s",objective:"pwa_pbtenth"}},{text:" s",color:"gray"}]
title @s actionbar [{text:"3 / 3   /   ",color:"green"},{score:{name:"@s",objective:"pwa_secs"}},{text:"."},{score:{name:"@s",objective:"pwa_tenth"}},{text:" s"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 0.5 1.2
execute if score @s pwa_session matches 1 if score @s pwa_lane matches 5 run function pvpwarmup:round/record
