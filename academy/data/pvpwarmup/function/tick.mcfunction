# The seal is buried directly below the hub. The arena is shared by all five drills, never by players.
execute unless block 0 63 16 minecraft:lodestone run return 0
execute unless block 1 63 16 minecraft:chiseled_tuff_bricks run return 0
scoreboard players set #online pwa_lane 0
execute as @a[tag=!pwa_bot] run scoreboard players add #online pwa_lane 1
execute if score #online pwa_lane matches 1 as @a[tag=!pwa_bot] at @s run function pvpwarmup:player
