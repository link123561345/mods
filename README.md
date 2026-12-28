# Collapse planet 2.5.0 (NeoForge 1.21.1)

Готовий мод: `dist/collapse-planet-neoforge-1.21.1-2.5.0.jar`

## Глава 2: Марс

После финала кнопка «Высадиться на Марс» переносит игроков к разбитой ракете. Для проверки: `/pocketsun mars` (нужны права оператора).

- `tools/gen_deep.py` (вызывает `gen_more.py`, `gen_style.py` и `gen_mars.py`) создаёт текстуры, модели, рецепты и генерацию мира, `tools/gen_mars_audio.py` - звук.
- `.github/smoke.sh` запускается только при push в ветку `pocketsun-smoke`.

## Музыка Марса
Пьесы `mars_song_1..3` созданы скриптом `tools/gen_mars_songs.py`. Звук рояля: Salamander Grand Piano, Alexander Holm, CC-BY 3.0.
