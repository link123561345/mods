# Карманное Солнце 2.4.0 (NeoForge 1.21.1)

Готовий мод: `dist/pocketsun-neoforge-1.21.1-2.4.0.jar`

## Глава 2: Марс

После финала кнопка «Высадиться на Марс» переносит игроков к разбитой ракете. Для проверки: `/pocketsun mars` (нужны права оператора).

- `tools/gen_more.py` (вызывает `gen_style.py` и `gen_mars.py`) создаёт текстуры, модели, рецепты и генерацию мира, `tools/gen_mars_audio.py` - звук.
- `.github/smoke.sh` запускается только при push в ветку `pocketsun-smoke`.
