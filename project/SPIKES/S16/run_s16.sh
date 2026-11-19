#!/bin/bash
# THROWAWAY SPIKE CODE (D-076). S16 scenario matrix. Servers must already be running:
#   18130 FaultServer latencyMs=50                              (uniform 2 MB/s per connection via ?rate=)
#   18131 FaultServer latencyMs=50 jitter=0.75 globalRate=12000000 (1-4 MB/s per connection, 12 MB/s link)
#   18443 h2server.py ... 4000000                               (HTTP/2 over TLS, 4 MB/s per TCP connection)
#   18132 FaultServer                                           (HTTP/1.1 comparison at 4 MB/s per connection)
B=/home/claude/project/SPIKES/S16/bench.py
O=/home/claude/project/SPIKES/S16/s16_runs.csv
R=3
for rep in $(seq 1 $R); do
  for m in "single:1" "fixed:4" "fixed:8" "dynamic:4" "dynamic:8"; do
    mode=${m%%:*}; n=${m##*:}
    python3 $B $O "U_${mode}${n}" "http://127.0.0.1:18130/f/u_${mode}${n}_$rep/50331648?rate=2000000" 18130 fault 1 -- mode=$mode conns=$n minSeg=1048576
    python3 $B $O "H_${mode}${n}" "http://127.0.0.1:18131/f/h_${mode}${n}_$rep/50331648?rate=4000000" 18131 fault 1 -- mode=$mode conns=$n minSeg=1048576
  done
  python3 $B $O "H2_single" "https://localhost:18443/f/x/33554432" 18443 h2 1 -- mode=single http=2
  python3 $B $O "H2_fixed4_sharedclient" "https://localhost:18443/f/x/33554432" 18443 h2 1 -- mode=fixed conns=4 http=2
  python3 $B $O "H2_fixed4_perSegClient" "https://localhost:18443/f/x/33554432" 18443 h2 1 -- mode=fixed conns=4 http=2 perSegClient=true
  python3 $B $O "H2_dynamic4_perSegClient" "https://localhost:18443/f/x/33554432" 18443 h2 1 -- mode=dynamic conns=4 http=2 perSegClient=true minSeg=1048576
  python3 $B $O "H1_fixed4_sharedclient" "http://127.0.0.1:18132/f/h1_$rep/33554432?rate=4000000" 18132 fault 1 -- mode=fixed conns=4
done
