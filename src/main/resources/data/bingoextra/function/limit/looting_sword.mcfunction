# 1 分数+1
scoreboard players add @s scoreboard.bingoextra.limit.looting_sword 1
# 2 提示合成次数
tellraw @s [{"translate":"translate.bingoextra.recipe", "color":"yellow"}, {"text": " "}, {"score":{"name":"@s","objective":"scoreboard.bingoextra.limit.looting_sword"}, "color": "green"}, {"text": "/"}, {"score":{"name":"MAX","objective":"scoreboard.bingoextra.limit.looting_sword"}, "color":"gold"}, {"text": " "}, {"translate":"item.bingoextra.looting_sword", "color":"red"}]
# 3 检查是否超过最大次数
execute if score @s scoreboard.bingoextra.limit.looting_sword > MAX scoreboard.bingoextra.limit.looting_sword run clear @s bingoextra:looting_sword 1
# 4 剥夺成就
advancement revoke @s only bingoextra:limit/looting_sword
