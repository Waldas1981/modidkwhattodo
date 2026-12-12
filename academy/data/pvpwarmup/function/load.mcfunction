# This pack lives inside the exported Academy only. Never reset personal records on /reload.
scoreboard objectives add pwa_lane dummy
scoreboard objectives add pwa_hits dummy
scoreboard objectives add pwa_clock dummy
scoreboard objectives add pwa_split dummy
scoreboard objectives add pwa_lap dummy
scoreboard objectives add pwa_slowest dummy
scoreboard objectives add pwa_review dummy
scoreboard objectives add pwa_notice dummy
scoreboard objectives add pwa_pause dummy
scoreboard objectives add pwa_tip dummy
scoreboard objectives add pwa_hold dummy
scoreboard objectives add pwa_flight dummy
scoreboard objectives add pwa_motion dummy
scoreboard objectives add pwa_sprint minecraft.custom:minecraft.sprint_one_cm
scoreboard objectives add pwa_wind minecraft.used:minecraft.wind_charge
scoreboard objectives add pwa_sneak minecraft.custom:minecraft.sneak_time
scoreboard objectives add pwa_back dummy
scoreboard objectives add pwa_exit trigger
scoreboard objectives add pwa_again trigger
scoreboard objectives add pwa_session dummy
scoreboard objectives add pwa_total dummy
scoreboard objectives add pwa_record dummy
scoreboard objectives add pwa_pb1 dummy
scoreboard objectives add pwa_pb2 dummy
scoreboard objectives add pwa_pb3 dummy
scoreboard objectives add pwa_pb4 dummy
scoreboard objectives add pwa_pb5 dummy
scoreboard objectives add pwa_best dummy
scoreboard objectives add pwa_secs dummy
scoreboard objectives add pwa_tenth dummy
scoreboard objectives add pwa_pbsec dummy
scoreboard objectives add pwa_pbtenth dummy
scoreboard objectives add pwa_refresh dummy
scoreboard players set #tps pwa_secs 20
scoreboard players set #two pwa_secs 2

# Lane 6 is the private duel arena. Rank = highest tier beaten with that kit.
scoreboard objectives add pwa_duel trigger
scoreboard objectives add pwa_map trigger
scoreboard objectives add pwa_tier trigger
scoreboard objectives add pwa_kit dummy
scoreboard objectives add pwa_result dummy
scoreboard objectives add pwa_npc dummy
scoreboard objectives add pwa_rush dummy
scoreboard objectives add pwa_wins dummy
scoreboard objectives add pwa_losses dummy
scoreboard objectives add pwa_streak dummy
scoreboard objectives add pwa_high dummy
scoreboard objectives add pwa_deaths deathCount
scoreboard objectives add pwa_dealt minecraft.custom:minecraft.damage_dealt
scoreboard objectives add pwa_taken minecraft.custom:minecraft.damage_taken
scoreboard objectives add pwa_blocked minecraft.custom:minecraft.damage_blocked_by_shield
# Crystal phase: none used (0), one or more on the floor (1), all gone (2).
scoreboard objectives add pwa_crystals dummy
scoreboard objectives add pwa_shots minecraft.used:minecraft.bow
scoreboard objectives add pwa_rank1 dummy
scoreboard objectives add pwa_rank2 dummy
scoreboard objectives add pwa_rank3 dummy
scoreboard objectives add pwa_rank4 dummy
scoreboard objectives add pwa_rank5 dummy
scoreboard objectives add pwa_rank6 dummy
scoreboard objectives add pwa_rank7 dummy
scoreboard objectives add pwa_rank8 dummy

# The installed mod reasserts #mod every tick; a world opened without the mod falls back to mob rivals.
scoreboard players set #mod pwa_lane 0
gamerule keep_inventory true
# Rook is a real player: vanilla blocks player-vs-player damage while this is off.
gamerule pvp true
scoreboard objectives add pwa_spawn dummy
scoreboard objectives add pwa_diff dummy
scoreboard objectives add pwa_pers dummy
scoreboard objectives add pwa_dbg1 dummy
scoreboard objectives add pwa_dbg2 dummy
scoreboard objectives add pwa_dbg3 dummy
scoreboard objectives add pwa_dbg4 dummy
