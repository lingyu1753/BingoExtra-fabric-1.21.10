# 1 分数+1
scoreboard players add @s scoreboard.bingoextra.limit.world_pearl 1
# 2 提示合成次数
tellraw @s [{"translate":"translate.bingoextra.recipe", "color":"yellow"}, {"text": " "}, {"score":{"name":"@s","objective":"scoreboard.bingoextra.limit.world_pearl"}, "color": "green"}, {"text": "/"}, {"score":{"name":"MAX","objective":"scoreboard.bingoextra.limit.world_pearl"}, "color":"gold"}, {"text": " "}, {"translate":"item.bingoextra.world_pearl", "color":"red"}]
# 3 检查是否超过最大次数
execute if score @s scoreboard.bingoextra.limit.world_pearl > MAX scoreboard.bingoextra.limit.world_pearl run clear @s bingoextra:world_pearl 1
# 4 剥夺成就
advancement revoke @s only bingoextra:limit/world_pearl
