#!/bin/bash
# Запуск мода в настоящем Minecraft: сервер ведёт отсчёт, клиент досматривает его до конца катсцены.
mkdir -p run shots
echo eula=true > run/eula.txt
printf 'online-mode=false\nlevel-type=minecraft\\:flat\ngamemode=creative\nspawn-protection=0\nlevel-name=world\nmax-tick-time=-1\nenable-rcon=true\nrcon.password=smoke\nrcon.port=25575\n' > run/server.properties
timeout 600 gradle runServer --no-daemon --console=plain > shots/server.log 2>&1 &
SERVER=$!
for i in $(seq 240); do grep -q 'Done (' shots/server.log && break; sleep 2; done
say() { python3 .github/rcon.py "$1" | tee -a shots/rcon.log; sleep "${2:-1}"; }
say 'gamerule spawnRadius 0'
say 'gamerule doMobSpawning false'
say 'forceload add -72 -72 88 88' 8
say 'setworldspawn 8 -58 76 180'
say 'summon minecraft:iron_golem 16 -60 8 {Invulnerable:1b,PersistenceRequired:1b,Tags:["probe"]}' 3
say 'data get entity @e[tag=probe,limit=1] Pos'
say 'setblock 8 -59 8 pocketsun:pocket_sun' 0.6
say 'data get entity @e[tag=probe,limit=1] Motion' 2
say 'data get entity @e[tag=probe,limit=1] Pos'
sleep 75
say 'stop' 1
for i in $(seq 30); do kill -0 $SERVER 2>/dev/null || break; sleep 2; done
pkill -f runServer; sleep 2
mkdir -p run/saves && cp -r run/world run/saves/smoke
printf 'onboardAccessibility:false\npauseOnLostFocus:false\ntutorialStep:none\nrenderDistance:8\nguiScale:2\nskipMultiplayerWarning:true\njoinedFirstServer:true\nlang:ru_ru\n' > run/options.txt
Xvfb :9 -screen 0 1280x720x24 +extension GLX & export DISPLAY=:9 LIBGL_ALWAYS_SOFTWARE=1
sleep 2
timeout 780 gradle runClient -Pworld=smoke --no-daemon --console=plain > shots/client.log 2>&1 &
CLIENT=$!
for i in $(seq 200); do grep -q 'joined the game\|logged in with entity' shots/client.log && break; kill -0 $CLIENT 2>/dev/null || break; sleep 2; done
for i in $(seq -w 0 89); do
  kill -0 $CLIENT 2>/dev/null || break
  timeout 20 import -window root -quality 80 shots/$i.jpg; sleep 3
done
pkill -f runClient; pkill -f quickPlay
cp run/crash-reports/* shots/ 2>/dev/null
grep -iE 'pocketsun|shader|exception|error' shots/client.log | head -40
exit 0
