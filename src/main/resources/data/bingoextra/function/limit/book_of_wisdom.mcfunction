# 1 分数+1
scoreboard players add @s scoreboard.bingoextra.limit.book_of_wisdom 1
# 2 提示合成次数
tellraw @s [{"translate":"translate.bingoextra.recipe", "color":"yellow"}, {"text": " "}, {"score":{"name":"@s","objective":"scoreboard.bingoextra.limit.book_of_wisdom"}, "color": "green"}, {"text": "/"}, {"score":{"name":"MAX","objective":"scoreboard.bingoextra.limit.book_of_wisdom"}, "color":"gold"}, {"text": " "}, {"translate":"item.bingoextra.book_of_wisdom", "color":"red"}]
# 3 检查是否超过最大次数
execute if score @s scoreboard.bingoextra.limit.book_of_wisdom > MAX scoreboard.bingoextra.limit.book_of_wisdom run clear @s minecraft:enchanted_book[minecraft:stored_enchantments={"minecraft:protection": 4,"minecraft:quick_charge": 2,"minecraft:punch": 1,"minecraft:sharpness": 3,"minecraft:frost_walker": 2,"minecraft:multishot": 1,"minecraft:power": 2,"minecraft:fire_aspect": 1}] 1
# 4 剥夺成就
advancement revoke @s only bingoextra:limit/book_of_wisdom
