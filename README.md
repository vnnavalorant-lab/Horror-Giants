# Head Mobs (Forge 1.20.1 + GeckoLib 4.4.9)

Entidades: `headmobs:house_head`, `headmobs:house_head_baby` (1 bloco, cabeça maior que o corpo; gerado por tools/make_house_head_baby.py), `headmobs:head_sea_monster`, `headmobs:cat_nap` e `headmobs:mega_horn` (ovos na aba Spawn Eggs).

Teste: `./gradlew runClient` e `/summon headmobs:house_head`.
Build do .jar: `./gradlew build` -> build/libs/headmobs-1.0.0.jar (requer GeckoLib 4.4.9+ instalado).

Reconverter modelos após editar no Blockbench:
  python3 tools/bbmodel_to_geckolib.py modelo.bbmodel nome src/main/resources/assets/headmobs

Todas as entidades tem 30 blocos de altura (hitbox em ModEntities, escala visual em ClientEvents).

Morph (basico): `/morph <house_head|house_head_baby|head_sea_monster|cat_nap|mega_horn>` transforma voce no mob (visivel para todos); `/morph reset` volta ao normal. Requer permissao nivel 2 (cheats). A hitbox do jogador passa a ser a do mob (MorphSizeEvents); o morph nao persiste ao reiniciar o servidor.
