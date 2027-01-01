# STATIC audit (D-114): extra R8 options used only by the static-analysis workflow (-PpfR8Audit=true).
# They write what R8 actually applied and removed, so release-only crashes (stripped classes used by
# reflection, Room/JNI/WebView-bridge entry points) can be reviewed. Not used by ci.yml or release.yml.
# @OUT@ is replaced by an absolute path in the workflow before the build (R8 resolves relative
# paths against the daemon's working directory).
-printconfiguration @OUT@/configuration.txt
-printusage @OUT@/usage.txt
-printseeds @OUT@/seeds.txt
