#!/bin/bash
# film.sh: один мир, один клиент, группа кадров из FILM_GROUP
mkdir -p run/saves shots; echo eula=true > run/eula.txt
printf 'online-mode=false\nlevel-name=world\nlevel-seed=20261228\nmax-tick-time=-1\nview-distance=6\nspawn-protection=0\ndifficulty=easy\n' > run/server.properties
printf 'onboardAccessibility:false\npauseOnLostFocus:false\ntutorialStep:none\nrenderDistance:%s\nsimulationDistance:8\nentityDistanceScaling:2.5\ngraphicsMode:1\nao:true\nbiomeBlendRadius:3\nmipmapLevels:4\nparticles:0\nmaxFps:260\nenableVsync:false\nguiScale:3\nlang:ru_ru\njoinedFirstServer:true\nskipMultiplayerWarning:true\nfullscreen:false\nsoundCategory_master:0.0\n' ${FILM_FAR:-13} > run/options.txt
gradle classes --no-daemon -q
( timeout 600 gradle runServer --no-daemon --console=plain > shots/server.log 2>&1 ) &
for i in $(seq 200); do grep -q 'Done (' shots/server.log 2>/dev/null && break; sleep 2; done
sleep 3; pkill -f 'neoforge.*[Ss]erver|DevLaunch|devlaunch' ; sleep 8; pkill java; sleep 2
cp -r run/world run/saves/world; rm -f run/saves/world/session.lock; ls run/saves/world | tr '\n' ' '
Xvfb :9 -screen 0 1920x1080x24 +extension GLX & sleep 2
export DISPLAY=:9 ALSOFT_DRIVERS=null LIBGL_ALWAYS_SOFTWARE=1 LP_NUM_THREADS=4
timeout ${FILM_MAX:-9000} gradle runFilm --no-daemon --console=plain > shots/film_$FILM_GROUP.log 2>&1
cp run/crash-reports/* shots/ 2>/dev/null; grep -a "FILM\|Exception\|at dev.holyalt" shots/film_$FILM_GROUP.log | head -200; ls -la shots
exit 0
