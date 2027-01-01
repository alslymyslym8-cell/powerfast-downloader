# libpfmdm.so finds these by name through JNI: they must keep their names and members.
-keep class com.powerfast.mdmengine.MdmNative { *; }
-keep class org.rustls.platformverifier.** { *; }
