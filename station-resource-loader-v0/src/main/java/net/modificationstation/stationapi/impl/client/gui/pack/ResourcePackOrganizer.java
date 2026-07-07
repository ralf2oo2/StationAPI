package net.modificationstation.stationapi.impl.client.gui.pack;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.modificationstation.stationapi.api.util.Identifier;
import net.modificationstation.stationapi.impl.resource.ResourcePackCompatibility;
import net.modificationstation.stationapi.impl.resource.ResourcePackManager;
import net.modificationstation.stationapi.impl.resource.ResourcePackProfile;
import net.modificationstation.stationapi.impl.resource.ResourcePackSource;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

public class ResourcePackOrganizer {
    private final ResourcePackManager resourcePackManager;
    private final List<ResourcePackProfile> enabledPacks;
    private final List<ResourcePackProfile> disabledPacks;
    private final Function<ResourcePackProfile, Identifier> packIconGetter;
    private final Runnable updateCallback;
    private final Consumer<ResourcePackManager> applier;

    public ResourcePackOrganizer(Runnable updateCallback, Function<ResourcePackProfile, Identifier> packIconGetter, ResourcePackManager resourcePackManager, Consumer<ResourcePackManager> applier) {
        this.resourcePackManager = resourcePackManager;
        this.enabledPacks = Lists.newArrayList(resourcePackManager.getEnabledProfiles());
        Collections.reverse(this.enabledPacks);
        this.disabledPacks = Lists.newArrayList(resourcePackManager.getProfiles());
        this.disabledPacks.removeAll(this.enabledPacks);
        this.updateCallback = updateCallback;
        this.packIconGetter = packIconGetter;
        this.applier = applier;
    }

    public Stream<Pack> getDisabledPacks() {
        return this.disabledPacks.stream().map(DisabledPack::new);
    }

    public Stream<Pack> getEnabledPacks() {
        return this.enabledPacks.stream().map(EnabledPack::new);
    }

    public void apply() {
        this.resourcePackManager.setEnabledProfiles(Lists.reverse(this.enabledPacks).stream().map(ResourcePackProfile::getName).collect(ImmutableList.toImmutableList()));
        this.applier.accept(this.resourcePackManager);
    }

    public void refresh() {
        this.resourcePackManager.scanPacks();
        this.enabledPacks.retainAll(this.resourcePackManager.getProfiles());
        this.disabledPacks.clear();
        this.disabledPacks.addAll(this.resourcePackManager.getProfiles());
        this.disabledPacks.removeAll(this.enabledPacks);
    }

    @Environment(EnvType.CLIENT)
    public interface Pack {
        Identifier getIcon();

        ResourcePackCompatibility getCompatibility();

        String getDisplayName();

        String getDescription();

        ResourcePackSource getSource();

        boolean isPinned();

        boolean isAlwaysEnabled();

        void enable();

        void disable();

        void moveTowardStart();

        void moveTowardEnd();

        boolean isEnabled();

        default boolean canBeEnabled() {
            return !this.isEnabled();
        }

        default boolean canBeDisabled() {
            return this.isEnabled() && !this.isAlwaysEnabled();
        }

        boolean canMoveTowardStart();

        boolean canMoveTowardEnd();
    }

    @Environment(EnvType.CLIENT)
    abstract class AbstractPack implements Pack {
        private final ResourcePackProfile profile;

        public AbstractPack(ResourcePackProfile profile) {
            this.profile = profile;
        }

        protected abstract List<ResourcePackProfile> getCurrentList();

        protected abstract List<ResourcePackProfile> getOppositeList();

        @Override
        public Identifier getIcon() {
            return ResourcePackOrganizer.this.packIconGetter.apply(this.profile);
        }

        @Override
        public ResourcePackCompatibility getCompatibility() {
            return this.profile.getCompatibility();
        }

        @Override
        public String getDisplayName() {
            return this.profile.getDisplayName();
        }

        @Override
        public String getDescription() {
            return this.profile.getDescription();
        }

        @Override
        public ResourcePackSource getSource() {
            return this.profile.getSource();
        }

        @Override
        public boolean isPinned() {
            return this.profile.isPinned();
        }

        @Override
        public boolean isAlwaysEnabled() {
            return this.profile.isAlwaysEnabled();
        }

        protected void toggle() {
            this.getCurrentList().remove(this.profile);
            this.profile.getInitialPosition().insert(this.getOppositeList(), this.profile, Function.identity(), true);
            ResourcePackOrganizer.this.updateCallback.run();
        }

        protected void move(int offset) {
            List<ResourcePackProfile> list = this.getCurrentList();
            int i = list.indexOf(this.profile);
            list.remove(i);
            list.add(i + offset, this.profile);
            ResourcePackOrganizer.this.updateCallback.run();
        }

        public boolean canMoveTowardStart() {
            List<ResourcePackProfile> list = this.getCurrentList();
            int i = list.indexOf(this.profile);
            return i > 0 && !(list.get(i - 1)).isPinned();
        }

        public void moveTowardStart() {
            this.move(-1);
        }

        public boolean canMoveTowardEnd() {
            List<ResourcePackProfile> list = this.getCurrentList();
            int i = list.indexOf(this.profile);
            return i >= 0 && i < list.size() - 1 && !(list.get(i + 1)).isPinned();
        }

        public void moveTowardEnd() {
            this.move(1);
        }
    }

    @Environment(EnvType.CLIENT)
    class EnabledPack extends AbstractPack {
        public EnabledPack(ResourcePackProfile resourcePackProfile) {
            super(resourcePackProfile);
        }

        protected List<ResourcePackProfile> getCurrentList() {
            return ResourcePackOrganizer.this.enabledPacks;
        }

        protected List<ResourcePackProfile> getOppositeList() {
            return ResourcePackOrganizer.this.disabledPacks;
        }

        public boolean isEnabled() {
            return true;
        }

        public void enable() {
        }

        public void disable() {
            this.toggle();
        }
    }

    @Environment(EnvType.CLIENT)
    class DisabledPack extends AbstractPack {
        public DisabledPack(ResourcePackProfile resourcePackProfile) {
            super(resourcePackProfile);
        }

        protected List<ResourcePackProfile> getCurrentList() {
            return ResourcePackOrganizer.this.disabledPacks;
        }

        protected List<ResourcePackProfile> getOppositeList() {
            return ResourcePackOrganizer.this.enabledPacks;
        }

        public boolean isEnabled() {
            return false;
        }

        public void enable() {
            this.toggle();
        }

        public void disable() {
        }
    }
}
