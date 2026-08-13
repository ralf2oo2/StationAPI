package net.modificationstation.stationapi.impl.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.pack.PackScreen;
import net.modificationstation.stationapi.api.StationAPI;
import net.modificationstation.stationapi.impl.client.gui.pack.ResourcePackOrganizer;
import net.modificationstation.stationapi.impl.resource.ResourcePackManager;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.function.Consumer;

public class ResourcePackScreen extends Screen {

    private final ResourcePackOrganizer organizer;
    private final Screen parent;
    private final File file;
    @Nullable
    private DirectoryWatcher directoryWatcher;

    public ResourcePackScreen(Screen parent, ResourcePackManager packManager, File file, String title) {
        this.parent = parent;
        this.organizer = new ResourcePackOrganizer(this)
        this.file = file;
        this.directoryWatcher = ResourcePackScreen.DirectoryWatcher.create(file);
    }

    @Override
    public void removed() {
        this.organizer.apply();
        this.minecraft.setScreen(parent);
        this.closeDirectoryWatcher();
    }

    private void closeDirectoryWatcher() {
        if (this.directoryWatcher != null) {
            try {
                this.directoryWatcher.close();
                this.directoryWatcher = null;
            } catch (Exception e) {
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class DirectoryWatcher implements AutoCloseable {
        private final WatchService watchService;
        private final Path path;

        public DirectoryWatcher(File file) throws IOException {
            this.path = file.toPath();
            this.watchService = this.path.getFileSystem().newWatchService();

            try {
                this.watchDirectory(this.path);

                try (DirectoryStream<Path> directoryStream = Files.newDirectoryStream(this.path)) {
                    for(Path path : directoryStream) {
                        if (Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS)) {
                            this.watchDirectory(path);
                        }
                    }
                }
            } catch (Exception exception) {
                this.watchService.close();
                throw exception;
            }
        }

        @Nullable
        public static DirectoryWatcher create(File file) {
            try {
                return new DirectoryWatcher(file);
            } catch (IOException iOException) {
                StationAPI.LOGGER.warn("Failed to initialize pack directory {} monitoring", file, iOException);
                return null;
            }
        }

        private void watchDirectory(Path path) throws IOException {
            path.register(this.watchService, StandardWatchEventKinds.ENTRY_CREATE, StandardWatchEventKinds.ENTRY_DELETE, StandardWatchEventKinds.ENTRY_MODIFY);
        }

        public boolean pollForChange() throws IOException {
            boolean change = false;

            WatchKey watchKey;
            while((watchKey = this.watchService.poll()) != null) {
                for(WatchEvent<?> watchEvent : watchKey.pollEvents()) {
                    change = true;
                    if (watchKey.watchable() == this.path && watchEvent.kind() == StandardWatchEventKinds.ENTRY_CREATE) {
                        Path path = this.path.resolve((Path)watchEvent.context());
                        if (Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS)) {
                            this.watchDirectory(path);
                        }
                    }
                }

                watchKey.reset();
            }

            return change;
        }

        public void close() throws IOException {
            this.watchService.close();
        }
    }
}
