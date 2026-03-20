# 1 分数+1
scoreboard players add @s scoreboard.bingoextra.limit.breaking_axe 1
# 2 提示合成次数
tellraw @s [{"translate":"translate.bingoextra.recipe", "color":"yellow"}, {"text": " "}, {"score":{"name":"@s","objective":"scoreboard.bingoextra.limit.breaking_axe"}, "color": "green"}, {"text": "/"}, {"score":{"name":"MAX","objective":"scoreboard.bingoextra.limit.breaking_axe"}, "color":"gold"}, {"text": " "}, {"translate":"item.bingoextra.breaking_axe", "color":"red"}]
# 3 检查是否超过最大次数
execute if score @s scoreboard.bingoextra.limit.breaking_axe > MAX scoreboard.bingoextra.limit.breaking_axe run clear @s bingoextra:breaking_axe 1
# 4 剥夺成就
advancement revoke @s only bingoextra:limit/breaking_axe