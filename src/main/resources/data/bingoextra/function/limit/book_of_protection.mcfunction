# 1 分数+1
scoreboard players add @s scoreboard.bingoextra.limit.book_of_protection 1
# 2 提示合成次数
tellraw @s [{"translate":"translate.bingoextra.recipe", "color":"yellow"}, {"text": " "}, {"score":{"name":"@s","objective":"scoreboard.bingoextra.limit.book_of_protection"}, "color": "green"}, {"text": "/"}, {"score":{"name":"MAX","objective":"scoreboard.bingoextra.limit.book_of_protection"}, "color":"gold"}, {"text": " "}, {"translate":"item.bingoextra.book_of_protection", "color":"red"}]
# 3 检查是否超过最大次数
execute if score @s scoreboard.bingoextra.limit.book_of_protection > MAX scoreboard.bingoextra.limit.book_of_protection run clear @s minecraft:enchanted_book[minecraft:stored_enchantments={"minecraft:protection": 1}] 1
# 4 剥夺成就
advancement revoke @s only bingoextra:limit/book_of_protection
