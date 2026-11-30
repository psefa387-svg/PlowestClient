package com.example.examplemod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fabric 1.21.4 diagnostic helper for Baritone's bundled Nether Pathfinder.
 *
 * IMPORTANT:
 * This class does NOT implement or repair Nether Pathfinder. The bundled
 * Nether Pathfinder 1.4.1 contains JNI native methods and ships an AArch64
 * Linux .so that depends on Linux/glibc. Android/Bionic cannot load that
 * binary. A real fix requires rebuilding the native C/C++ library for Android
 * (or porting the pathfinder implementation to Java) and matching its JNI API.
 *
 * Put this file in your Example Mod source tree. Change the package declaration
 * to match your mod's package, and register this class as a Fabric entrypoint
 * in fabric.mod.json if you want the diagnostic message at startup.
 */
public final class NetherPathfinderAndroidCheck implements ModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("nether-pathfinder-android-check");

    @Override
    public void onInitialize() {
        final String osName = System.getProperty("os.name", "unknown");
        final String osArch = System.getProperty("os.arch", "unknown");
        final String vmName = System.getProperty("java.vm.name", "unknown");
        final boolean android = isAndroidRuntime(osName, vmName);
        final boolean arm64 = isArm64(osArch);

        LOGGER.info("Nether Pathfinder compatibility check: OS={}, arch={}, VM={}",
                osName, osArch, vmName);

        if (android && arm64) {
            LOGGER.warn("Android ARM64 detected. Baritone's bundled Nether Pathfinder 1.4.1 " +
                    "native library is a Linux/glibc ELF binary, not an Android/Bionic library.");
            LOGGER.warn("A Java-only wrapper cannot make its JNI native methods work. " +
                    "Rebuild the native library for Android arm64-v8a or port the algorithm to Java.");
        } else if (android) {
            LOGGER.warn("Android detected on a non-ARM64 architecture. The bundled native " +
                    "Nether Pathfinder library is not suitable for this runtime.");
        } else {
            LOGGER.info("Android runtime not detected. This helper makes no changes to Baritone.");
        }

        LOGGER.info("Fabric environment: {}", FabricLoader.getInstance().getEnvironmentType());
    }

    private static boolean isAndroidRuntime(String osName, String vmName) {
        if (osName.toLowerCase().contains("android") ||
                vmName.toLowerCase().contains("dalvik")) {
            return true;
        }
        try {
            Class.forName("android.os.Build", false,
                    NetherPathfinderAndroidCheck.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException ignored) {
            return false;
        } catch (LinkageError ignored) {
            return false;
        }
    }

    private static boolean isArm64(String arch) {
        final String normalized = arch.toLowerCase();
        return normalized.equals("aarch64") || normalized.equals("arm64");
    }
}
