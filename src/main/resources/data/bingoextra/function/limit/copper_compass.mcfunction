# 1 分数+1
scoreboard players add @s scoreboard.bingoextra.limit.copper_compass 1
# 2 提示合成次数
tellraw @s [{"translate":"translate.bingoextra.recipe", "color":"yellow"}, {"text": " "}, {"score":{"name":"@s","objective":"scoreboard.bingoextra.limit.copper_compass"}, "color": "green"}, {"text": "/"}, {"score":{"name":"MAX","objective":"scoreboard.bingoextra.limit.copper_compass"}, "color":"gold"}, {"text": " "}, {"translate":"item.bingoextra.copper_compass", "color":"red"}]
# 3 检查是否超过最大次数
execute if score @s scoreboard.bingoextra.limit.copper_compass > MAX scoreboard.bingoextra.limit.copper_compass run clear @s bingoextra:copper_compass 1
# 4 剥夺成就
advancement revoke @s only bingoextra:limit/copper_compass
