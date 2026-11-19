package com.powerfast.downloader.update;

import java.util.Set;

/** Conditions shared by manual and periodic-feed updates, checked before invoking Android's installer. */
public final class UpdateIdentity {
    private UpdateIdentity() {}

    public static boolean accepts(
            String installedPackage, String candidatePackage, long installedVersion, long candidateVersion,
            long feedVersion, Set<String> installedSigners, Set<String> candidateSigners,
            String feedDigest, String actualDigest) {
        return installedPackage.equals(candidatePackage)
                && candidateVersion > installedVersion && candidateVersion == feedVersion
                && !installedSigners.isEmpty() && installedSigners.equals(candidateSigners)
                && feedDigest.equals(actualDigest);
    }
}
