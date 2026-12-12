# The world has its own keybind-aware prompts even with no mods installed.
execute if score @s pwa_lane matches 1 run title @s actionbar [{score:{name:"@s",objective:"pwa_hits"},color:"green"},{text:"/3   Track   /   full charge   /   "},{keybind:"key.attack",color:"aqua"}]
execute if score @s pwa_lane matches 2 run title @s actionbar [{score:{name:"@s",objective:"pwa_hits"},color:"aqua"},{text:"/3   Blue strip   /   tap "},{keybind:"key.attack",color:"aqua"},{text:" once"}]
execute if score @s pwa_lane matches 3 run title @s actionbar [{score:{name:"@s",objective:"pwa_hits"},color:"gold"},{text:"/3   Hold "},{keybind:"key.use",color:"aqua"},{text:"   then   "},{keybind:"key.forward",color:"aqua"},{text:" + "},{keybind:"key.sprint",color:"aqua"}]
execute if score @s pwa_lane matches 4 run title @s actionbar [{score:{name:"@s",objective:"pwa_hits"},color:"light_purple"},{text:"/3   Walk "},{keybind:"key.forward",color:"aqua"},{text:"   /   fall   /   "},{keybind:"key.attack",color:"aqua"}]
execute if score @s pwa_lane matches 5 run title @s actionbar [{score:{name:"@s",objective:"pwa_hits"},color:"red"},{text:"/3   "},{keybind:"key.hotbar.1",color:"aqua"},{text:" > "},{keybind:"key.use",color:"aqua"},{text:" > "},{keybind:"key.hotbar.2",color:"aqua"},{text:" > "},{keybind:"key.attack",color:"aqua"}]
execute if score @s pwa_hits matches 0 if score @s pwa_pause matches 1.. run title @s actionbar [{text:"Get ready   /   Select slot 1: ",color:"yellow"},{keybind:"key.hotbar.1",color:"aqua"}]
execute if score @s pwa_tip matches 1 run title @s actionbar {text:"Early! Let the sword refill before tapping.",color:"gold"}
execute if score @s pwa_tip matches 2 run title @s actionbar {text:"Jab on blue: tap Attack, not Use.",color:"gold"}
execute if score @s pwa_tip matches 3 run title @s actionbar {text:"Keep Use held and sprint straight through.",color:"gold"}
execute if score @s pwa_tip matches 4 run title @s actionbar {text:"Look down. Attack during the fall, not on landing.",color:"gold"}
execute if score @s pwa_tip matches 5 run title @s actionbar {text:"Launch at your feet. Switch before the peak.",color:"gold"}
execute if score @s pwa_tip matches 6 run title @s actionbar {text:"Reset. Stay on the coloured strip and track.",color:"gold"}
