# 1 分数+1
scoreboard players add @s scoreboard.bingoextra.limit.convenient_pickaxe 1
# 2 提示合成次数
tellraw @s [{"translate":"translate.bingoextra.recipe", "color":"yellow"}, {"text": " "}, {"score":{"name":"@s","objective":"scoreboard.bingoextra.limit.convenient_pickaxe"}, "color": "green"}, {"text": "/"}, {"score":{"name":"MAX","objective":"scoreboard.bingoextra.limit.convenient_pickaxe"}, "color":"gold"}, {"text": " "}, {"translate":"item.bingoextra.convenient_pickaxe", "color":"red"}]
# 3 检查是否超过最大次数
execute if score @s scoreboard.bingoextra.limit.convenient_pickaxe > MAX scoreboard.bingoextra.limit.convenient_pickaxe run clear @s bingoextra:convenient_pickaxe 1
# 4 剥夺成就
advancement revoke @s only bingoextra:limit/convenient_pickaxe
