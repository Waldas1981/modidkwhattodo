advancement revoke @s only pvpwarmup:ground
execute if entity @s[scores={pwa_lane=4,pwa_pause=0}] run scoreboard players set @s pwa_tip 4
execute if entity @s[scores={pwa_lane=5,pwa_pause=0}] run scoreboard players set @s pwa_tip 5
