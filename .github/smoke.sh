#!/bin/bash
mkdir -p run shots
echo eula=true > run/eula.txt
printf 'online-mode=false\nlevel-name=world\nlevel-seed=20261228\nmax-tick-time=-1\nview-distance=7\nsimulation-distance=5\nspawn-monsters=true\ndifficulty=normal\n' > run/server.properties
timeout 2400 gradle runServer --no-daemon --console=plain > shots/server.log 2>&1
exit 0
