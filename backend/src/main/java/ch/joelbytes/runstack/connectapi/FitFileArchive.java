package ch.joelbytes.runstack.connectapi;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

final class FitFileArchive {
    private static final int MAX_FIT_FILE_SIZE = 100 * 1024 * 1024;

    private FitFileArchive() {
    }

    static ExtractedFitFile extract(byte[] archive, long activityId) {
        try (ZipInputStream input = new ZipInputStream(new ByteArrayInputStream(archive))) {
            ZipEntry entry;
            while ((entry = input.getNextEntry()) != null) {
                if (!entry.isDirectory()
                        && entry.getName().toLowerCase(Locale.ROOT).endsWith(".fit")) {
                    ByteArrayOutputStream output = new ByteArrayOutputStream();
                    input.transferTo(new SizeLimitedOutputStream(output, MAX_FIT_FILE_SIZE));
                    return new ExtractedFitFile(fileName(entry.getName(), activityId), output.toByteArray());
                }
            }
        } catch (IOException exception) {
            throw new ConnectApiException(
                    "Could not extract the FIT file for Garmin activity " + activityId, exception);
        }
        throw new ConnectApiException(
                "The Garmin archive for activity " + activityId + " contained no FIT file");
    }

    private static String fileName(String entryName, long activityId) {
        int separator = Math.max(entryName.lastIndexOf('/'), entryName.lastIndexOf('\\'));
        String fileName = entryName.substring(separator + 1);
        return fileName.isBlank() ? activityId + ".fit" : fileName;
    }

    record ExtractedFitFile(String fileName, byte[] content) {
    }
}
