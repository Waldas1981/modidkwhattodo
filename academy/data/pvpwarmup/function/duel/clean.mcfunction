# Only called in the sealed Academy. Remove the previous opponent and arena projectiles.
kill @e[tag=pwa_rival]
kill @e[type=minecraft:arrow,x=-13,y=-36,z=-2,dx=26,dy=22,dz=26]
kill @e[type=minecraft:end_crystal,x=-13,y=-36,z=-2,dx=26,dy=22,dz=26]
kill @e[type=minecraft:trident,x=-13,y=-36,z=-2,dx=26,dy=22,dz=26]
kill @e[type=minecraft:wind_charge,x=-13,y=-36,z=-2,dx=26,dy=22,dz=26]
kill @e[type=minecraft:splash_potion,x=-13,y=-36,z=-2,dx=26,dy=22,dz=26]
kill @e[type=minecraft:item,x=-13,y=-36,z=-2,dx=26,dy=22,dz=26]
clear @s
effect clear @s
effect give @s minecraft:instant_health 1 5 true
effect give @s minecraft:saturation 1 5 true
gamemode adventure @s
