#!/usr/bin/env bash
# Run the same checks as tests/run.sh, with a fresh JVM between groups.
set -euo pipefail
cd "$(dirname "$0")"/..
bash tests/run.sh vn.luuly.arcwidgets.MewSpec vn.luuly.arcwidgets.MewServiceSpec vn.luuly.arcwidgets.Companion50Spec vn.luuly.arcplus.Hub50Spec
bash tests/run.sh vn.luuly.arcwidgets.MotionSpec \
  vn.luuly.arcplus.GallerySpec \
  vn.luuly.arcplus.PetFlowSpec \
  vn.luuly.arcplus.CollectionSpec \
  vn.luuly.arcplus.WebSpec \
  vn.luuly.arcwidgets.PetSpec vn.luuly.arcwidgets.WidgetSheetSpec
bash tests/run.sh vn.luuly.arcplus.PrivacySpec \
  vn.luuly.arcplus.FolderProviderSpec \
  vn.luuly.arcplus.ThemeSpec \
  vn.luuly.arcplus.SeparateSpec
bash tests/run.sh vn.luuly.arcwidgets.UtilitySpec \
  vn.luuly.arcwidgets.ArcAuditSpec \
  vn.luuly.arcwidgets.WidgetSpec \
  vn.luuly.arcplus.ColorSpec \
  vn.luuly.arcplus.GroupSpec \
  vn.luuly.arcplus.ShowcaseSpec \
  vn.luuly.arcplus.FavoriteSpec \
  vn.luuly.arcplus.WorkspaceSpec \
  vn.luuly.arcplus.SamplerSpec
bash tests/run.sh vn.luuly.arcplus.ArcSpec \
  vn.luuly.arcplus.ExportSpec \
  vn.luuly.arcplus.PhoneSpec \
  vn.luuly.arcplus.StudioSpec \
  vn.luuly.arcplus.ApplySpec
bash tests/run.sh vn.luuly.arcplus.Studio51Spec
