#!/bin/bash
# usage: chk.sh term...
cd /home/claude/project/BEYOND_ADM
for t in "$@"; do echo "== $t"; grep -ihF -- "$t" PROJECT_CONTROL/APPLICATION_REGISTRY*.csv 01_COMPETITOR_DISCOVERY/Wave1_Discovery_Records.csv 01_COMPETITOR_DISCOVERY/Batch_1X_blind_list.csv PROJECT_CONTROL/TECHNOLOGY_REGISTRY*.csv | cut -c1-160 | head -4; done
