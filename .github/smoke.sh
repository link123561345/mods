#!/bin/bash
mkdir -p run run2 shots
echo eula=true > run/eula.txt
printf 'online-mode=false\nlevel-name=world\nlevel-seed=20261228\nmax-tick-time=-1\nview-distance=8\nsimulation-distance=6\nspawn-protection=0\ndifficulty=easy\n' > run/server.properties
for d in run run2; do printf 'onboardAccessibility:false\npauseOnLostFocus:false\ntutorialStep:none\nrenderDistance:7\nguiScale:2\nlang:ru_ru\njoinedFirstServer:true\nskipMultiplayerWarning:true\n' > $d/options.txt; done
gradle classes --no-daemon -q
timeout 1500 gradle runServer --no-daemon --console=plain > shots/server.log 2>&1 &
S=$!
for i in $(seq 140); do grep -q 'Done (' shots/server.log && break; sleep 2; done
Xvfb :9 -screen 0 1280x720x24 +extension GLX & Xvfb :8 -screen 0 1280x720x24 +extension GLX &
export ALSOFT_DRIVERS=null LIBGL_ALWAYS_SOFTWARE=1 LP_NUM_THREADS=4
DISPLAY=:9 timeout 1300 gradle runAlice --no-daemon --console=plain > shots/alice.log 2>&1 &

wait $S; sleep 5; touch run/second; timeout 400 gradle runServer --no-daemon --console=plain > shots/second.log 2>&1; pkill -f runAlice; pkill -f runBob; pkill java
cp run/crash-reports/* run2/crash-reports/* shots/ 2>/dev/null; find shots -name '*.png' -exec mv -n {} shots/ \; 2>/dev/null
exit 0
