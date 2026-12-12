# Kits share a consistent slot for food. Freestyle offers a full practice inventory.
item replace entity @s armor.head with minecraft:diamond_helmet
item replace entity @s armor.chest with minecraft:diamond_chestplate
item replace entity @s armor.legs with minecraft:diamond_leggings
item replace entity @s armor.feet with minecraft:diamond_boots
item replace entity @s hotbar.3 with minecraft:golden_apple 3
execute if score @s pwa_kit matches 1 run function pvpwarmup:duel/kits/diamond
execute if score @s pwa_kit matches 2 run function pvpwarmup:duel/kits/spear
execute if score @s pwa_kit matches 3 run function pvpwarmup:duel/kits/mace
execute if score @s pwa_kit matches 4 run function pvpwarmup:duel/kits/crystal
execute if score @s pwa_kit matches 5 run function pvpwarmup:duel/kits/axe
execute if score @s pwa_kit matches 6 run function pvpwarmup:duel/kits/bow
execute if score @s pwa_kit matches 7 run function pvpwarmup:duel/kits/netherite
execute if score @s pwa_kit matches 8 run function pvpwarmup:duel/kits/freestyle
