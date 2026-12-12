# Triangular path starting at the centre, reversing every 40 ticks. Faster each rep.
execute if score @s pwa_motion matches 80.. run scoreboard players set @s pwa_motion 0
execute unless score @s pwa_motion matches 20..59 if entity @a[scores={pwa_hits=0}] run tp @s ~0.075 65 -10.5
execute unless score @s pwa_motion matches 20..59 if entity @a[scores={pwa_hits=1}] run tp @s ~0.105 65 -10.5
execute unless score @s pwa_motion matches 20..59 if entity @a[scores={pwa_hits=2}] run tp @s ~0.135 65 -10.5
execute if score @s pwa_motion matches 20..59 if entity @a[scores={pwa_hits=0}] run tp @s ~-0.075 65 -10.5
execute if score @s pwa_motion matches 20..59 if entity @a[scores={pwa_hits=1}] run tp @s ~-0.105 65 -10.5
execute if score @s pwa_motion matches 20..59 if entity @a[scores={pwa_hits=2}] run tp @s ~-0.135 65 -10.5
scoreboard players add @s pwa_motion 1
