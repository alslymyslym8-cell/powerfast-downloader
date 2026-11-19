import com.powerfast.downloader.update.UpdateIdentity;
import java.util.Set;

class UpdateIdentityFixtures {
    static void check(boolean expected, String pkg, long version, long feedVersion,
            Set<String> installedSigners, Set<String> fileSigners, String hash) {
        boolean result = UpdateIdentity.accepts("powerfast", pkg, 3, version, feedVersion,
                installedSigners, fileSigners, "expected", hash);
        if (result != expected) throw new AssertionError("wrong update decision");
    }
    public static void main(String[] args) {
        Set<String> official = Set.of("A");
        check(true, "powerfast", 4, 4, official, official, "expected");
        check(false, "other", 4, 4, official, official, "expected");
        check(false, "powerfast", 4, 4, official, official, "changed");
        check(false, "powerfast", 4, 4, official, Set.of("B"), "expected");
        check(false, "powerfast", 4, 4, Set.of(), Set.of(), "expected");
        check(false, "powerfast", 4, 4, Set.of("A","B"), official, "expected");
        check(false, "powerfast", 3, 3, official, official, "expected");
        check(false, "powerfast", 2, 2, official, official, "expected");
        check(false, "powerfast", 4, 5, official, official, "expected");
        System.out.println("9 updater identity fixtures passed");
    }
}
