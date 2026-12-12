execute unless score @s pwa_lane matches 0..6 run return run function pvpwarmup:hub
execute if score @s pwa_exit matches 1.. run return run function pvpwarmup:hub
scoreboard players add @s pwa_refresh 1
execute if score @s pwa_refresh matches 10.. run scoreboard players set @s pwa_refresh 0
execute if score @s pwa_duel matches 1..8 run return run function pvpwarmup:duel/select
execute if score @s pwa_lane matches 6 run return run function pvpwarmup:duel/tick
execute unless entity @s[x=-26,y=63,z=-23,dx=52,dy=36,dz=49] run return run function pvpwarmup:hub
execute if score @s pwa_lane matches 0 run return run function pvpwarmup:lobby
execute if score @s pwa_sneak matches 1.. run scoreboard players add @s pwa_back 1
execute unless score @s pwa_sneak matches 1.. run scoreboard players set @s pwa_back 0
scoreboard players set @s pwa_sneak 0
execute if score @s pwa_back matches 30.. run return run function pvpwarmup:hub
execute if score @s pwa_again matches 1.. run return run function pvpwarmup:round/retry
execute if score @s pwa_pause matches 1.. run return run function pvpwarmup:round/wait
function pvpwarmup:round/live
