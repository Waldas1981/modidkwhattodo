scoreboard players set @s pwa_pause 140
function pvpwarmup:duel/clean
tellraw @s [{text:"RECORD  ",color:"aqua"},{score:{name:"@s",objective:"pwa_wins"}},{text:" wins  /  "},{score:{name:"@s",objective:"pwa_losses"}},{text:" losses   "},{text:"[Rematch]",color:"green",click_event:{action:"run_command",command:"/trigger pwa_again"}}]
