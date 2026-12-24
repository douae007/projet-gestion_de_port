package port.io;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

import port.Evenement;
import port.Observateur;
import port.PortException;

public class JournalFichier implements Observateur<Evenement>, AutoCloseable {
    private final BufferedWriter ecrivain;

    public JournalFichier(File fichier) throws PortException {
        try {
            ecrivain = new BufferedWriter(new FileWriter(fichier, StandardCharsets.UTF_8, true));
        } catch (IOException e) {
            throw new PortException("Impossible d'ouvrir " + fichier.getName(), e);
        }
    }

    @Override
    public void notifier(Evenement evenement) {
        try {
            ecrivain.write(evenement.toString());
            ecrivain.newLine();
            ecrivain.flush();
        } catch (IOException e) {
            throw new UncheckedIOException("Écriture du journal impossible", e);
        }
    }

    @Override
    public void close() throws IOException {
        ecrivain.close();
    }
}
