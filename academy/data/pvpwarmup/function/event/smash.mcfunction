advancement revoke @s only pvpwarmup:smash
execute if score @s pwa_lane matches 4 run function pvpwarmup:round/point
execute if score @s pwa_lane matches 5 if score @s pwa_wind matches 1.. run function pvpwarmup:round/point
