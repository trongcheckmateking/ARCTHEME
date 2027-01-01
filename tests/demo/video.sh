#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"/../..
dir=checks/companion/frames
test -s "$dir/161.png"
output=${1:-checks/companion/Arc-5.0-6-Widget.mp4}
ffmpeg -hide_banner -loglevel error -filter_threads 2 -threads 2 -framerate 10 -i "$dir/%03d.png" \
  -frames:v 162 -vf "scale=900:-2:flags=lanczos,format=yuv420p" -an -c:v libx264 -preset fast -tune animation -threads 3 -crf 16 -movflags +faststart -n "$output"
ffprobe -v error -select_streams v:0 -show_entries stream=codec_name,width,height,nb_frames,duration -of csv=p=0 "$output"
