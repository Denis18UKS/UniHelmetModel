package com.dvsh_mods.uni_workwear_models.story;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StoryDialogPhaseState extends PersistentState {
    private static final String DATA_ID = "uni_story_dialog_phases";
    public static final String DEFAULT_PHASE = "default";

    private final Map<String, PhaseData> phases = new LinkedHashMap<>();
    private String activePhase = DEFAULT_PHASE;

    public static StoryDialogPhaseState get(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(
                new Type<>(StoryDialogPhaseState::new, (nbt, lookup) -> fromNbt(nbt), null),
                DATA_ID
        );
    }

    public StoryDialogPhaseState() {
        phases.put(DEFAULT_PHASE, new PhaseData());
    }

    public String activePhase() {
        return normalizePhase(activePhase);
    }

    public void setActivePhase(String phase) {
        String normalized = normalizePhase(phase);
        ensurePhase(normalized);
        activePhase = normalized;
        markDirty();
    }

    public List<String> phases() {
        return new ArrayList<>(phases.keySet());
    }

    public void addPhase(String phase) {
        String normalized = normalizePhase(phase);
        ensurePhase(normalized);
        markDirty();
    }

    public void removePhase(String phase) {
        String normalized = normalizePhase(phase);
        if (DEFAULT_PHASE.equals(normalized)) {
            return;
        }
        if (phases.remove(normalized) != null) {
            if (normalized.equals(activePhase)) {
                activePhase = DEFAULT_PHASE;
            }
            markDirty();
        }
    }

    public void bind(String phase, String triggerName, String dialogStorageName) {
        String normalizedPhase = normalizePhase(phase);
        String normalizedTrigger = StoryTrigger.normalize(triggerName);
        if (normalizedTrigger.isBlank()) {
            return;
        }
        PhaseData data = ensurePhase(normalizedPhase);
        data.triggerToDialog.put(normalizedTrigger, StoryTrigger.normalize(dialogStorageName));
        markDirty();
    }

    public void unbindDialog(String phase, String dialogStorageName) {
        String normalizedPhase = normalizePhase(phase);
        String normalizedDialog = StoryTrigger.normalize(dialogStorageName);
        PhaseData data = ensurePhase(normalizedPhase);
        data.triggerToDialog.entrySet().removeIf(entry -> normalizedDialog.equals(entry.getValue()));
        markDirty();
    }

    public String dialogForTrigger(String phase, String triggerName) {
        String normalizedPhase = normalizePhase(phase);
        String normalizedTrigger = StoryTrigger.normalize(triggerName);
        if (normalizedTrigger.isBlank()) {
            return "";
        }
        PhaseData data = ensurePhase(normalizedPhase);
        return data.triggerToDialog.getOrDefault(normalizedTrigger, "");
    }

    public Collection<Map.Entry<String, String>> bindings(String phase) {
        return ensurePhase(normalizePhase(phase)).triggerToDialog.entrySet();
    }

    private PhaseData ensurePhase(String normalizedPhase) {
        return phases.computeIfAbsent(normalizedPhase, key -> new PhaseData());
    }

    private static String normalizePhase(String phase) {
        String normalized = StoryTrigger.normalize(phase);
        return normalized.isBlank() ? DEFAULT_PHASE : normalized;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        nbt.putString("activePhase", activePhase());
        NbtList phaseList = new NbtList();
        for (Map.Entry<String, PhaseData> phaseEntry : phases.entrySet()) {
            NbtCompound phaseNbt = new NbtCompound();
            phaseNbt.putString("name", phaseEntry.getKey());
            NbtList bindings = new NbtList();
            for (Map.Entry<String, String> binding : phaseEntry.getValue().triggerToDialog.entrySet()) {
                NbtCompound bindingNbt = new NbtCompound();
                bindingNbt.putString("trigger", binding.getKey());
                bindingNbt.putString("dialog", binding.getValue());
                bindings.add(bindingNbt);
            }
            phaseNbt.put("bindings", bindings);
            phaseList.add(phaseNbt);
        }
        nbt.put("phases", phaseList);
        return nbt;
    }

    private static StoryDialogPhaseState fromNbt(NbtCompound nbt) {
        StoryDialogPhaseState state = new StoryDialogPhaseState();
        state.phases.clear();
        NbtList phaseList = nbt.getList("phases", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < phaseList.size(); i++) {
            NbtCompound phaseNbt = phaseList.getCompound(i);
            String phaseName = normalizePhase(phaseNbt.getString("name"));
            PhaseData data = new PhaseData();
            NbtList bindings = phaseNbt.getList("bindings", NbtElement.COMPOUND_TYPE);
            for (int j = 0; j < bindings.size(); j++) {
                NbtCompound bindingNbt = bindings.getCompound(j);
                String trigger = StoryTrigger.normalize(bindingNbt.getString("trigger"));
                String dialog = StoryTrigger.normalize(bindingNbt.getString("dialog"));
                if (!trigger.isBlank() && !dialog.isBlank()) {
                    data.triggerToDialog.put(trigger, dialog);
                }
            }
            state.phases.put(phaseName, data);
        }
        if (state.phases.isEmpty()) {
            state.phases.put(DEFAULT_PHASE, new PhaseData());
        }
        state.activePhase = normalizePhase(nbt.getString("activePhase"));
        state.ensurePhase(state.activePhase);
        return state;
    }

    private static final class PhaseData {
        private final Map<String, String> triggerToDialog = new LinkedHashMap<>();
    }
}
