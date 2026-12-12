# Vanilla hostile AI handles all movement, pathfinding, cooldowns and attacks.
tag @s add pwa_rival
data merge entity @s {CustomName:{text:"Rook",color:"red",bold:true},CustomNameVisible:1b,PersistenceRequired:1b,CanPickUpLoot:0b,IsBaby:0b}
attribute @s minecraft:follow_range base set 48
execute if entity @a[scores={pwa_tier=1}] run attribute @s minecraft:movement_speed base set 0.21
execute if entity @a[scores={pwa_tier=2}] run attribute @s minecraft:movement_speed base set 0.27
execute if entity @a[scores={pwa_tier=3}] run attribute @s minecraft:movement_speed base set 0.32
execute if entity @a[scores={pwa_tier=1}] run item replace entity @s weapon.mainhand with minecraft:wooden_sword
execute if entity @a[scores={pwa_tier=2}] run item replace entity @s weapon.mainhand with minecraft:iron_sword
execute if entity @a[scores={pwa_tier=3}] run item replace entity @s weapon.mainhand with minecraft:diamond_sword
execute if entity @a[scores={pwa_kit=2}] run item replace entity @s weapon.mainhand with minecraft:iron_spear
execute if entity @s[type=minecraft:skeleton] run item replace entity @s weapon.mainhand with minecraft:bow
execute if entity @s[type=minecraft:vindicator] run item replace entity @s weapon.mainhand with minecraft:iron_axe
item replace entity @s armor.head with minecraft:chainmail_helmet
execute if entity @a[scores={pwa_tier=2}] run item replace entity @s armor.chest with minecraft:iron_chestplate
execute if entity @a[scores={pwa_tier=3}] run item replace entity @s armor.chest with minecraft:diamond_chestplate
execute if entity @a[scores={pwa_tier=3}] run item replace entity @s armor.legs with minecraft:diamond_leggings
execute if entity @a[scores={pwa_tier=3}] run item replace entity @s armor.feet with minecraft:diamond_boots
