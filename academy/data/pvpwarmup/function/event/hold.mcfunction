advancement revoke @s only pvpwarmup:hold
execute unless score @s pwa_pause matches 0 run return 0
execute unless score @s pwa_lane matches 2..3 unless score @s pwa_lane matches 6 run return 0
execute if score @s pwa_lane matches 2 run scoreboard players set @s pwa_tip 2
scoreboard players add @s pwa_hold 1
scoreboard players set @s pwa_motion 2
