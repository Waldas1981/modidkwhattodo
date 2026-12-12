scoreboard players operation @s pwa_kit = @s pwa_duel
scoreboard players set @s pwa_duel 0
execute unless score @s pwa_map matches 1..3 run scoreboard players set @s pwa_map 1
execute unless score @s pwa_tier matches 1..3 run scoreboard players set @s pwa_tier 1
function pvpwarmup:duel/start
