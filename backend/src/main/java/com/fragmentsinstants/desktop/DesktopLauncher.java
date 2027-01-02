package com.fragmentsinstants.desktop;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Locale;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import com.fragmentsinstants.FragmentsInstantsApplication;

/**
 * Point d'entrée de la version empaquetée (Windows, Linux, Mac) : range les données dans le dossier
 * personnel, démarre le serveur, puis ouvre le navigateur. En développement, on n'utilise pas cette
 * classe mais FragmentsInstantsApplication.
 *
 * Variables d'environnement, pour les essais : FRAGMENTS_DATA (dossier des données) et
 * FRAGMENTS_NO_UI=1 (ni fenêtre, ni navigateur).
 */
public class DesktopLauncher {
    private static final int PREFERRED_PORT = 47615;
    private static final String OS = System.getProperty("os.name").toLowerCase(Locale.ROOT);

    /**
     * Une seule application à la fois sur la même base : le verrou dure tant que ce fichier est ouvert.
     * Il faut un champ statique : avec une variable locale, le ramasse-miettes fermerait le fichier.
     */
    private static FileChannel lockChannel;

    public static void main(String[] args) {
        boolean showUi = !"1".equals(System.getenv("FRAGMENTS_NO_UI"));
        Path data = dataDirectory();
        try {
            start(data, showUi);
        } catch (Throwable e) {
            e.printStackTrace();
            if (showUi) {
                DesktopWindow.showError("L'application n'a pas pu démarrer.\nLe détail est dans : "
                        + data.resolve("fragments-instants.log"));
            }
            System.exit(1);
        }
    }

    private static void start(Path data, boolean showUi) throws IOException {
        Files.createDirectories(data);
        Path portFile = data.resolve("port.txt");

        lockChannel = FileChannel.open(data.resolve("app.lock"),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        FileLock lock = lockChannel.tryLock();
        if (lock == null) {
            if (showUi && Files.exists(portFile)) {
                openBrowser(address(Files.readString(portFile).trim()));
            }
            System.exit(0);
        }
        Files.deleteIfExists(portFile);
        if (showUi) {
            DesktopWindow.showStarting(); // le démarrage peut être long sur un ordinateur lent
        }

        ConfigurableApplicationContext context = new SpringApplicationBuilder(FragmentsInstantsApplication.class)
                .profiles("desktop")
                .headless(false)
                .run("--server.port=" + choosePort(),
                        "--spring.datasource.url=jdbc:sqlite:" + data.resolve("fragments-instants.db")
                                + "?foreign_keys=on",
                        "--logging.file.name=" + data.resolve("fragments-instants.log"));

        String port = context.getEnvironment().getProperty("local.server.port");
        Files.writeString(portFile, port);
        if (showUi) {
            URI address = address(port);
            DesktopWindow.show(() -> openBrowser(address), () -> {
                context.close();
                System.exit(0);
            });
            openBrowser(address);
        }
    }

    private static URI address(String port) {
        return URI.create("http://127.0.0.1:" + port + "/");
    }

    /** Toujours la même adresse si possible (pour un marque-page), sinon un port libre (0). */
    private static int choosePort() {
        try (ServerSocket ignored = new ServerSocket(PREFERRED_PORT, 1, InetAddress.getLoopbackAddress())) {
            return PREFERRED_PORT;
        } catch (IOException portAlreadyUsed) {
            return 0;
        }
    }

    private static Path dataDirectory() {
        String chosen = System.getenv("FRAGMENTS_DATA");
        if (chosen != null && !chosen.isBlank()) {
            return Path.of(chosen).toAbsolutePath();
        }
        Path home = Path.of(System.getProperty("user.home"));
        if (OS.contains("win")) {
            String appData = System.getenv("APPDATA");
            return (appData == null ? home : Path.of(appData)).resolve("FragmentsInstants");
        }
        if (OS.contains("mac")) {
            return home.resolve("Library/Application Support/FragmentsInstants");
        }
        String xdg = System.getenv("XDG_DATA_HOME");
        Path base = xdg == null || xdg.isBlank() ? home.resolve(".local/share") : Path.of(xdg);
        return base.resolve("fragments-instants");
    }

    static void openBrowser(URI address) {
        List<String> command = OS.contains("win")
                ? List.of("rundll32", "url.dll,FileProtocolHandler", address.toString())
                : List.of(OS.contains("mac") ? "open" : "xdg-open", address.toString());
        try {
            ProcessBuilder builder = new ProcessBuilder(command);
            builder.environment().remove("LD_LIBRARY_PATH"); // le navigateur garde ses propres bibliothèques
            builder.redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
        } catch (IOException e) {
            System.err.println("Navigateur introuvable, ouvre cette adresse : " + address);
        }
    }
}
