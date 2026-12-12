advancement revoke @s only pvpwarmup:hold
execute unless entity @s[scores={pwa_lane=2..3,pwa_pause=0}] run return 0
execute if score @s pwa_lane matches 2 run scoreboard players set @s pwa_tip 2
scoreboard players add @s pwa_hold 1
scoreboard players set @s pwa_motion 2
