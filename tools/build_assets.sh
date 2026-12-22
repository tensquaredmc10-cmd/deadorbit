#!/bin/sh
# Regenerates every generated asset/data file in order. Run from repo root.
set -e
for s in gen_entities gen_data gen_stage3 gen_structures story_stage5 story_stage6 gen_stage5_assets gen_spire gen_stage7 gen_sounds gen_meta_sounds gen_art_v2; do python3 tools/$s.py; done
